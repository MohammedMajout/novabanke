package com.novabank.novabank;

import org.springframework.boot.SpringApplication;
import org.testcontainers.utility.TestcontainersConfiguration;

public class TestNovabankApplication {

	public static void main(String[] args) {
		SpringApplication.from(NovabankApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
