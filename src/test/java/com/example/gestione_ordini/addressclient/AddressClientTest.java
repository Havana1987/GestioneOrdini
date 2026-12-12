package com.example.gestione_ordini.addressclient;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.verify.VerificationTimes;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

public class AddressClientTest {

    private static ClientAndServer mockServer;

    @BeforeAll
    static void startServer() {
        mockServer = ClientAndServer.startClientAndServer();
    }

    @AfterAll
    static void stopServer() {
        if (mockServer != null && mockServer.isRunning()) {
            mockServer.stop();
        }
    }

    @BeforeEach
    void resetServer() {
        mockServer.reset();
    }

    @Test
    void capValido() throws Exception {
        mockServer
            .when(
                request()
                    .withMethod("GET")
                    .withPath("/api/indirizzi/verifica")
                    .withQueryStringParameter("cap", "20100")
            )
            .respond(
                response()
                    .withStatusCode(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"cap\": \"20100\", \"comune\": \"Milano\", \"valido\": true}")
            );

        String baseUrl = "http://localhost:" + mockServer.getLocalPort();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/indirizzi/verifica?cap=20100"))
                .GET()
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, httpResponse.statusCode());
        assertEquals("{\"cap\": \"20100\", \"comune\": \"Milano\", \"valido\": true}", httpResponse.body());

        mockServer.verify(
            request()
                .withMethod("GET")
                .withPath("/api/indirizzi/verifica")
                .withQueryStringParameter("cap", "20100"),
            VerificationTimes.once()
        );
    }

    @Test
    void capNonValido() throws Exception {
        mockServer
            .when(
                request()
                    .withMethod("GET")
                    .withPath("/api/indirizzi/verifica")
                    .withQueryStringParameter("cap", "00000")
            )
            .respond(
                response()
                    .withStatusCode(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody("{\"cap\": \"00000\", \"comune\": null, \"valido\": false}")
            );

        String baseUrl = "http://localhost:" + mockServer.getLocalPort();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/indirizzi/verifica?cap=00000"))
                .GET()
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, httpResponse.statusCode());
        assertEquals("{\"cap\": \"00000\", \"comune\": null, \"valido\": false}", httpResponse.body());

        mockServer.verify(
                request()
                    .withMethod("GET")
                    .withPath("/api/indirizzi/verifica")
                    .withQueryStringParameter("cap", "00000"),
                VerificationTimes.once()
        );
    }

    @Test
    void risposta_http_500() throws Exception {
        mockServer
                .when(
                    request()
                        .withMethod("GET")
                        .withPath("/api/indirizzi/verifica")
                        .withQueryStringParameter("cap", "99999")
                )
                .respond(
                    response()
                        .withStatusCode(500)
                );

        String baseUrl = "http://localhost:" + mockServer.getLocalPort();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/indirizzi/verifica?cap=99999"))
                .GET()
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(500, httpResponse.statusCode());

        mockServer.verify(
                request()
                    .withMethod("GET")
                    .withPath("/api/indirizzi/verifica")
                    .withQueryStringParameter("cap", "99999"),
                VerificationTimes.once()
        );
    }

    @Test
    void risposta_timeout() throws Exception {
        mockServer
                .when(
                    request()
                        .withMethod("GET")
                        .withPath("/api/indirizzi/verifica")
                        .withQueryStringParameter("cap", "88888")
                )
                .respond(
                    response()
                        .withStatusCode(504)
                );

        String baseUrl = "http://localhost:" + mockServer.getLocalPort();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/indirizzi/verifica?cap=88888"))
                .GET()
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertEquals(504, httpResponse.statusCode());

        mockServer.verify(
                request()
                    .withMethod("GET")
                    .withPath("/api/indirizzi/verifica")
                    .withQueryStringParameter("cap", "88888"),
                VerificationTimes.once()
        );
    }
}
