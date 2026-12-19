package com.example.git_app.service;

import com.example.git_app.client.GithubClient;
import com.example.git_app.mapper.RepositoryMapper;
import com.example.git_app.model.dto.GithubRepositoryDto;
import com.example.git_app.model.dto.RepositoryDetailsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final GithubClient githubClient;
    private final RepositoryMapper repositoryMapper;
    private final LocalRepositoryService localRepositoryService;


    @Transactional(readOnly = true)
    public RepositoryDetailsDto getRepositoryDetails(String owner, String repositoryName) {
        return repositoryMapper.toDetailsDto(
                githubClient.getRepository(owner, repositoryName)
        );
    }

    @Transactional
    public RepositoryDetailsDto saveRepository(String owner, String repositoryName) {
        RepositoryDetailsDto details = getRepositoryDetails(owner, repositoryName);
        return localRepositoryService.saveLocalRepository(owner, repositoryName, details);
    }
    public RepositoryDetailsDto refreshRepository(String owner, String repositoryName) {
        localRepositoryService.assertExists(owner, repositoryName);
        GithubRepositoryDto fresh = githubClient.getRepository(owner, repositoryName);
        return localRepositoryService.updateLocalRepository(owner, repositoryName, fresh);
    }

}