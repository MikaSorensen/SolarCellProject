package org.example.solarcellproject;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the SolarData model class.
 */
class SolarDataTest {

    @Test
    void testSolarDataFields() {
        // Arrange
        LocalDateTime localDateTime = LocalDateTime.now();
        int sid = 12345;
        // Fill in the constructor with the sid to test. The rest of the values are not relevant
        SolarData solarData = new SolarData(localDateTime, sid, 55, 5, 0);

        // Act


        // Assert

    }
}