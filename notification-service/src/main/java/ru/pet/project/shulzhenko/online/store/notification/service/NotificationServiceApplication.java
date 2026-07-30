package ru.pet.project.shulzhenko.online.store.notification.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
		"ru.pet.project.shulzhenko.online.store.common.core",
		"ru.pet.project.shulzhenko.online.store.notification.service"
})
@EnableR2dbcRepositories(basePackages = {
		"ru.pet.project.shulzhenko.online.store.common.core",
		"ru.pet.project.shulzhenko.online.store.notification.service.repository"
})
public class NotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(NotificationServiceApplication.class, args);
	}

}