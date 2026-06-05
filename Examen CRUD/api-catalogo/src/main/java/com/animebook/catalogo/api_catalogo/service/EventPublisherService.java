package com.animebook.catalogo.api_catalogo.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class EventPublisherService {
    // MANTENIMIENTO PERFECTIVO: servicio centralizado para publicar eventos hacia Nest
    private final RestTemplate restTemplate;

    @Value("${api.nestjs.url:http://localhost:3000/events}")
    private String nestUrl;

    public void publish(String entity, String action, String title, String description, Object payloadDto) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("source", "api-catalogo-spring");
            body.put("entity", entity);
            body.put("action", action);
            body.put("title", title);
            body.put("description", description);
            body.put("payload", payloadDto);
            body.put("occurredAt", java.time.Instant.now().toString()); // MANTENIMIENTO ADAPTATIVO: ISO-8601 UTC
            restTemplate.postForEntity(nestUrl, body, Void.class);
            log.info("Evento enviado a Nest: {} {}", action, entity);
        } catch (Exception ex) {
            log.error("Error enviando evento {} {}: {}", action, entity, ex.getMessage());
        }
    }
}
