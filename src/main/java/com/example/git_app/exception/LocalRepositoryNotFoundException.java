package com.example.git_app.exception;

import org.springframework.http.HttpStatus;

public class LocalRepositoryNotFoundException extends GithubApiException {

    public LocalRepositoryNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
