package com.iprody.crm.inquiry_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configuration for generation of documentation by Swagger.
 */
@Configuration
@Profile({"dev"})
public class OpenApiConfiguration {

    @Value("${swagger.info.title}")
    private String title;

    @Value("${swagger.info.description}")
    private String description;

    /**
     * Creating of OpenApi element that describe API surrounds.
     *
     * @return {@link OpenAPI} description of API documentation.
     */
    @Bean
    public OpenAPI inquiryServiceOpenAPI() {
        return new OpenAPI()
                .info(getInfo());
    }

    /**
     * Getting of information about the service.
     *
     * @return Info {@link Info} short API description.
     */
    private Info getInfo() {
        return new Info()
                .title(title)
                .description(description);
    }
}
