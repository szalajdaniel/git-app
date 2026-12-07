package com.example.git_app.exception;

public class GithubServerException extends RuntimeException {
    public GithubServerException(String message) {
        super(message);
    }
}