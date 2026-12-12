package com.tripservice.tripservice;

import com.tripservice.tripservice.Config.Horario;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

// Sin el usuario "user" con clave generada que crea Spring Boot: el login es con JWT (D22).
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableJpaAuditing
public class TripServiceApplication {

	public static void main(String[] args) {
		Horario.fijar();
		SpringApplication.run(TripServiceApplication.class, args);
	}

}
