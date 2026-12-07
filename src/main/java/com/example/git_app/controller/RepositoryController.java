package com.example.git_app.controller;

import com.example.git_app.dto.RepositoryDetailsDto;
import com.example.git_app.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/repositories")
public class RepositoryController {

    private final RepositoryService repositoryService;

    @GetMapping("/{owner}/{repository-name}")
    public RepositoryDetailsDto getRepository(@PathVariable String owner,
                                              @PathVariable("repository-name") String repositoryName) {
        log.info("REQUEST GET /repositories/{}/{}", owner, repositoryName);
        RepositoryDetailsDto repositoryDetailsDto = repositoryService.getRepositoryDetails(owner, repositoryName);
        log.info("RESPONSE GET /repositories/{}/{} -> fullName={}", owner, repositoryName, repositoryDetailsDto.fullName());
        return repositoryDetailsDto;
    }
}