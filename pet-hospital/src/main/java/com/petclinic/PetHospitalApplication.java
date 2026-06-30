package com.petclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PetHospitalApplication {
	public static void main(String[] args) {
		SpringApplication.run(PetHospitalApplication.class, args);
	}
}
