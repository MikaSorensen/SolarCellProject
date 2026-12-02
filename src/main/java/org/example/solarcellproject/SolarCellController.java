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
                if (!data.getSolarDate().isBefore(startDate) && !data.getSolarDate().isAfter(endDate)){
                    // add data to AL
                    solarDataForSIDandDate.add(data);
                }
            }
        }

        // clear data
        solarGraph.getData().clear();
        // set title of barChart to "Solar Cell Data"
        solarGraph.setTitle("Solar Cell Data");
        // set label for x-axis to "Date or DateTime" using if statement based on showHourly boolean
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
            // we run thru all the data in the arraylist using a for loop
            for (SolarData data : solarDataForSIDandDate) {
                // format the datetime to only include the year month day and hour
                String dateTimeHourly = data.getSolarDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH"));
                // get the totalpower to add, i.e. the offline solar power + the solar power since both can be above 0 at the same time.
                int totalPowerToAdd = data.getSolarOfflinePower() + data.getSolarPower();
                // add to data point to series
                solarDataSeries.getData().add(new XYChart.Data<>(dateTimeHourly, totalPowerToAdd));
            }
        } else {
            // init current date to be null
            String currentDate = null;
            // init total power to be zero
            int totalPowerToAdd = 0;

            // for loop running thru all data in the AL
            for (SolarData data : solarDataForSIDandDate) {
                // we format the date to only include year month and day.
                String dateOnly = data.getSolarDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                // power calculation, same as before, we plus offline and online power.
                int power = data.getSolarOfflinePower() + data.getSolarPower();
                // if the current date is null then we set it to the date we formatted earlier
                if (currentDate == null) {
                    currentDate = dateOnly;
                }
                // if the date formatted earlier equals current date then we add the power to the total
                if (dateOnly.equals(currentDate)) {
                    totalPowerToAdd += power;
                }
                // else (i.e. if the date is not null or the same as before)
                else {
                    // we add the current date and the total power we calculated to the series
                    solarDataSeries.getData().add(new XYChart.Data<>(currentDate, totalPowerToAdd));
                    // set current date to the new date
                    currentDate = dateOnly;
                    // add power to total
                    totalPowerToAdd = power;
                }
            }
            /*
             collecting the last days in the arraylist,
             it only adds to series if there is a date change,
             so for the last date we need to add it to the series as well,
             this can be checked if the date is not null.
            */
            if (currentDate != null) {
                solarDataSeries.getData().add(new XYChart.Data<>(currentDate, totalPowerToAdd));
            }
        }
        // set the charts data to the series
        solarGraph.getData().setAll(solarDataSeries );
    }

}