package com.example.git_app.controller;

import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.CREATED)
    public RepositoryDetailsDto saveRepository(
            @PathVariable String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        log.info("REQUEST POST /repositories/{}/{}", owner, repositoryName);
        RepositoryDetailsDto dto = repositoryService.saveRepository(owner, repositoryName);
        log.info("RESPONSE POST /repositories/{}/{} -> saved fullName={}", owner, repositoryName, dto.fullName());
        return dto;
    }
}