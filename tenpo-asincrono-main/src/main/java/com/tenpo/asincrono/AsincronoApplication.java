package com.tenpo.asincrono;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;


@EnableR2dbcRepositories
@SpringBootApplication()
public class AsincronoApplication {

	public static void main(String[] args) {
		SpringApplication.run(AsincronoApplication.class, args);
	}

}
