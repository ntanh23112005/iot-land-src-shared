package com.iot.iotland.common.utils;

import com.iot.iotland.sensor.mapper.SensorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Utility class for generating IoT table codes
 * Format: <PREFIX>$<MILLISECONDS>$<ID>
 * Domain: DM$MILLISECOND$USER_ID
 * Sensor: DM$MILLISECOND$USER_ID$CodeSensor (CodeSensor: 001-999)
 */
@Component
public class IoTCodeGenerator {

    @Autowired
    private SensorMapper sensorMapper;

    /**
     * Generate User code: US$<milliseconds>$<userId>
     *
     * @param userId    User ID
     * @param createdAt Creation timestamp
     * @return Generated user code
     */
    public String generateUserCode(int userId, LocalDateTime createdAt) {
        long milliseconds = createdAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return String.format("US$%d$%d", milliseconds, userId);
    }

    /**
     * Generate Landplot code: LP$<milliseconds>$<landPlotId>
     *
     * @param landPlotId LandPlot ID
     * @param createdAt  Creation timestamp
     * @return Generated landplot code
     */
    public String generateLandPlotCode(int landPlotId, LocalDateTime createdAt) {
        long milliseconds = createdAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return String.format("LP$%d$%d", milliseconds, landPlotId);
    }

    /**
     * Generate Domain code: DM$<milliseconds>$<userId>
     *
     * @param userId    User ID that domain belongs to
     * @param createdAt Creation timestamp
     * @return Generated domain code
     */
    public String generateDomainCode(int userId, LocalDateTime createdAt) {
        long milliseconds = createdAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return String.format("DM$%d$%d", milliseconds, userId);
    }

    /**
     * Generate Sensor code: DM$<milliseconds>$<userId>$<codeSensor>
     * CodeSensor format: 3 digits (001-999)
     *
     * @param userId    User ID that sensor belongs to
     * @param createdAt Creation timestamp
     * @return Generated sensor code
     */
    public String generateSensorCode(int userId, LocalDateTime createdAt) {
        long milliseconds = createdAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        // Get current sensor count for this user to determine sequence number
        Integer sensorCount = sensorMapper.countByUserId(userId);
        int nextSequence = (sensorCount != null ? sensorCount : 0) + 1;

        // Format sequence as 3-digit code (001-999)
        String codeSensor = String.format("%03d", nextSequence);

        return String.format("DM$%d$%d$%s", milliseconds, userId, codeSensor);
    }

    /**
     * Generate Sensor History code: SSH$<milliseconds>$<sensorId>
     *
     * @param sensorId Sensor ID
     * @param recordAt Data recorded timestamp
     * @return Generated sensor history code
     */
    public String generateSensorHistoryCode(int sensorId, LocalDateTime recordAt) {
        long milliseconds = recordAt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return String.format("SSH$%d$%d", milliseconds, sensorId);
    }

    /**
     * Generate code using current timestamp
     *
     * @param prefix Code prefix (US, LP, DM, SSH)
     * @param id     Entity ID
     * @return Generated code with current timestamp
     */
    public String generateCodeWithCurrentTime(String prefix, int id) {
        long currentMillis = System.currentTimeMillis();
        return String.format("%s$%d$%d", prefix, currentMillis, id);
    }

    /**
     * Generate sensor code using current timestamp
     *
     * @param userId User ID
     * @return Generated sensor code with current timestamp
     */
    public String generateSensorCodeWithCurrentTime(int userId) {
        long currentMillis = System.currentTimeMillis();
        Integer sensorCount = sensorMapper.countByUserId(userId);
        int nextSequence = (sensorCount != null ? sensorCount : 0) + 1;

        // Format sequence as 3-digit code (001-999)
        String codeSensor = String.format("%03d", nextSequence);

        return String.format("DM$%d$%d$%s", currentMillis, userId, codeSensor);
    }

    /**
     * Generate code for User entity
     *
     * @param user User entity
     * @return Generated user code
     */
    public String generateCodeForUser(com.iot.iotland.user.entity.User user) {
        return generateUserCode(user.getUserId(), user.getCreatedAt());
    }

    /**
     * Generate code for LandPlot entity
     *
     * @param landPlot LandPlot entity
     * @return Generated landplot code
     */
    public String generateCodeForLandPlot(com.iot.iotland.landplot.entity.LandPlot landPlot) {
        return generateLandPlotCode(landPlot.getLandPlotId(), landPlot.getCreatedAt());
    }

