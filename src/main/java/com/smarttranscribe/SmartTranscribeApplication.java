package com.smarttranscribe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties
public class SmartTranscribeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartTranscribeApplication.class, args);
        System.out.println("""
                ╔═══════════════════════════════════════════════╗
                ║      Smart Transcribe - Voice to Notes        ║
                ║         Automation System v1.0.0              ║
                ║  Server running at http://localhost:8080       ║
                ╚═══════════════════════════════════════════════╝
                """);
    }
}
