package com.example.git_app.client;

import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.RepositoryNotFoundException;
import com.example.git_app.model.dto.RepositoryDetailsDto;
import com.example.git_app.repository.RepositoryRepository;
import com.example.git_app.service.LocalRepositoryService;
import com.example.git_app.service.RepositoryService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(
        name = "github",
        filesUnderClasspath = "wiremock",
        baseUrlProperties = {
                "github.api.base-url",
                "spring.cloud.openfeign.client.config.github-client.url"
        }))
class GithubFallbackTest {

    private static final String PATH = "/repos/octocat/hello-world";
    private static final String SCENARIO = "retry";
    private static final String BODY_FILE = "repos/github-repository.json";
    private static final String LOCAL_DESCRIPTION = "LOCAL COPY";
    private static final int LOCAL_STARS = 7;
    private static final int GITHUB_STARS = 4120;

    @InjectWireMock("github")
    WireMockServer wireMock;

    @Autowired
    RepositoryService repositoryService;

    @Autowired
    LocalRepositoryService localRepositoryService;

    @Autowired
    RepositoryRepository repositoryRepository;

    @BeforeEach
    void setUp() {
        wireMock.resetAll();
        repositoryRepository.deleteAll();
    }

    @AfterEach
    void cleanUp() {
        repositoryRepository.deleteAll();
    }

    @Test
    void usesGithubWhenAvailable() {
        seedLocalCopy();
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(okFromFile()));

        RepositoryDetailsDto result = repositoryService.getRepositoryDetails("octocat", "hello-world");

        assertThat(result.stars()).isEqualTo(GITHUB_STARS);
        assertThat(result.description()).isNotEqualTo(LOCAL_DESCRIPTION);
        wireMock.verify(1, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void doesNotFallBackWhenRetrySucceeds() {
        seedLocalCopy();
        wireMock.stubFor(get(urlEqualTo(PATH)).inScenario(SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second"));
        wireMock.stubFor(get(urlEqualTo(PATH)).inScenario(SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("third"));
        wireMock.stubFor(get(urlEqualTo(PATH)).inScenario(SCENARIO)
                .whenScenarioStateIs("third")
                .willReturn(okFromFile()));

        RepositoryDetailsDto result = repositoryService.getRepositoryDetails("octocat", "hello-world");

        assertThat(result.stars()).isEqualTo(GITHUB_STARS);
        assertThat(result.description()).isNotEqualTo(LOCAL_DESCRIPTION);
        wireMock.verify(3, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void fallsBackToLocalCopyWhenGithubDown() {
        seedLocalCopy();
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(503)));

        RepositoryDetailsDto result = repositoryService.getRepositoryDetails("octocat", "hello-world");

        assertThat(result.description()).isEqualTo(LOCAL_DESCRIPTION);
        assertThat(result.stars()).isEqualTo(LOCAL_STARS);
        wireMock.verify(3, getRequestedFor(urlEqualTo(PATH)));   // najpierw retry, potem fallback
    }

    @Test
    void throwsWhenGithubDownAndNoLocalCopy() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> repositoryService.getRepositoryDetails("octocat", "hello-world"))
                .isInstanceOf(GithubApiException.class);

        wireMock.verify(3, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void doesNotFallBackOn404EvenWithLocalCopy() {
        seedLocalCopy();
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> repositoryService.getRepositoryDetails("octocat", "hello-world"))
                .isInstanceOf(RepositoryNotFoundException.class);

        wireMock.verify(1, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void returnsNotFoundWhenRepoDoesNotExistAnywhere() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> repositoryService.getRepositoryDetails("octocat", "hello-world"))
                .isInstanceOf(RepositoryNotFoundException.class);
    }

    private void seedLocalCopy() {
        localRepositoryService.saveLocalRepository("octocat", "hello-world", new RepositoryDetailsDto(
                "octocat/Hello-World",
                LOCAL_DESCRIPTION,
                "https://github.com/octocat/Hello-World.git",
                LOCAL_STARS,
                Instant.parse("2011-01-26T19:01:12Z")));
    }

    private static ResponseDefinitionBuilder okFromFile() {
        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBodyFile(BODY_FILE);
    }
}