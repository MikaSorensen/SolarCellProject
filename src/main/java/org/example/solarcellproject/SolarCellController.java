package org.example.solarcellproject;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import jdk.vm.ci.meta.Local;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class SolarCellController {

    @FXML
    public BarChart<String, Number> solarGraph;

    /**
     *
     *
     * This Method was made using **COMMENT-FIRST-CODING**.
     * @param solarData
     * @param SID
     * @param startDate
     * @param endDate
     * @param showHourly
     */
    public void makeBarChart(ArrayList<SolarData> solarData, int SID, LocalDateTime startDate, LocalDateTime endDate, boolean showHourly) {

        // Make ArrayList for holding relevant data
        ArrayList<SolarData> solarDataForSIDandDate = new ArrayList<>();

        // for SolarData in the Param solarData
        for (SolarData data : solarData) {
            // if SID for data = Param SID
            if (data.getSID() == SID) {
                // if date for data isn't before Param startDate and isn't after Param endDate
                if (!data.getSolarDate().isBefore(startDate) && data.getSolarDate().isBefore(endDate)){
                    // add data to AL
                    solarDataForSIDandDate.add(data);
                }
            }
        }

        // clear data
        solarGraph.getData().clear();
        // set title of barChart to "Solar Cell Data"
        solarGraph.setTitle("Solar Cell Data");
        // set label for x-axis to "Date or DateTime" using if statement
        if (showHourly) {
            solarGraph.getXAxis().setLabel("DateTime");
        } else {
            solarGraph.getXAxis().setLabel("Date");
        }
        // set y-axis label to "kwh"
        solarGraph.getYAxis().setLabel("kWh");
        // 'set animated' for barChart to false to avoid bugs
        solarGraph.setAnimated(false);

        // make the xychart series, it should have string for the dates and number for the values
        XYChart.Series<String, Number> solarDataSeries  = new XYChart.Series<>();
        // set name of string to the Param SID
        solarDataSeries .setName(String.valueOf(SID));
        // if else for showHourly
        if (showHourly) {
            for (SolarData data : solarDataForSIDandDate) {
                String dateTimeHourly = data.getSolarDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
                int totalPowerToAdd = data.getSolarOfflinePower() + data.getSolarPower();
                solarDataSeries.getData().add(new XYChart.Data<>(dateTimeHourly, totalPowerToAdd));
            }
        } else {
            String currentDate = null;
            int totalPowerToAdd = 0;

            for (SolarData data : solarDataForSIDandDate) {
                String dateOnly = data.getSolarDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                int power = data.getSolarOfflinePower() + data.getSolarPower();
                if (currentDate == null) {
                    currentDate = dateOnly;
                }
                if (dateOnly.equals(currentDate)) {
                    totalPowerToAdd += power;
                } else {
                    solarDataSeries.getData().add(new XYChart.Data<>(currentDate, totalPowerToAdd));
                    currentDate = dateOnly;
                    totalPowerToAdd = power;
                }
            }
            if (currentDate != null) {
                solarDataSeries.getData().add(new XYChart.Data<>(currentDate, totalPowerToAdd));
            }
        }
        solarGraph.getData().setAll(solarDataSeries );
    }

}