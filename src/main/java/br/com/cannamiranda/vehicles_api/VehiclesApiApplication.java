package br.com.cannamiranda.vehicles_api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Vehicles API",
        version = "1.0.0",
        description = "Resilient REST API for vehicle management with real-time USD currency conversion and fallback.")
)
public class VehiclesApiApplication {
	public static void main(String[] args) {
		SpringApplication.run(VehiclesApiApplication.class, args);
	}
}
