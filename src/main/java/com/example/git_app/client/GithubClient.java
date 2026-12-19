package com.example.git_app.client;

import com.example.git_app.config.FeignConfig;
import com.example.git_app.model.dto.GithubRepositoryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "github-client", configuration = FeignConfig.class, fallbackFactory = GithubClientFallbackFactory.class)

public interface GithubClient {

    @GetMapping("/repos/{owner}/{repositoryName}")
    GithubRepositoryDto getRepository(@PathVariable("owner") String owner,
                                        @PathVariable("repositoryName") String repositoryName);
}
