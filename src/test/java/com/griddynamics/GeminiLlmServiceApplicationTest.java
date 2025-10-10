package com.griddynamics;

import com.griddynamics.service.GeminiService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test to verify that the Spring Boot application context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class GeminiLlmServiceApplicationTest {

    @MockBean
    private GeminiService geminiService;

    @Test
    void contextLoads() {
        // This test will pass if the application context loads successfully
    }
}
