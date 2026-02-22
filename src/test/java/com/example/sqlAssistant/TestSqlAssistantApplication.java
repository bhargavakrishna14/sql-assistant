package com.example.sqlAssistant;

import org.springframework.boot.SpringApplication;

public class TestSqlAssistantApplication {

	public static void main(String[] args) {
		SpringApplication.from(SqlAssistantApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
