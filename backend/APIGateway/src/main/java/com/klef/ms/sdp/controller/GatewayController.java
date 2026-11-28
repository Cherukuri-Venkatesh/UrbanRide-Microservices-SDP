package com.klef.ms.sdp.controller;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/gateway")
@Tag(name = "API Gateway", description = "UrbanRide Gateway Project & Service Discovery Overview")
public class GatewayController {

    private final DiscoveryClient discoveryClient;

    public GatewayController(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @Operation(summary = "Get Project & Team Details", description = "Returns UrbanRide PS018 project metadata and team details")
    @GetMapping("/info")
    public Map<String, Object> getProjectInfo() {
        return Map.of(
                "projectCode", "PS018",
                "projectTitle", "Real-Time Urban Ride Dispatch & Mobility Orchestration System",
                "course", "24SDCS03A - SOA Programming and Microservices",
                "team", "PS18-S-05-02",
                "members", List.of(
                        Map.of("id", "2400032597", "name", "Cherukuri Venkatesh", "role", "Team Lead"),
                        Map.of("id", "2400031390", "name", "Shaik Farmaan", "role", "Team Member"),
                        Map.of("id", "2400031800", "name", "Koppula Lohith Reddy", "role", "Team Member")
                )
        );
    }

    @Operation(summary = "List Registered Microservices", description = "Lists active services discovered by APIGateway from Eureka")
    @GetMapping("/services")
    public Map<String, Object> getDiscoveredServices() {
        List<String> services = discoveryClient.getServices();
        return Map.of(
                "registeredServices", services,
                "swaggerDefinitions", Map.of(
                        "User Service", "/user-openapi",
                        "Ride Service", "/ride-openapi",
                        "Driver Service", "/driver-openapi"
                )
        );
    }
}
