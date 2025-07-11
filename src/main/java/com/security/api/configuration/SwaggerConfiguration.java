package com.security.api.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    @Bean
    public OpenAPI customOpenAPI(){
        final String securitySchemeName="bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("JWT Authentication & Authorization API")
                        .version("1.0")
                        .description("This API provides secure authentication and role-based authorization using JSON Web Tokens (JWT). Users can register, log in, and access protected resources based on their assigned roles. The API includes endpoints for token generation, validation, user management," +
                                " and access control to ensure secure and efficient interaction across services")

                )
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes(securitySchemeName,new SecurityScheme()
                                .name(securitySchemeName).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
