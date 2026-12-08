package com.example.git_app.service;

import com.example.git_app.client.GithubClient;
import com.example.git_app.exception.LocalRepositoryNotFoundException;
import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.GithubServerException;
import com.example.git_app.mapper.RepositoryMapper;
import com.example.git_app.model.entity.GithubRepositoryEntity;
import com.example.git_app.repository.StoredRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.retry.annotation.Recover;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GithubClient githubClient;
    private final RepositoryMapper repositoryMapper;
    private final StoredRepository storedRepository;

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

    @Transactional
    public RepositoryDetailsDto saveRepository(String owner, String repositoryName) {
        RepositoryDetailsDto fetched = getRepositoryDetails(owner, repositoryName);

        GithubRepositoryEntity entity = storedRepository
                .findByOwnerAndNameIgnoreCase(owner, repositoryName)
                .map(existing -> {
                    existing.updateDetails(
                            fetched.fullName(),
                            fetched.description(),
                            fetched.cloneUrl(),
                            fetched.stars()
                    );
                    return existing;
                })
                .orElseGet(() -> new GithubRepositoryEntity(
                        owner,
                        repositoryName,
                        fetched.fullName(),
                        fetched.description(),
                        fetched.cloneUrl(),
                        fetched.stars(),
                        fetched.createdAt()
                ));

        GithubRepositoryEntity saved = storedRepository.save(entity);
        return repositoryMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public RepositoryDetailsDto getLocalRepository(String owner, String repositoryName) {
        GithubRepositoryEntity entity = storedRepository
                .findByOwnerAndNameIgnoreCase(owner, repositoryName)
                .orElseThrow(() -> new LocalRepositoryNotFoundException(
                        "Repository %s/%s not found in local database".formatted(owner, repositoryName)
                ));

        return repositoryMapper.toDto(entity);
    }
}