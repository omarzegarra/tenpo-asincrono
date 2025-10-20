package com.tenpo.asincrono.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tenpo.asincrono.persistence.entity.CallHistory;
import com.tenpo.asincrono.persistence.repository.CallHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Comparator;


@Service
@RequiredArgsConstructor
public class HistoryService {
    private final CallHistoryRepository repository;
    private final ObjectMapper mapper;


    public Mono<Void> recordReactive(LocalDateTime timestamp, String endpoint, Object params, Object response, String error) {
        CallHistory h = new CallHistory();
        h.setTimestamp(timestamp);
        h.setEndpoint(endpoint);
        try { h.setParameters(mapper.writeValueAsString(params)); } catch (Exception e) { h.setParameters("{}"); }
        if (response != null) {
            try { h.setResponse(mapper.writeValueAsString(response)); } catch (Exception e) { h.setResponse(""); }
            h.setError(false);
        } else {
            h.setResponse(error);
            h.setError(true);
        }
        return repository.save(h).then();
    }
    public Flux<CallHistory> getHistory(int page, int size) {
        return repository.findAll()
                .sort(Comparator.comparing(CallHistory::getTimestamp).reversed())
                .skip((long) page * size)
                .take(size);
    }
}


