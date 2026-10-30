package com.klef.ms.sdp.configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import io.github.resilience4j.core.registry.RegistryEventConsumer;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CircuitBreakerEventConfig {

    @Bean
    public RegistryEventConsumer<CircuitBreaker> circuitBreakerEventConsumer() {
        return new RegistryEventConsumer<CircuitBreaker>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> entryAddedEvent) {
                entryAddedEvent.getAddedEntry().getEventPublisher()
                        .onStateTransition(event -> {
                            System.out.println("==================================================");
                            System.out.println("CIRCUIT BREAKER: [" + event.getCircuitBreakerName() + "]");
                            System.out.println("STATE TRANSITION: " + event.getStateTransition());
                            System.out.println("CURRENT STATE: " + event.getStateTransition().getToState());
                            System.out.println("==================================================");
                        });
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> entryRemoveEvent) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> entryReplacedEvent) {
            }
        };
    }

    @Bean
    public ApplicationRunner eagerInitCircuitBreakers(CircuitBreakerRegistry registry) {
        return args -> {
            registry.circuitBreaker("DriverService");
            registry.circuitBreaker("RideService");
        };
    }
}
