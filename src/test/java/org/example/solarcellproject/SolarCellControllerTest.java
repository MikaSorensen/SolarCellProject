package org.example.solarcellproject;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SolarCellControllerTest {

    SolarCellController controller = new SolarCellController();

    @Test
    void calculateTotalDifferenceInPowerTest() {

        LocalDateTime dateOne = LocalDateTime.of(2026, 10,20,15,40,50);
        LocalDateTime dateTwo = LocalDateTime.of(2026, 10,21,15,40,50);

        ArrayList<SolarData> solarDataFiltered = new ArrayList<>(Arrays.asList(
                new SolarData(dateOne, 20, 300000, 40, 50), // instance is with watts not kilowatts
                new SolarData(dateTwo, 20, 390000, 40, 50)
        ));

        BigInteger exp = BigInteger.valueOf(90); // kwh

        assertEquals(exp, controller.calculateTotalDifferenceInPower(solarDataFiltered));

    }


    @Test
    void populateFilteredALWithSolarDataTest() {

        LocalDateTime dateOne = LocalDateTime.of(2026, 10,20,15,40,50);
        LocalDateTime dateTwo = LocalDateTime.of(2026, 10,21,15,40,50);
        LocalDateTime dateThree = LocalDateTime.of(2026, 10,23,15,40,50);

        ArrayList<SolarData> solarData = new ArrayList<>(Arrays.asList(
                new SolarData(dateOne, 20, 300000, 40, 50), // instance is with watts not kilowatts
                new SolarData(dateTwo, 25, 332534, 450, 50),
                new SolarData(dateTwo, 25, 332534, 450, 50),
                new SolarData(dateTwo, 25, 332534, 450, 50),
                new SolarData(dateThree, 20, 300000, 40, 50)
        ));

        LocalDate dateOneAsDate = dateOne.toLocalDate();
        LocalDate dateThreeAsDate = dateThree.toLocalDate();

        ArrayList<SolarData> dataFiltered = controller.populateFilteredALWithSolarData(solarData, 20,dateOneAsDate,dateThreeAsDate);

        int expSize = 2;

        assertEquals(expSize, dataFiltered.size());
    }
}