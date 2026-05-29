package com.ems;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

// @Component
public class DataInitializer {

    // @Bean
    public CommandLineRunner loadData(DataSeedingService seedingService) {
        return (args) -> {
            try {
                // seedingService.seedData();
                System.out.println("════════════════════════════════════════");
                System.out.println("  DATA INITIALIZATION COMPLETE");
                System.out.println("════════════════════════════════════════");
            } catch (Exception e) {
                System.err.println("❌ Data initialization failed: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}
