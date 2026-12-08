package com.example.git_app.model.dto;

public record UpdateRepositoryCommand(
        String description,
        String cloneUrl,
        Integer stars
) {}
