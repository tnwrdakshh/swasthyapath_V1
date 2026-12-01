package com.swasthyapath.ai.client;

import com.swasthyapath.ai.config.AiServiceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class HttpAiServiceClient implements AiServiceClient {

    private static final Logger log = LoggerFactory.getLogger(HttpAiServiceClient.class);

    private final AiServiceProperties properties;
    private final RestClient restClient;

    public HttpAiServiceClient(AiServiceProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getTimeoutMs());
        factory.setReadTimeout(properties.getTimeoutMs());

        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    @Override
    public boolean isAvailable() {
        if (!properties.hasCredentialsConfigured()) {
            return false;
        }
        try {
            String body = restClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(String.class);
            return body != null && body.contains("UP");
        } catch (Exception ex) {
            log.debug("External AI service health check failed: {}", ex.getMessage());
            return false;
        }
    }

    @Override
    public Optional<ExternalAiContracts.SearchStructureResponse> structureSearch(
            ExternalAiContracts.SearchStructureRequest request) {
        if (!properties.hasCredentialsConfigured()) {
            return Optional.empty();
        }
        try {
            ExternalAiContracts.SearchStructureResponse response = restClient.post()
                    .uri("/v1/assist/structure-search")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-AI-API-Key", properties.getApiKey() != null ? properties.getApiKey() : "")
                    .body(request)
                    .retrieve()
                    .body(ExternalAiContracts.SearchStructureResponse.class);
            return Optional.ofNullable(response);
        } catch (Exception ex) {
            log.warn("AI structure-search call failed, falling back to backend search: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public Optional<ExternalAiContracts.SpecialtyExplainResponse> explainSpecialty(
            ExternalAiContracts.SpecialtyExplainRequest request) {
        if (!properties.hasCredentialsConfigured()) {
            return Optional.empty();
        }
        try {
            ExternalAiContracts.SpecialtyExplainResponse response = restClient.post()
                    .uri("/v1/assist/explain-specialty")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-AI-API-Key", properties.getApiKey() != null ? properties.getApiKey() : "")
                    .body(request)
                    .retrieve()
                    .body(ExternalAiContracts.SpecialtyExplainResponse.class);
            return Optional.ofNullable(response);
        } catch (Exception ex) {
            log.warn("AI explain-specialty call failed, falling back to backend description: {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
