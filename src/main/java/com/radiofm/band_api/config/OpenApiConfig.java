package com.radiofm.band_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Bands API")
                        .description("""
                                RESTful API providing access to music bands data with support for:
                                - Full-text search (name, genre, biography)
                                - Genre filtering
                                - Plays range filtering
                                - Sorting by name, plays, or genre
                                - Pagination
                                - Top bands ranking
                                - Manual cache refresh
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Isobar.fm")
                                .url("https://isobar.fm"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local development server")
                ));
    }
}
