package com.example.gestione_ordini.client;

import com.example.gestione_ordini.exceptions.GenericException;
import com.example.gestione_ordini.exceptions.InvalidCapException;
import com.example.gestione_ordini.exceptions.TimeoutException;
import com.example.gestione_ordini.model.response.AddressResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

@Component
public class AddressClient {

    private final RestClient restClient;

    public AddressClient(@Value("${external.address.base-url}") String baseUrl, @Value("${external.address.timeout-seconds}") Long timeoutSeconds) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public AddressResponse verificaCap(String cap) {
        try {
            AddressResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/indirizzi/verifica")
                            .queryParam("cap", cap)
                            .build())
                    .retrieve()
                    .body(AddressResponse.class);

            if (response == null || !Boolean.TRUE.equals(response.isValido())) {
                throw new InvalidCapException("Il CAP inserito non è valido: " + cap);
            }

            return response;

        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof HttpTimeoutException || e.getCause() instanceof SocketTimeoutException) {
                throw new TimeoutException("Chiamata al servizio terminata in errore per timeout.");
            }
            throw new GenericException("Errore di rete nella chiamata al servizio esterno");
        } catch (RestClientException e) {
            throw new GenericException("Errore nella chiamata al servizio esterno");
        }
    }
}
