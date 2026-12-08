package com.example.git_app.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record GithubRepositoryDto(
        @JsonProperty("full_name") String fullName,
        String description,
        @JsonProperty("clone_url") String cloneUrl,
        @JsonProperty("stargazers_count") int stargazersCount,
        @JsonProperty("created_at") Instant createdAt
) {}