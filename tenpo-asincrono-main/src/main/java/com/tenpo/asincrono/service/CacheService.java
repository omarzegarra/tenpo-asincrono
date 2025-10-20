package com.tenpo.asincrono.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Log4j2
public class CacheService {

    @Qualifier("manualReactiveStringRedisTemplate")
    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);

    public Mono<Boolean> put(String key, Double value) {
      return  reactiveStringRedisTemplate.opsForValue()
                .set(key, value.toString(), CACHE_TTL);
    }

    public Mono<Double> get(String key) {
        return reactiveStringRedisTemplate.opsForValue()
                .get(key)
                .map(Double::parseDouble);
    }

    @PostConstruct
    public void checkConnection() {
        reactiveStringRedisTemplate
                .opsForValue()
                .set("test-key", "OK")
                .flatMap(v -> reactiveStringRedisTemplate.opsForValue().get("test-key"))
                .doOnNext(val -> log.error("Redis connected! Value: " + val))
                .subscribe();
    }
}
