package com.tenpo.asincrono.controller;

import com.tenpo.asincrono.dto.CalcRequest;
import com.tenpo.asincrono.dto.CalcResponse;
import com.tenpo.asincrono.service.CalculationService;
import com.tenpo.asincrono.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalcControllerTest {

    @Mock
    private CalculationService calculationService;

    @Mock
    private HistoryService historyService;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        CalcController controller = new CalcController(calculationService, historyService);
        this.webTestClient = WebTestClient.bindToController(controller).build();
    }

    @Test
    void calc_returnsOk_onSuccess() {
        CalcResponse resp = CalcResponse.builder()
                .result(90.0).percentageUsed(10.0).source("percentageServiceClient service").build();

        when(calculationService.calculate(eq(80.0), eq(20.0))).thenReturn(Mono.just(resp));
        when(historyService.recordReactive(any(LocalDateTime.class), any(String.class), any(), any(), any()))
                .thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/api/v1/calc")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CalcRequest(80.0, 20.0))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.result").isEqualTo(90.0)
                .jsonPath("$.percentageUsed").isEqualTo(10.0)
                .jsonPath("$.source").isEqualTo("percentageServiceClient service");
    }

    @Test
    void calc_returnsServiceUnavailable_onError() {
        when(calculationService.calculate(eq(10.0), eq(10.0)))
                .thenReturn(Mono.error(new RuntimeException("boom")));
        when(historyService.recordReactive(any(LocalDateTime.class), any(String.class), any(), any(), any()))
                .thenReturn(Mono.empty());

        webTestClient.post()
                .uri("/api/v1/calc")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new CalcRequest(10.0, 10.0))
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.source").isEqualTo("exception");
    }
}
