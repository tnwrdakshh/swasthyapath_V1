package com.swasthyapath.provider.dto;

import java.util.UUID;

public record SpecialtyResponse(
    UUID id,
    String name,
    String slug,
    String description
) {}
