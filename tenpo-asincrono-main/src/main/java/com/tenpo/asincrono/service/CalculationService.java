package com.tenpo.asincrono.service;

import com.tenpo.asincrono.dto.CalcResponse;
import com.tenpo.asincrono.proxy.PercentageServiceClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Log4j2
public class CalculationService {

    private final PercentageServiceClient percentageServiceClient;
    private final CacheService cacheService;

    public Mono<CalcResponse> calculate(double num1, double num2) {
        String key = String.valueOf(num1 + num2);

        return percentageServiceClient.fetchPercentage(num1, num2)
                .map(value -> new Object[]{value, "percentageServiceClient service"})
                .onErrorResume(ex -> cacheService.get(key)
                        .doOnNext(v -> log.warn("Usando valor cacheado para key: {}", key))
                        .switchIfEmpty(Mono.error(new RuntimeException("No hay valor cacheado disponible", ex)))
                        .map(value -> new Object[]{value, "cache service"})
                )
                // Calcular resultado final
                .map(pair -> {
                    double percentage = (Double) pair[0];
                    String source = (String) pair[1];
                    double base = num1 + num2;
                    double finalAmount = base - (base * (percentage / 100));

                    log.info("Resultado final aplicando descuento: {}", finalAmount);

                    return CalcResponse.builder()
                            .percentageUsed(percentage)
                            .result(finalAmount)
                            .source(source)
                            .build();
                });
    }

}
