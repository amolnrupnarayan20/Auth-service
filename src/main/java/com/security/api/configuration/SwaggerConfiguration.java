package com.security.api.configuration;

import com.security.api.common.constants.SwaggerConstants;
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
                        .title(SwaggerConstants.TITLE)
                        .version(SwaggerConstants.VERSION)
                        .description(SwaggerConstants.DESCRIPTION)

                )
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes(securitySchemeName,new SecurityScheme()
                                .name(securitySchemeName).type(SecurityScheme.Type.HTTP).scheme(SwaggerConstants.SCHEME).bearerFormat(SwaggerConstants.BEARER_FORMAT)));
    }
}
