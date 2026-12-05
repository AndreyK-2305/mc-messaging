package com.pragma.messaging.infrastructure.documentation;

import com.pragma.messaging.infrastructure.constants.HttpConstants;
import com.pragma.messaging.infrastructure.constants.InfrastructureProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@SecurityScheme(
        name = HttpConstants.TOKEN_SCHEME,
        type = SecuritySchemeType.APIKEY,
        in = io.swagger.v3.oas.annotations.enums.SecuritySchemeIn.HEADER,
        paramName = HttpConstants.SERVICE_TOKEN_HEADER
)
public class OpenApiConfiguration {

    @Bean
    public OpenAPI customOpenApi(
            @Value(InfrastructureProperties.APP_DESCRIPTION) String description,
            @Value(InfrastructureProperties.APP_VERSION) String version
    ) {
        return new OpenAPI()
                .info(new Info()
                        .title("Messaging API")
                        .version(version)
                        .description(description));
    }
}