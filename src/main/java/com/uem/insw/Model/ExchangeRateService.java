package com.uem.insw.Model;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Obtiene el tipo de cambio EUR/USD en el momento de la consulta llamando a la
 * API pública de Frankfurter (datos del Banco Central Europeo, sin API key):
 *
 *   GET https://api.frankfurter.dev/v1/latest?base=EUR&symbols=USD
 *   -> {"amount":1.0,"base":"EUR","date":"2026-12-19","rates":{"USD":1.16}}
 *
 * Ver README.md para la justificación de esta solución.
 */
public class ExchangeRateService {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateService.class);

    public static final String DEFAULT_URL = "https://api.frankfurter.dev/v1/latest?base=EUR&symbols=USD";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String url;

    public ExchangeRateService() {
        this(DEFAULT_URL);
    }

    public ExchangeRateService(String url) {
        this.url = url;
    }

    /** Devuelve cuántos USD vale 1 EUR ahora mismo. Lanza IOException si no se puede obtener. */
    public double getEurUsdRate() throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("El servicio de cambio respondió con HTTP " + response.statusCode());
            }
            JsonNode usd = mapper.readTree(response.body()).path("rates").path("USD");
            if (!usd.isNumber()) {
                throw new IOException("Respuesta inesperada del servicio de cambio");
            }
            log.info("Tipo de cambio EUR/USD obtenido: {}", usd.asDouble());
            return usd.asDouble();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Consulta del tipo de cambio interrumpida", e);
        }
    }
}