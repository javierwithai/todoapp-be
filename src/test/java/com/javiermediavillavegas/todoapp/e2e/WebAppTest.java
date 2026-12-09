package com.javiermediavillavegas.todoapp.e2e;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/** End-to-end test of serving the web app (specs/TODO_APP-52_web-app). */
@EndToEndTest
class WebAppTest {

    @LocalServerPort
    private int port;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    private RestClient client;

    @BeforeEach
    void createClient() {
        client = RestClient.create("http://localhost:" + port + contextPath);
    }

    @ParameterizedTest
    @CsvSource({
            "/,            text/html",
            "/index.html,  text/html",
            "/app.css,     text/css",
            "/js/app.js,   text/javascript",
            "/js/api.js,   text/javascript",
            "/js/users.js, text/javascript"})
    void servesTheFilesOfTheWebApp(String path, String contentType) {
        ResponseEntity<String> response = client.get().uri(path).retrieve().toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType())
                .matches(type -> type.isCompatibleWith(MediaType.parseMediaType(contentType)));
        assertThat(response.getBody()).isNotBlank();
    }
}
