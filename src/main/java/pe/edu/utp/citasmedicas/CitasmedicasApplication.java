package pe.edu.utp.citasmedicas;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class CitasmedicasApplication {

	public static void main(String[] args) {
		SpringApplication.run(CitasmedicasApplication.class, args);
	}

	@Bean
	public Clock relojNegocio() {
		return Clock.system(ZoneId.of("America/Lima"));
	}
}
