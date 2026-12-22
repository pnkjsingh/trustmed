package com.trustMed.claimService;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ClaimServiceApplicationTests {

    @Test
    void contextLoads() {

        System.out.println(
                "ClaimService test context loaded successfully!"
        );
    }
}