package com.mastercard.mcs.securecardonfile_reference_app.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigControllerTest {

    private ConfigController configController;

    @BeforeEach
    void setUp() {
        configController = new ConfigController();

        // Set private fields using reflection
        ReflectionTestUtils.setField(configController, "srcClientId", "test-client-id");
        ReflectionTestUtils.setField(configController, "serviceId", "test-service-id");
        ReflectionTestUtils.setField(configController, "srcDpaId", "test-dpa-id");
        ReflectionTestUtils.setField(configController, "identityType", "test-identity-type");
        ReflectionTestUtils.setField(configController, "identityValue", "test-identity-value");
    }

    @Test
    @DisplayName("getConfigValues should return all injected values")
    void testGetConfigValues() {
        Map<String, String> result = configController.getConfigValues();

        assertEquals(5, result.size());
        assertEquals("test-client-id", result.get("srcClientId"));
        assertEquals("test-service-id", result.get("serviceId"));
        assertEquals("test-dpa-id", result.get("srcDpaId"));
        assertEquals("test-identity-type", result.get("identityType"));
        assertEquals("test-identity-value", result.get("identityValue"));
    }
}
