package com.tenpo.asincrono.controller;

import com.tenpo.asincrono.dto.CalcRequest;
import com.tenpo.asincrono.dto.CalcResponse;
import com.tenpo.asincrono.service.CalculationService;
import com.tenpo.asincrono.service.HistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Log4j2
public class CalcController {
    private final CalculationService calcService;
    private final HistoryService historyService;


    @PostMapping("v1/calc")
    public Mono<ResponseEntity<CalcResponse>> calc(@RequestBody CalcRequest req) {
        LocalDateTime started = LocalDateTime.now();
        log.info("Iniciando el servicio de calculo, body:{} ",req);
        return calcService.calculate(req.num1(), req.num2())
                .flatMap(resp -> {
                    // registrar historial de forma reactiva
                    historyService.recordReactive(started, "/api/calc", req, resp, null)
                            .subscribe();
                    log.info("Se realiza el calculo de manera exitosa");
                    return Mono.just(ResponseEntity.ok(resp));
                })
                .onErrorResume(Exception.class, ex -> {
                    log.error(ex.getMessage());
                    historyService.recordReactive(started, "/api/calc", req, null, ex.getMessage()).subscribe();
                    return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                            .body(new CalcResponse(0.0, 0.0, "exception")));
                });
    }
}

