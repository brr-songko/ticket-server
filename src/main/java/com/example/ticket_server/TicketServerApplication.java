package com.example.ticket_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class TicketServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TicketServerApplication.class, args);
	}

}
