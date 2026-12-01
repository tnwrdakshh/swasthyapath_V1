package com.swasthyapath.ai.client;

import java.util.Optional;

public interface AiServiceClient {

    boolean isAvailable();

    Optional<ExternalAiContracts.SearchStructureResponse> structureSearch(
            ExternalAiContracts.SearchStructureRequest request);

    Optional<ExternalAiContracts.SpecialtyExplainResponse> explainSpecialty(
            ExternalAiContracts.SpecialtyExplainRequest request);
}
