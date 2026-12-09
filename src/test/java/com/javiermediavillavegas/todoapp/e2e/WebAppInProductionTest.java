package com.javiermediavillavegas.todoapp.e2e;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/** End-to-end test of not serving the web app in production (specs/TODO_APP-52_web-app). */
@EndToEndTest
@ActiveProfiles("prod")
class WebAppInProductionTest {

    @LocalServerPort
    private int port;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @ParameterizedTest
    @ValueSource(strings = {"/", "/index.html", "/js/app.js"})
    void doesNotServeTheWebApp(String path) {
        // Keep the error response to assert on it, instead of an exception.
        ResponseEntity<String> response = RestClient.create("http://localhost:" + port + contextPath)
                .get().uri(path).retrieve()
                .onStatus(HttpStatusCode::isError, (request, error) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
