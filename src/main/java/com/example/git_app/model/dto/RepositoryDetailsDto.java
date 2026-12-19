package com.example.git_app.model.dto;

import java.time.Instant;

public record RepositoryDetailsDto(
        String fullName,
        String description,
        String cloneUrl,
        int stars,
        Instant createdAt
) {}