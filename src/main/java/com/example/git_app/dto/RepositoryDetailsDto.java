package com.example.git_app.dto;

import java.time.Instant;

public record RepositoryDetailsDto(
        String fullName,
        String description,
        String cloneUrl,
        int stars,
        Instant createdAt
) {}