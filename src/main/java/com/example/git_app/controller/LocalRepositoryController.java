package com.example.git_app.controller;

import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.service.RepositoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/local/repositories")
public class LocalRepositoryController {

    private final RepositoryService repositoryService;

    public LocalRepositoryController(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @GetMapping("/{owner}/{repository-name}")
    public RepositoryDetailsDto getLocalRepository(
            @PathVariable String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        log.info("REQUEST GET /local/repositories/{}/{}", owner, repositoryName);
        RepositoryDetailsDto dto = repositoryService.getLocalRepository(owner, repositoryName);
        log.info("RESPONSE GET /local/repositories/{}/{} -> fullName={}", owner, repositoryName, dto.fullName());
        return dto;
    }
}