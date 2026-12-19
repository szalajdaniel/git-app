package com.example.git_app.client;

import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.RepositoryNotFoundException;
import com.example.git_app.model.dto.GithubRepositoryDto;
import com.example.git_app.service.LocalRepositoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClientFallbackFactory implements FallbackFactory<GithubClient> {

    private final LocalRepositoryService localRepositoryService;

    @Override
    public GithubClient create(Throwable cause) {
        return (owner, repositoryName) -> {
            if (NestedExceptionUtils.getMostSpecificCause(cause) instanceof RepositoryNotFoundException notFound) {
                throw notFound;
            }

            return localRepositoryService.find(owner, repositoryName)
                    .map(d -> new GithubRepositoryDto(
                            d.fullName(), d.description(), d.cloneUrl(), d.stars(), d.createdAt()))
                    .orElseThrow(() -> new GithubApiException(
                            "GitHub API is currently unavailable for %s/%s".formatted(owner, repositoryName),
                            HttpStatus.SERVICE_UNAVAILABLE,
                            cause));
        };
    }
}
