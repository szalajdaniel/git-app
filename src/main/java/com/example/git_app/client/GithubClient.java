package com.example.git_app.client;

import com.example.git_app.config.FeignConfig;
import com.example.git_app.model.dto.GithubRepoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "github-client",
        url = "${github.api.base-url}",
        configuration = FeignConfig.class)
public interface GithubClient {

    @GetMapping("/repos/{owner}/{repositoryName}")
    GithubRepoResponse fetchRepository(@PathVariable("owner") String owner,
            @PathVariable("repositoryName") String repositoryName
    );
}