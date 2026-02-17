package edu.eci.arsw.blueprints.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("ARSW Blueprints REST API")
                        .version("1.0.0")
                        .description("""
                                REST API for managing architectural blueprints.
                                
                                Features:
                                - Full CRUD operations for blueprints
                                - PostgreSQL persistence with JPA
                                - Blueprint filtering (redundancy removal, undersampling)
                                - Uniform API responses with ApiResponse<T>
                                - Proper HTTP status codes
                                - API versioning (/api/v1)
                                
                                Developed for ARSW Lab #4 - Escuela Colombiana de Ingeniería
                                Java 21 / Spring Boot 3.3.x
                                """)
                        .contact(new Contact()
                                .name("ARSW - Arquitecturas de Software")
                                .url("https://www.escuelaing.edu.co")
                                .email("arsw@escuelaing.edu.co"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT"))
                )
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local development server"),
                        new Server()
                                .url("https://api.blueprints.com")
                                .description("Production server (example)")
                ));
    }
}

