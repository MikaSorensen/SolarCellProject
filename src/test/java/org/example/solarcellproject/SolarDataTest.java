package org.example.solarcellproject;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the SolarData model class.
 */
class SolarDataTest {

    @Test
    void TestSolarData() {
    LocalDateTime dateTime = LocalDateTime.now();
    SolarData solarData = new SolarData(dateTime, 1, 2000, 3000, 4000);

    int expSID=1;
    int expTotalPower=2;
    int expPower=3;
    int expOfflinePower =4;

    int SID = solarData.getSID();
    int TotalPower = solarData.getTotalPower();
    int power = solarData.getSolarPower();
    int OfflinePower = solarData.getSolarOfflinePower();

    assertEquals(expSID, SID);
    assertEquals(expTotalPower, TotalPower);
    assertEquals(expPower, power);
    assertEquals(expOfflinePower, OfflinePower);

    }

}