package com.example.git_app.config;

import com.example.git_app.client.GithubClientDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public ErrorDecoder githubErrorDecoder() {
        return new GithubClientDecoder();
    }

    @Bean
    public Retryer retryer() {
        return new Retryer.Default(500L, 2000L, 3);
    }

}