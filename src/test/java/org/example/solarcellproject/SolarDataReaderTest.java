package org.example.solarcellproject;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SolarDataReaderTest {
    @Test
    void testFileIsAccessedAndRead() {
        // Arrange
        SolarDataReader solarDataReader = new SolarDataReader();
        ArrayList<SolarData> solarDataList;
        File filePath = new File("C:\\Users\\benno\\Desktop\\Assignments\\solar data.csv");
        // Act
        solarDataList = solarDataReader.readFileAndGetData(filePath);
        // Assert
        assertTrue(solarDataList.get(1).getSolarDate().toString().equals("2016-08-15T11:00"));
        assertTrue(solarDataList.get(10).getPower() == 3000);
    }
}