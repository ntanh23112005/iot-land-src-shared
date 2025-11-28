package com.iot.iotland.common.runner;

import com.iot.iotland.common.utils.IoTCodeGenerator;
import com.iot.iotland.domain.entity.Domain;
import com.iot.iotland.domain.mapper.DomainMapper;
import com.iot.iotland.sensor.service.SensorCodeUpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CommandLineRunner to regenerate IoT codes on application startup
 * Set spring.iot.regenerate-codes=true in application.yml to enable
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CodeRegenerationRunner implements CommandLineRunner {

    private final DomainMapper domainMapper;
    private final IoTCodeGenerator codeGenerator;
    private final SensorCodeUpdateService sensorCodeUpdateService;

    @Override
    public void run(String... args) throws Exception {
        // Check if regeneration is requested via command line args
        boolean shouldRegenerate = false;
        for (String arg : args) {
            if ("--regenerate-codes".equals(arg)) {
                shouldRegenerate = true;
                break;
            }
        }

        if (!shouldRegenerate) {
            log.info("Code regeneration skipped. Use --regenerate-codes to enable.");
            return;
        }

        log.info("=== Starting IoT Code Regeneration ===");

        // Regenerate Domain codes
        try {
            log.info("Regenerating Domain codes...");
            List<Domain> allDomains = domainMapper.findAll();
            int domainCount = 0;
            for (Domain domain : allDomains) {
                String newCode = codeGenerator.generateCodeForDomain(domain);
                domainMapper.updateCode(domain.getDomainId(), newCode);
                domainCount++;
            }
            log.info("✓ Domain codes regenerated: {} records", domainCount);
        } catch (Exception e) {
            log.error("✗ Error regenerating Domain codes", e);
        }

        // Regenerate Sensor codes
        try {
            log.info("Regenerating Sensor codes...");
            sensorCodeUpdateService.updateAllSensorCodes(true);
            log.info("✓ Sensor codes regenerated successfully");
        } catch (Exception e) {
            log.error("✗ Error regenerating Sensor codes", e);
        }

        log.info("=== IoT Code Regeneration Completed ===");
    }
}
