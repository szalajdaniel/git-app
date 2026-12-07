package com.example.git_app.config;

import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.GithubServerException;
import com.example.git_app.exception.RepositoryNotFoundException;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
public class FeignConfig {

    @Bean
    public ErrorDecoder ErrorDecoder() {
        return (methodKey, response) -> {
            int status = response.status();
            if (status == 404) {
                return new RepositoryNotFoundException("Repository not found on GitHub");
            }
            if (status >= 500) {
                return new GithubServerException("GitHub API server error: " + status);
            }
            HttpStatus resolvedStatus = HttpStatus.resolve(status);
            HttpStatus targetStatus = resolvedStatus != null ? resolvedStatus : HttpStatus.BAD_GATEWAY;
            return new GithubApiException("Unexpected GitHub API error: " + status, targetStatus);
        };
    }
}