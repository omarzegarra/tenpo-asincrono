package com.tenpo.asincrono.proxy;


import com.tenpo.asincrono.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class PercentageServiceClient {
    //mockeando la llamada a un servicio externos
    private final CacheService cacheService;

    public Mono<Double> fetchPercentage(double num1, double num2) {
        String key = String.valueOf(num1+num2);

        // Intentar primero el servicio externo, pero por logica deberia de devolver lo cacheado pero
        // por critero de aceptacion
        return
                callExternalService(num1, num2)
                // Si responde correctamente → cachear y devolver
                .flatMap(value -> cacheService.put(key, value)
                        .thenReturn(value)
                );
    }

    private Mono<Double> callExternalService(double num1, double num2) {
        double min = Math.min(num1, num2);
        double max = Math.max(num1, num2);

        if ((min / max) < 0.95) {
            return Mono.just(Math.random()*100);
        } else {
            return Mono.error(new RuntimeException("External service failed"));
        }
    }
}
