package com.labresource.platform;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class KafkaTestRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        System.out.println(
                "Kafka startup test skipped. External Kafka is not configured."
        );
    }
}