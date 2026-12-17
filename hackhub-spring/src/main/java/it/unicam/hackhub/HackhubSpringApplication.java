package it.unicam.hackhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // attiva lo scheduler del Tempo (UC20)
public class HackhubSpringApplication {

	public static void main(String[] args) {
		SpringApplication.run(HackhubSpringApplication.class, args);
	}

}