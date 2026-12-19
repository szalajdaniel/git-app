package com.example.git_app.exception;

import org.springframework.http.HttpStatus;

public class RepositoryNotFoundException extends GithubApiException {
    public RepositoryNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}