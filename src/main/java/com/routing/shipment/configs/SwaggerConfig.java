package com.routing.shipment.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Shipment Service",
                version = "1.0",
                description = "Shipment Service API",
                contact = @Contact(
                        name = "The interviewee Team",
                        email = "paulkabaiku023@gmail.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8032", description = "Local Development Server")
        }
)
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI();
    }
}
