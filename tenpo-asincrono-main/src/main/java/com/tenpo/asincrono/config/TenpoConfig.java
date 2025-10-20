package com.tenpo.asincrono.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;

import java.time.Duration;

@Configuration
@Log4j2
public class TenpoConfig {
    @Value("${spring.redis.host}")
    private String host;

    @Value("${spring.redis.port}")
    private int port;

    @Bean
    public ObjectMapper  objectMapper(){
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

    @Bean("manualRedis")
    @Primary
    public ReactiveRedisConnectionFactory redisConnectionFactory() {
        log.info("Leyendo datos de configuracion de redis host:{},port:{}",host,port);
        return new LettuceConnectionFactory(host, port);
    }

    @Bean("manualReactiveStringRedisTemplate")
    public ReactiveStringRedisTemplate reactiveStringRedisTemplate
            (@Qualifier("manualRedis") ReactiveRedisConnectionFactory factory) {
        return new ReactiveStringRedisTemplate(factory);
    }

}
