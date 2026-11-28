package com.klef.ms.sdp.configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.resource.ResourceTransformerChain;
import org.springframework.web.servlet.resource.TransformedResource;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        String description = """
                **Project:** PS018 — Real-Time Urban Ride Dispatch & Mobility Orchestration System  
                **Course:** 24SDCS03A — SOA Programming and Microservices (KL University)  
                **Team ID:** `PS18-S-05-02`

                | Role | Student ID | Name |
                |---|---|---|
                | Team Lead | `2400032597` | **Cherukuri Venkatesh** |
                | Team Member | `2400031390` | **Shaik Farmaan** |
                | Team Member | `2400031800` | **Koppula Lohith Reddy** |
                """;

        return new OpenAPI()
                .servers(List.of(new Server().url("/")))
                .info(new Info()
                        .title("UrbanRide Microservices — API Gateway")
                        .version("1.0")
                        .description(description));
    }

    @Bean
    public SwaggerIndexTransformer indexPageTransformer(
            SwaggerUiConfigProperties swaggerUiConfig,
            SwaggerUiOAuthProperties swaggerUiOAuthProperties,
            SwaggerWelcomeCommon swaggerWelcomeCommon,
            ObjectMapperProvider objectMapperProvider) {
        return new SwaggerIndexPageTransformer(
                swaggerUiConfig, swaggerUiOAuthProperties, swaggerWelcomeCommon, objectMapperProvider) {
            @Override
            public Resource transform(HttpServletRequest request, Resource resource,
                    ResourceTransformerChain transformerChain) throws IOException {
                if (resource.getURL().toString().endsWith("/index.html")) {
                    try (InputStream is = resource.getInputStream()) {
                        String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                        String customCss = """
                                <style>
                                  .swagger-ui .topbar .topbar-wrapper {
                                    display: flex !important;
                                    flex-direction: row !important;
                                    align-items: center !important;
                                    justify-content: space-between;
                                  }
                                  .swagger-ui .topbar a {
                                    flex: 0 0 auto !important;
                                    max-width: fit-content !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper {
                                    flex: 1 1 auto !important;
                                    display: flex !important;
                                    justify-content: center !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper .select-label {
                                    justify-content: center !important;
                                    max-width: 520px !important;
                                  }
                                  .swagger-ui .topbar .download-url-wrapper .select-label span {
                                    flex: 0 0 auto !important;
                                    text-align: center !important;
                                  }
                                </style>
                                </head>""";
                        html = html.replace("</head>", customCss);
                        return new TransformedResource(resource, html.getBytes(StandardCharsets.UTF_8));
                    }
                }
                return super.transform(request, resource, transformerChain);
            }
        };
    }
}
