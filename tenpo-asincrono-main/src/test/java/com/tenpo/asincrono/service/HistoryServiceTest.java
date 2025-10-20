package com.tenpo.asincrono.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tenpo.asincrono.persistence.entity.CallHistory;
import com.tenpo.asincrono.persistence.repository.CallHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private CallHistoryRepository repository;

    private ObjectMapper mapper;

    @InjectMocks
    private HistoryService historyService;

    @BeforeEach
    void init() {
        mapper = new ObjectMapper();
        // Mockito can't inject the mapper recorded above automatically into @InjectMocks,
        // but HistoryService only uses it internally; we create a fresh instance through reflection if needed.
    }

    @Test
    void recordReactive_savesOk_whenResponseIsPresent() {
        when(repository.save(any(CallHistory.class))).thenAnswer(inv -> {
            CallHistory h = inv.getArgument(0);
            h.setId(1L);
            return Mono.just(h);
        });

        Mono<Void> result = historyService.recordReactive(LocalDateTime.now(), "/api/calc",
                new Object(){ public final String p="1"; }, new Object(){ public final String r="ok"; }, null);

        StepVerifier.create(result).verifyComplete();
    }

    @Test
    void recordReactive_savesOk_whenErrorIsPresent() {
        when(repository.save(any(CallHistory.class))).thenAnswer(inv -> {
            CallHistory h = inv.getArgument(0);
            h.setId(2L);
            return Mono.just(h);
        });

        Mono<Void> result = historyService.recordReactive(LocalDateTime.now(), "/api/calc",
                new Object(){ public final String p="1"; }, null, "boom");

        StepVerifier.create(result).verifyComplete();
    }

    @Test
    void getHistory_sortsDescAndPaginates() {
        CallHistory h1 = new CallHistory();
        h1.setId(1L); h1.setTimestamp(LocalDateTime.now().minusMinutes(3));
        CallHistory h2 = new CallHistory();
        h2.setId(2L); h2.setTimestamp(LocalDateTime.now().minusMinutes(2));
        CallHistory h3 = new CallHistory();
        h3.setId(3L); h3.setTimestamp(LocalDateTime.now().minusMinutes(1));

        when(repository.findAll()).thenReturn(Flux.fromIterable(List.of(h1, h2, h3)));

        StepVerifier.create(historyService.getHistory(1, 1)) // page=1,size=1 -> skip first newest, take next
                .assertNext(h -> org.junit.jupiter.api.Assertions.assertEquals(2L, h.getId()))
                .verifyComplete();
    }
}