    /**
     * Generate code for Domain entity
     *
     * @param domain Domain entity
     * @return Generated domain code
     */
    public String generateCodeForDomain(com.iot.iotland.domain.entity.Domain domain) {
        return generateDomainCode(domain.getUserId(), domain.getCreatedAt());
    }

    /**
     * Generate code for Sensor entity
     *
     * @param sensor Sensor entity
     * @return Generated sensor code
     */
    public String generateCodeForSensor(com.iot.iotland.sensor.entity.Sensor sensor) {
        return generateSensorCode(sensor.getUserId(), sensor.getCreatedAt());
    }

    /**
     * Generate code for SensorHistory entity
     *
     * @param sensorHistory SensorHistory entity
     * @return Generated sensor history code
     */
    public String generateCodeForSensorHistory(com.iot.iotland.sensor_history.entity.SensorHistory sensorHistory) {
        // Use recordAt timestamp for sensor history instead of createdAt
        LocalDateTime timestamp = sensorHistory.getRecordAt() != null ?
                sensorHistory.getRecordAt() : sensorHistory.getCreatedAt();
        return generateSensorHistoryCode(sensorHistory.getSensorId(), timestamp);
    }

    /**
     * Parse timestamp from generated code
     *
     * @param code Generated code
     * @return LocalDateTime of creation time
     */
    public LocalDateTime parseTimestampFromCode(String code) {
        try {
            // Extract milliseconds from code (format: PREFIX$MILLISECONDS$ID)
            String[] parts = code.split("\\$");
            if (parts.length < 2) {
                throw new IllegalArgumentException("Invalid code format");
            }

            long milliseconds = Long.parseLong(parts[1]);

            return LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(milliseconds),
                    ZoneId.systemDefault()
            );
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot parse timestamp from code: " + code, e);
        }
    }

    /**
     * Validate code format
     *
     * @param code           Code to validate
     * @param expectedPrefix Expected prefix (US, LP, DM, SSH)
     * @return true if valid format
     */
    public boolean isValidCodeFormat(String code, String expectedPrefix) {
        if (code == null || code.isEmpty()) {
            return false;
        }

        // Basic format validation: PREFIX$MILLISECONDS$ID
        String pattern = expectedPrefix + "\\$\\d+\\$\\d+";
        if (expectedPrefix.equals("DM") && code.split("\\$").length == 4) {
            // Special case for sensor code: DM$<timestamp>$<userId>$<codeSensor>
            pattern = "DM\\$\\d+\\$\\d+\\$\\d{3}";
        }

        return code.matches(pattern);
    }

    /**
     * Extract entity ID from code
     *
     * @param code Generated code
     * @return Entity ID (userId for Domain/Sensor, or specific entity ID for others)
     */
    public int extractEntityIdFromCode(String code) {
        try {
            String[] parts = code.split("\\$");
            if (parts.length < 3) {
                throw new IllegalArgumentException("Invalid code format");
            }

            // For sensor codes (4 parts: DM$timestamp$userId$codeSensor), return userId (third part)
            // For other codes (3 parts: PREFIX$timestamp$id), return the entity ID (third part)
            String idPart = parts[2];
            return Integer.parseInt(idPart);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot extract entity ID from code: " + code, e);
        }
    }

    /**
     * Generate batch codes for multiple entities
     *
     * @param entityType Type of entity (user, landplot, domain, sensor, sensorhistory)
     * @param count      Number of codes to generate
     * @param baseId     Base ID to start from
     * @return Array of generated codes
     */
    public String[] generateBatchCodes(String entityType, int count, int baseId) {
        String[] codes = new String[count];
        long currentMillis = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            int currentId = baseId + i;
            switch (entityType.toLowerCase()) {
                case "user":
                    codes[i] = String.format("US$%d$%d", currentMillis + i, currentId);
                    break;
                case "landplot":
                    codes[i] = String.format("LP$%d$%d", currentMillis + i, currentId);
                    break;
                case "domain":
                    codes[i] = String.format("DM$%d$%d", currentMillis + i, currentId);
                    break;
                case "sensor":
                    // Format sequence as 3-digit code (001-999)
                    String codeSensor = String.format("%03d", i + 1);
                    codes[i] = String.format("DM$%d$%d$%s", currentMillis + i, currentId, codeSensor);
                    break;
                case "sensorhistory":
                    codes[i] = String.format("SSH$%d$%d", currentMillis + i, currentId);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported entity type: " + entityType);
            }
        }

        return codes;
    }
}