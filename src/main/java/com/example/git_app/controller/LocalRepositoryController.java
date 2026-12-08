package com.example.git_app.controller;

import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.model.dto.UpdateRepositoryCommand;
import com.example.git_app.service.LocalRepositoryService;
import com.example.git_app.service.RepositoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/local/repositories")
public class LocalRepositoryController {

    private final LocalRepositoryService localRepositoryService;
    private final RepositoryService repositoryService;

    @GetMapping("/{owner}/{repositoryName}")
    public RepositoryDetailsDto get(@PathVariable String owner,
                                    @PathVariable String repositoryName) {
        return localRepositoryService.getLocalRepository(owner, repositoryName);
    }

    @PostMapping("/{owner}/{repositoryName}")
    @ResponseStatus(HttpStatus.CREATED)
    public RepositoryDetailsDto importFromGithub(@PathVariable String owner,
                                                 @PathVariable String repositoryName) {
        return repositoryService.saveRepository(owner, repositoryName);
    }

    @PutMapping("/{owner}/{repositoryName}")
    public RepositoryDetailsDto update(@PathVariable String owner,
                                       @PathVariable String repositoryName,
                                       @RequestBody UpdateRepositoryCommand updateRepositoryCommand) {
        return localRepositoryService.updateLocalRepository(owner, repositoryName, updateRepositoryCommand);
    }

    @DeleteMapping("/{owner}/{repositoryName}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String owner, @PathVariable String repositoryName) {
        localRepositoryService.deleteLocalRepository(owner, repositoryName);
    }
}