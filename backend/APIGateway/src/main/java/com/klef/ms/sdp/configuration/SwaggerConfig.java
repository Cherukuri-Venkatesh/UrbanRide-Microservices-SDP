package com.klef.ms.sdp.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        String description = """
                ### Project: PS018 — Real-Time Urban Ride Dispatch & Mobility Orchestration System
                **Course:** 24SDCS03A — SOA Programming and Microservices (KL University)  
                **Team ID:** `PS18-S-05-02`

                | Role | Student ID | Name |
                |---|---|---|
                | Team Lead | `2400032597` | **Cherukuri Venkatesh** |
                | Team Member | `2400031390` | **Shaik Farmaan** |
                | Team Member | `2400031800` | **Koppula Lohith Reddy** |

                ---

                ### Select a Service Definition (Open & Execute All Microservice APIs)
                Use the **Select a definition** dropdown at the top-right (or click a link below) to switch to any service and execute all endpoints directly through **API Gateway (`9000`)**:

                * [**User Service API** (`/users/**`, `/bookings/**`)](?urls.primaryName=User%20Service) — JWT Auth, RBAC, User & Booking Management
                * [**Ride Service API** (`/ride/**`)](?urls.primaryName=Ride%20Service) — Ride Dispatch, Fare Calculation, Status Lifecycle
                * [**Driver Service API** (`/api/drivers/**`)](?urls.primaryName=Driver%20Service) — Driver Availability, Live GPS Location, Fleet Vehicles

                > **Note:** For protected `User Service` endpoints, first run `POST /users/login` (e.g. `admin1@gamil.com` / `123456`), copy the `token`, and paste it into the **Authorize** button.
                """;

        return new OpenAPI()
                .servers(List.of(new Server().url("/")))
                .info(new Info()
                        .title("UrbanRide Microservices — API Gateway")
                        .version("1.0")
                        .description(description)
                        .contact(new Contact()
                                .name("Team PS18-S-05-02 | KL University")
                                .email("2400032597@kluniversity.in")));
    }
}
