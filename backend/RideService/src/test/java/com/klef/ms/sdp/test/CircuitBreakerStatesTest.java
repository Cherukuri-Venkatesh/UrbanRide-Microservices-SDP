package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

public class CircuitBreakerStatesTest {

    @Test
    void testAllFourCircuitBreakerStates() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .failureRateThreshold(50.0f)
                .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        CircuitBreaker circuitBreaker = registry.circuitBreaker("DriverService");

        assertNotNull(circuitBreaker);

        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        System.out.println("CIRCUIT BREAKER STATE 1: " + circuitBreaker.getState());

        circuitBreaker.transitionToOpenState();
        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        System.out.println("CIRCUIT BREAKER STATE 2: " + circuitBreaker.getState());

        circuitBreaker.transitionToHalfOpenState();
        assertEquals(CircuitBreaker.State.HALF_OPEN, circuitBreaker.getState());
        System.out.println("CIRCUIT BREAKER STATE 3: " + circuitBreaker.getState());

        circuitBreaker.transitionToDisabledState();
        assertEquals(CircuitBreaker.State.DISABLED, circuitBreaker.getState());
        System.out.println("CIRCUIT BREAKER STATE 4: " + circuitBreaker.getState());

        circuitBreaker.transitionToClosedState();
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        System.out.println("CIRCUIT BREAKER RESET TO: " + circuitBreaker.getState());
    }
}
