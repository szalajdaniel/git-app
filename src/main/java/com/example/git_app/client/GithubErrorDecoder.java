package com.example.git_app.client;

import com.example.git_app.exception.RepositoryNotFoundException;
import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;

public class GithubErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        return switch (response.status()) {
            case 404 -> new RepositoryNotFoundException(
                    "Repository not found on GitHub: " + response.request().url());
            case 500, 502, 503, 504 -> {
                FeignException ex = FeignException.errorStatus(methodKey, response);
                yield new RetryableException(response.status(), ex.getMessage(),
                        response.request().httpMethod(), ex, (Long) null, response.request());
            }
            default -> defaultDecoder.decode(methodKey, response);
        };
    }
}