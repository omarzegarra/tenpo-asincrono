package com.tenpo.asincrono.proxy;

import com.tenpo.asincrono.service.CacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PercentageServiceClientTest {

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private PercentageServiceClient client;

    @Test
    void fetchPercentage_emitsValueAndCaches_whenRatioLessThan095() {
        // choose numbers with min/max < 0.95 to trigger success branch
        double a = 10.0;
        double b = 100.0;

        when(cacheService.put(anyString(), anyDouble())).thenReturn(Mono.just(Boolean.TRUE));

        StepVerifier.create(client.fetchPercentage(a, b))
                .assertNext(val -> {
                    // Due to randomness we only assert range
                    org.junit.jupiter.api.Assertions.assertTrue(val >= 0.0 && val <= 100.0);
                })
                .verifyComplete();
    }

    @Test
    void fetchPercentage_errors_whenRatioGreaterOrEqual095() {
        // same numbers => min/max = 1.0 -> error
        double a = 100.0;
        double b = 100.0;

        StepVerifier.create(client.fetchPercentage(a, b))
                .expectError()
                .verify();
    }
}
