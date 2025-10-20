package com.tenpo.asincrono.controller;

import com.tenpo.asincrono.persistence.entity.CallHistory;
import com.tenpo.asincrono.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryControllerTest {

    @Mock
    private HistoryService historyService;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        HistoryController controller = new HistoryController(historyService);
        this.webTestClient = WebTestClient.bindToController(controller).build();
    }

    @Test
    void list_returnsPagedHistory() {
        CallHistory h = new CallHistory();
        h.setId(10L);
        h.setTimestamp(LocalDateTime.now());
        when(historyService.getHistory(eq(1), eq(2))).thenReturn(Flux.fromIterable(List.of(h)));

        webTestClient.get()
                .uri("/v1/api/history?page=1&size=2")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(CallHistory.class)
                .hasSize(1)
                .consumeWith(resp -> {
                    List<CallHistory> body = resp.getResponseBody();
                    org.junit.jupiter.api.Assertions.assertNotNull(body);
                    org.junit.jupiter.api.Assertions.assertEquals(10L, body.get(0).getId());
                });
    }
}
