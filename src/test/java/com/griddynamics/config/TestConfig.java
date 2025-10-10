package com.griddynamics.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/**
 * Test configuration for integration tests.
 */
@TestConfiguration
@Profile("test")
public class TestConfig {
    
    // This configuration can be used to override beans for testing
    // if needed in the future
}
