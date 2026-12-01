package com.swasthyapath.identity.service;

import com.swasthyapath.common.audit.AuditService;
import com.swasthyapath.common.exception.ConflictException;
import com.swasthyapath.common.exception.ForbiddenException;
import com.swasthyapath.common.exception.ResourceNotFoundException;
import com.swasthyapath.common.exception.UnauthorizedException;
import com.swasthyapath.identity.dto.*;
import com.swasthyapath.identity.entity.*;
import com.swasthyapath.identity.repository.RefreshTokenRepository;
import com.swasthyapath.identity.repository.RoleRepository;
import com.swasthyapath.identity.repository.UserRepository;
import com.swasthyapath.security.JwtTokenProvider;
import com.swasthyapath.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;
    private final long refreshTokenExpirationSeconds;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       AuditService auditService,
                       @Value("${jwt.refresh-token-expiration-seconds:604800}") long refreshTokenExpirationSeconds) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditService = auditService;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        RoleName targetRole = request.requestedRole() != null ? request.requestedRole() : RoleName.PATIENT;

        if (targetRole.isPrivilegedRole()) {
            log.warn("Privilege escalation attempt during registration for email {} requesting role {}",
                    request.email(), targetRole);
            auditService.recordEvent("PRIVILEGE_ESCALATION_ATTEMPT", request.email(), "ANONYMOUS",
                    "USER", null, "Attempted self-registration with privileged role: " + targetRole);
            throw new ForbiddenException("Self-registration for privileged role '" + targetRole + "' is not permitted.");
        }

        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email address already exists.");
        }

        String normalizedPhone = StringUtils.hasText(request.phone()) ? request.phone().trim() : null;
        if (normalizedPhone != null && userRepository.existsByPhone(normalizedPhone)) {
            throw new ConflictException("An account with this phone number already exists.");
        }

        Role role = roleRepository.findByName(targetRole)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", targetRole));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(normalizedPhone);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.getRoles().add(role);

        User savedUser = userRepository.save(user);

        auditService.recordEvent("USER_REGISTERED", savedUser.getId().toString(), targetRole.name(),
                "USER", savedUser.getId().toString(), "Registered account with role " + targetRole);

        log.info("New user registered: userId={}, role={}", savedUser.getId(), targetRole);
        return issueTokens(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> {
                    auditService.recordEvent("LOGIN_FAILED", request.email(), "ANONYMOUS",
                            "USER", null, "Failed login: unknown email");
                    return new UnauthorizedException("Invalid email or password.");
                });

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            auditService.recordEvent("LOGIN_FAILED", user.getId().toString(), "USER",
                    "USER", user.getId().toString(), "Failed login: invalid password");
            throw new UnauthorizedException("Invalid email or password.");
        }

        if (user.getAccountStatus() == AccountStatus.SUSPENDED || user.getAccountStatus() == AccountStatus.DEACTIVATED) {
            auditService.recordEvent("LOGIN_BLOCKED", user.getId().toString(), "USER",
                    "USER", user.getId().toString(), "Blocked login due to account status: " + user.getAccountStatus());
            throw new ForbiddenException("Account is " + user.getAccountStatus().name().toLowerCase() + ".");
        }

        auditService.recordEvent("LOGIN_SUCCESS", user.getId().toString(), "USER",
                "USER", user.getId().toString(), "Successful authentication");

        log.info("User logged in: userId={}", user.getId());
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String tokenHash = hashToken(request.refreshToken());
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token."));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new UnauthorizedException("Refresh token is expired or revoked.");
        }

        User user = storedToken.getUser();
        if (user.getAccountStatus() == AccountStatus.SUSPENDED || user.getAccountStatus() == AccountStatus.DEACTIVATED) {
            throw new ForbiddenException("Account is " + user.getAccountStatus().name().toLowerCase() + ".");
        }

        // Rotate refresh token
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        return issueTokens(user);
    }

    @Transactional
    public void logout(UUID userId, LogoutRequest request) {
        if (request != null && StringUtils.hasText(request.refreshToken())) {
            String tokenHash = hashToken(request.refreshToken());
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                if (token.getUser().getId().equals(userId)) {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                }
            });
        } else {
            refreshTokenRepository.revokeAllByUserId(userId);
        }

        auditService.recordEvent("LOGOUT", userId.toString(), "USER",
                "USER", userId.toString(), "User logged out and refresh tokens invalidated");
        log.info("User logged out: userId={}", userId);
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserSummaryResponse.from(user);
    }

    private AuthResponse issueTokens(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtTokenProvider.generateAccessToken(principal);

        String rawRefreshToken = generateOpaqueToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawRefreshToken));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(refreshTokenExpirationSeconds));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.of(
                accessToken,
                rawRefreshToken,
                jwtTokenProvider.getAccessTokenExpirationSeconds(),
                UserSummaryResponse.from(user)
        );
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}
