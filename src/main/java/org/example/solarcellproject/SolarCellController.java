package org.example.solarcellproject;

import com.sun.javafx.binding.StringFormatter;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.math.BigInteger;
import java.time.LocalDate;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class SolarCellController {

    @FXML
    private Button fileChooser;

    private File selectedFile;

    private ArrayList<SolarData> solarData = new ArrayList<>();

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ChoiceBox<Integer> sitePicker;

    @FXML
    private Button submitButton;

    @FXML
    private CheckBox showHourly;

    @FXML
    private Label allTogether;

    @FXML
    public BarChart<String, Number> solarGraph;

    private int addOneDayToEndDate = 1;

    /**
     * init for program, sets the date pickers to false as to not being able to choose a date before a file is chosen
     */
    @FXML
    public void initialize() {
        startDatePicker.setDisable(true);
        endDatePicker.setDisable(true);
    }

    /**
     * handles the submit button clicks, gets the values from the various fx elements
     * checks if the file exists
     * filters the solardata arraylist
     * constructs the barchart and set it to the screen
     * and calculates the totalpowerdifference and sets the label to it
     * @param event
     */
    public void onSubmitButtonClick(ActionEvent event) {

        Integer SID= sitePicker.getValue();
        LocalDate startDate=startDatePicker.getValue();
        LocalDate endDate=endDatePicker.getValue();
        boolean showHourlyBoolean=showHourly.isSelected();
        File file=selectedFile;

        if(file == null || !file.exists() || SID == null) {
            return;
        }

        ArrayList<SolarData> solarDataFiltered = populateFilteredALWithSolarData(solarData, SID, startDate, endDate);

        makeBarChart(solarDataFiltered, showHourlyBoolean, SID);

        BigInteger totalPowerDifference = calculateTotalDifferenceInPower(solarDataFiltered);

        allTogether.setText(String.format("The total difference between the start date and end date is %d kWh", totalPowerDifference));
    }

    /**
     * this method handles the click on the file chooser button, thereby opening the dialog window, saving the filepath, performing validating checks
     * and creating a SolarDataReader instance that reads the data and sets it into the solarData arraylist, after this it configures the datepickers and choicebox with the valid dates and site ids
     * also sets the start date picker to not be disabled
     * @param event
     */
    @FXML
    private void onFileChooserButtonClick(ActionEvent event) {
        FileChooser fileChooserWindow = new FileChooser();

        fileChooserWindow.setTitle("Select a file");
        fileChooserWindow.getExtensionFilters().setAll(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));

        selectedFile = fileChooserWindow.showOpenDialog(fileChooser.getScene().getWindow());

        if (selectedFile == null) {
            return;
        }

        SolarDataReader dataReader = new SolarDataReader();
        solarData = dataReader.readFileAndGetData(selectedFile);

        if (solarData.isEmpty()) {
            return;
        }

        configureDatePickers();
        configureChoiceBox();

        startDatePicker.setDisable(false);
    }

    /**
     * we need to configure the date pickers in order to only be able to choose valid dates for the site.
     * this checks the min and max date in the solarData arraylist and then sets disabled to true/false
     */
    private void configureDatePickers() {

        LocalDate minDate = solarData.getFirst().getSolarDate().toLocalDate();
        LocalDate maxDate = solarData.getLast().getSolarDate().toLocalDate();

        startDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(minDate) || date.isAfter(maxDate));
            }
        });

        endDatePicker.setDisable(true);
        endDatePicker.setValue(null);
        startDatePicker.setValue(null);

        startDatePicker.setOnAction(event -> {

            LocalDate startDate = startDatePicker.getValue();

            endDatePicker.setDisable(startDate == null);
            endDatePicker.setValue(null);

            endDatePicker.setDayCellFactory(picker -> new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    setDisable(empty || startDate == null || !date.isAfter(startDate) || date.isAfter(maxDate));
                }
            });
        });
    }

    /**
     * method that adds the site ids to the choice box
     */
    private void configureChoiceBox() {

        ArrayList<Integer> SIDs = createSiDArrayList();

        sitePicker.getItems().clear();
        sitePicker.getItems().addAll(SIDs);
    }

    /**
     * we need to create a list of the site ids, in order to populate the choice box with them
     * this method checks if the list contains the current sid and if not then adds it.
     * @return
     */
    private ArrayList<Integer> createSiDArrayList() {
        ArrayList<Integer> SIDs = new ArrayList<>();

        for (SolarData data : solarData) {
            if (!SIDs.contains(data.getSID())) {
                SIDs.add(data.getSID());
            }
        }
        return SIDs;
    }

    /**
     * This method filters the data to only include data on the relevant days and for the specific site id
     * @param solarData
     * @param SID
     * @param startDate
     * @param endDate
     * @return
     */
    public ArrayList<SolarData> populateFilteredALWithSolarData(ArrayList<SolarData> solarData, int SID, LocalDate startDate, LocalDate endDate) {
        ArrayList<SolarData> solarDataForSIDAndDate = new ArrayList<>();

        for (SolarData data : solarData) {
            if (data.getSID() == SID) {
                if (!data.getSolarDate().isBefore(startDate.atStartOfDay()) && data.getSolarDate().isBefore(endDate.plusDays(addOneDayToEndDate).atStartOfDay())){
                    solarDataForSIDAndDate.add(data);
                }
            }
        }
        return solarDataForSIDAndDate;
    }

    /**
     * construct the barchart based on the filtered data.
     * This Method was made using **COMMENT-FIRST-CODING**.
     * @param solarDataForSIDAndDate
     * @param showHourly
     * @param SID
     */
    public void makeBarChart(ArrayList<SolarData> solarDataForSIDAndDate, boolean showHourly, int SID) {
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
        solarDataSeries.setName(String.valueOf(SID));
        // if else for showHourly
        if (showHourly) {
            // we run thru all the data in the arraylist using a for loop
            for (SolarData data : solarDataForSIDAndDate) {
                // format the datetime to only include the year month day and hour
                String dateTimeHourly = data.getSolarDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH"));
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
            for (SolarData data : solarDataForSIDAndDate) {
                // we format the date to only include year month and day.
                String dateOnly = data.getSolarDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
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

    /**
     * This method is for calculating the difference in totalpower i.e. total power ever produced. for the given solarsite and dates.
     * @param solarDataFiltered
     * @return
     */
    public BigInteger calculateTotalDifferenceInPower(ArrayList<SolarData> solarDataFiltered) {

        int startPower = solarDataFiltered.getFirst().getTotalPower();
        int endPower = solarDataFiltered.getLast().getTotalPower();

        return BigInteger.valueOf(endPower - startPower);
    }

}
