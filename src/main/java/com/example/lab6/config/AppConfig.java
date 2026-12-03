package com.example.lab6.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public UrlGenerator urlGenerator() {
        return new UrlGenerator("http://localhost:8081");
    }

    public static class UrlGenerator {
        private final String baseUrl;

        public UrlGenerator(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getVoteUrl(Long pollId) {
            return baseUrl + "/polls/" + pollId;
        }

        public String getResultsUrl(Long pollId) {
            return baseUrl + "/polls/" + pollId + "/results";
        }
    }
}