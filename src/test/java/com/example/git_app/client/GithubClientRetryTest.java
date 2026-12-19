package com.example.git_app.client;

import com.example.git_app.exception.GithubApiException;
import com.example.git_app.exception.RepositoryNotFoundException;
import com.example.git_app.model.dto.GithubRepositoryDto;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import feign.RetryableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@EnableWireMock(@ConfigureWireMock(
        name = "github",
        filesUnderClasspath = "wiremock",
        baseUrlProperties = {
                "github.api.base-url",
                "spring.cloud.openfeign.client.config.github-client.url"
        }))
class GithubClientRetryTest {

    private static final String PATH = "/repos/octocat/hello-world";
    private static final String SCENARIO = "retry";
    private static final String BODY_FILE = "repos/github-repository.json";

    @InjectWireMock("github")
    WireMockServer wireMock;

    @Autowired
    GithubClient githubClient;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void returnsRepositoryWithoutRetry() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(okFromFile()));

        GithubRepositoryDto result = githubClient.getRepository("octocat", "hello-world");

        assertThat(result.fullName()).isEqualTo("octocat/Hello-World");
        assertThat(result.cloneUrl()).isEqualTo("https://github.com/octocat/Hello-World.git");
        assertThat(result.stargazersCount()).isEqualTo(4120);
        assertThat(result.createdAt()).isEqualTo(Instant.parse("2011-01-26T19:01:12Z"));
        wireMock.verify(1, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void retriesOnceOn503AndSucceeds() {
        wireMock.stubFor(get(urlEqualTo(PATH)).inScenario(SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo("second"));
        wireMock.stubFor(get(urlEqualTo(PATH)).inScenario(SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(okFromFile()));

        GithubRepositoryDto result = githubClient.getRepository("octocat", "hello-world");

        assertThat(result.fullName()).isEqualTo("octocat/Hello-World");
        wireMock.verify(2, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void succeedsOnLastAttempt() {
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

        GithubRepositoryDto result = githubClient.getRepository("octocat", "hello-world");

        assertThat(result.fullName()).isEqualTo("octocat/Hello-World");
        wireMock.verify(3, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void throwsGithubApiExceptionWhenAllAttemptsFailAndNoLocalCopy() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(503)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "hello-world"))
                .isInstanceOf(GithubApiException.class);

        wireMock.verify(3, getRequestedFor(urlEqualTo(PATH)));
    }

    @Test
    void doesNotRetryOn404() {
        wireMock.stubFor(get(urlEqualTo(PATH)).willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> githubClient.getRepository("octocat", "hello-world"))
                .isInstanceOf(RepositoryNotFoundException.class);

        wireMock.verify(1, getRequestedFor(urlEqualTo(PATH)));
    }

    private static ResponseDefinitionBuilder okFromFile() {
        return aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBodyFile(BODY_FILE);
    }
}