package com.todolist.Todolist_BE.configurations.Swagger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.beans.factory.annotation.Value;
import io.swagger.v3.oas.models.servers.Server;


@Configuration
public class SwaggerConfig {
    @Value("${app.swagger.server-url}")
    private String serverUrl;

    @Value("${app.swagger.server-description}")
    private String serverDescription;

    @Bean
    public OpenAPI customOpenAPI() {
        Server server = new Server();
        server.setUrl(serverUrl);
        server.setDescription(serverDescription);

        Info info = new Info()
                .title("To do list API")
                .version("1.0.0")
                .description("API documentation for the CRM system")
                .contact(new Contact().name("Huynh Quoc Viet"));

        return new OpenAPI().info(info).addServersItem(server);
    }
}
