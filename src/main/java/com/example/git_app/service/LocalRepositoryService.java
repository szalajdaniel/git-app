package com.example.git_app.service;

import com.example.git_app.client.GithubClient;
import com.example.git_app.exception.LocalRepositoryNotFoundException;
import com.example.git_app.exception.RepositoryAlreadyExistsException;
import com.example.git_app.mapper.RepositoryMapper;
import com.example.git_app.model.dto.GithubRepositoryDto;
import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.model.entity.GithubRepositoryEntity;
import com.example.git_app.repository.RepositoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LocalRepositoryService {

    private final RepositoryRepository jpaRepository;
    private final RepositoryMapper mapper;
    private final GithubClient githubClient;

    @Transactional(readOnly = true)
    public RepositoryDetailsDto getLocalRepository(String owner, String name) {
        return mapper.toDto(findOrThrow(owner, name));
    }

    @Transactional
    public RepositoryDetailsDto saveLocalRepository(String owner, String name, RepositoryDetailsDto details) {
        if (jpaRepository.existsByOwnerAndName(owner, name)) {
            throw new RepositoryAlreadyExistsException("Repository %s/%s already stored".formatted(owner, name));
        }
        return mapper.toDto(jpaRepository.save(GithubRepositoryEntity.create(owner, name, details)));
    }

    @Transactional
    public RepositoryDetailsDto updateLocalRepository(String owner, String repositoryName) {
        GithubRepositoryEntity entity = findOrThrow(owner, repositoryName);
        GithubRepositoryDto githubRepositoryDto = githubClient.getRepository(owner, repositoryName);
        entity.update(githubRepositoryDto);
        return mapper.toDto(entity);
    }

    @Transactional
    public void deleteLocalRepository(String owner, String name) {
        jpaRepository.delete(findOrThrow(owner, name));
    }

    private GithubRepositoryEntity findOrThrow(String owner, String name) {
        return jpaRepository.findByOwnerAndName(owner,name)
                .orElseThrow(() -> new LocalRepositoryNotFoundException(
                        "Repository %s/%s not found in local database".formatted(owner, name)));
    }

}