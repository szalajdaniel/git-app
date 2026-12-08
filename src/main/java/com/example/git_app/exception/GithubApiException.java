package com.example.git_app.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GithubApiException extends RuntimeException {

    private final HttpStatus httpStatus;

    public GithubApiException(String message, HttpStatus httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }
    public GithubApiException(String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }
}