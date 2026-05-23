package com.smartmeeting;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class SmartMeetingApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring context assembles without errors
    }
}
