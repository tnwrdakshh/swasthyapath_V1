package com.swasthyapath.identity.dto;

import com.swasthyapath.identity.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
        String fullName,

        @NotBlank(message = "Email address is required")
        @Email(message = "Email address must be valid")
        @Size(max = 255, message = "Email address must not exceed 255 characters")
        String email,

        @Pattern(regexp = "^$|^[+]?[0-9]{10,15}$", message = "Phone number must contain 10 to 15 digits")
        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        String password,

        RoleName requestedRole
) {}
