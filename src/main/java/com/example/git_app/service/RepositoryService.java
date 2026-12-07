package com.example.git_app.service;

import com.example.git_app.client.GithubClient;
import com.example.git_app.dto.RepositoryDetailsDto;
import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.GithubServerException;
import com.example.git_app.mapper.RepositoryMapper;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GithubClient githubClient;
    private final RepositoryMapper repositoryMapper;

    @Retryable(
            retryFor = {GithubServerException.class, RetryableException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    public RepositoryDetailsDto getRepositoryDetails(String owner, String repositoryName) {
        return repositoryMapper.toDetailsDto(
                githubClient.fetchRepository(owner, repositoryName)
        );
    }

    @Recover
    public RepositoryDetailsDto recoverServerError(
            GithubServerException ex,
            String owner,
            String repositoryName
    ) {
        throw new GithubApiException(
                "GitHub API is currently unavailable after retries for %s/%s".formatted(owner, repositoryName),
                HttpStatus.SERVICE_UNAVAILABLE,
                ex
        );
    }
}