package com.example.git_app.exception;

public class RepositoryAlreadyExistsException extends RuntimeException {
    public RepositoryAlreadyExistsException(String message) {
        super(message);
    }
}