package com.tenpo.asincrono.service;

import com.tenpo.asincrono.dto.CalcResponse;
import com.tenpo.asincrono.proxy.PercentageServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculationServiceTest {

    @Mock
    private PercentageServiceClient percentageServiceClient;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private CalculationService calculationService;

    private final double n1 = 80.0;
    private final double n2 = 20.0;

    @BeforeEach
    void setup() {
    }

    @Test
    void calculate_usesExternalPercentage_whenClientSucceeds() {
        // given
        when(percentageServiceClient.fetchPercentage(eq(n1), eq(n2)))
                .thenReturn(Mono.just(10.0)); // 10%

        // when
        Mono<CalcResponse> result = calculationService.calculate(n1, n2);

        // then
        StepVerifier.create(result)
                .assertNext(resp -> {
                    // base = 100, discount 10% => 90.0
                    org.junit.jupiter.api.Assertions.assertEquals(90.0, resp.result());
                    org.junit.jupiter.api.Assertions.assertEquals(10.0, resp.percentageUsed());
                    org.junit.jupiter.api.Assertions.assertEquals("percentageServiceClient service", resp.source());
                })
                .verifyComplete();
    }

    @Test
    void calculate_fallsBackToCache_whenClientFailsAndCacheHasValue() {
        // given
        when(percentageServiceClient.fetchPercentage(eq(n1), eq(n2)))
                .thenReturn(Mono.error(new RuntimeException("down")));
        // cache key = String.valueOf(n1+n2) => "100.0"
        when(cacheService.get(eq(String.valueOf(n1 + n2)))).thenReturn(Mono.just(25.0)); // 25% from cache

        // when
        Mono<CalcResponse> result = calculationService.calculate(n1, n2);

        // then
        StepVerifier.create(result)
                .assertNext(resp -> {
                    // base 100 - 25% => 75
                    org.junit.jupiter.api.Assertions.assertEquals(75.0, resp.result());
                    org.junit.jupiter.api.Assertions.assertEquals(25.0, resp.percentageUsed());
                    org.junit.jupiter.api.Assertions.assertEquals("cache service", resp.source());
                })
                .verifyComplete();
    }

    @Test
    void calculate_errors_whenClientFailsAndNoCache() {
        // given
        when(percentageServiceClient.fetchPercentage(eq(n1), eq(n2)))
                .thenReturn(Mono.error(new RuntimeException("down")));
        when(cacheService.get(eq(String.valueOf(n1 + n2)))).thenReturn(Mono.empty());

        // when
        Mono<CalcResponse> result = calculationService.calculate(n1, n2);

        // then
        StepVerifier.create(result)
                .expectErrorSatisfies(ex ->
                        org.junit.jupiter.api.Assertions.assertTrue(ex.getMessage().contains("No hay valor cacheado disponible"))
                )
                .verify();
    }
}
