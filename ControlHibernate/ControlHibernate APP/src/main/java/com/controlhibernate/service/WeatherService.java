package com.controlhibernate.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Map;

/**
 * Simple weather fetcher using the open-meteo API (no API key required).
 * Falls back to "Desconocido" if the request fails.
 */
public class WeatherService {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    // Default to Madrid coordinates; can be changed if needed.
    private final double latitude = 39.4699;//VALENCIA
    private final double longitude = 0.3763;

    private static final Map<Integer, String> CODE_TO_TEXT = Map.ofEntries(
            Map.entry(0, "Cielo despejado"),
            Map.entry(1, "Principalmente despejado"),
            Map.entry(2, "Parcialmente nublado"),
            Map.entry(3, "Nublado"),
            Map.entry(45, "Niebla"),
            Map.entry(48, "Escarcha"),
            Map.entry(51, "Llovizna ligera"),
            Map.entry(53, "Llovizna"),
            Map.entry(55, "Llovizna intensa"),
            Map.entry(61, "Lluvia ligera"),
            Map.entry(63, "Lluvia"),
            Map.entry(65, "Lluvia intensa"),
            Map.entry(71, "Nieve ligera"),
            Map.entry(73, "Nieve"),
            Map.entry(75, "Nieve intensa"),
            Map.entry(95, "Tormenta"),
            Map.entry(99, "Tormenta fuerte")
    );

    public String getWeather(LocalDate date) {
        try {
            URI uri = URI.create(String.format("https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,weather_code", latitude, longitude));
            HttpRequest request = HttpRequest.newBuilder().uri(uri).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = mapper.readTree(response.body());
                JsonNode current = root.path("current");
                int code = current.path("weather_code").asInt(-1);
                double temp = current.path("temperature_2m").asDouble(Double.NaN);
                String text = CODE_TO_TEXT.getOrDefault(code, "Tiempo desconocido");
                if (!Double.isNaN(temp)) {
                    return String.format("%s (%.1f°C)", text, temp);
                }
                return text;
            }
        } catch (IOException | InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        return "Desconocido";
    }
}
