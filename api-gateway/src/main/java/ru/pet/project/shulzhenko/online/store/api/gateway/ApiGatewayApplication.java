package ru.pet.project.shulzhenko.online.store.api.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {

	//todo: добавить сквозной uuid
	//todo: исправить все LogType и ErrorType
	//todo: добавить везде javadoc
	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

}