import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import jdk.vm.ci.meta.Local;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class SolarCellController {

    @FXML
    private Button fileChooserButton;

    private File selectedFile;

    private ArrayList<SolarData> solarData = new ArrayList<>();

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private ChoiceBox<Integer> sitePicker;
  
  
  // Merge variable start
  
      @FXML
    private DatePicker DateStart;

    @FXML
    private DatePicker DateEnd;
    @FXML
    private Button submitButton;
    @FXML
    ArrayList<SolarData> solarDataList;
    @FXML
    private ChoiceBox <Integer>sitePicker;
    @FXML
    private TextField solarDataTextField;
    @FXML
    private CheckBox showHourly;

    private File selectedFile;

    FileChooser fileChooser1 = new FileChooser();


    Button button1 = new Button("Submit");
  
  // Merge variable end

    @FXML
    public void initialize() {
        startDatePicker.setDisable(true);
        endDatePicker.setDisable(true);
    }

    public void onSubmitButtonClick(ActionEvent event) {

        Integer SID= sitePicker.getValue();
        LocalDate startDate=DateStart.getValue();
        LocalDate endDate =DateEnd.getValue();
        boolean showHour=showHourly.isSelected();
        File file=selectedFile;

        System.out.println(sitePicker.getValue());
        System.out.println(showHourly.isSelected());
        System.out.println(DateStart.getValue());
        System.out.println(DateEnd.getValue());
        System.out.println(file);



        System.out.println("onSubmitButtonClick");


        //metoder kaldes - sende værdier til solarData

    }
  
      // Method for validating the user inputs a date in the correct format- implementer checks - onMouseClick
    public void checkSolarCellInputs() {


        if (sitePicker.getValue() != null && DateStart.getValue() != null && DateEnd.getValue() != null &&  selectedFile!=null) {//hvis dato eller site picker valgt
            submitButton.setDisable(false);

        } else {
            submitButton.setDisable(true);
        }
    }
//enable /disable buttion
    public void updateSubmitButton() {
        checkSolarCellInputs();


    }
  
    @FXML
    private void onFileChooserButtonClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select a file");

        selectedFile = fileChooser.showOpenDialog(fileChooserButton.getScene().getWindow());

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

    private void configureDatePickers() {

        LocalDate minDate = solarData.get(0).getSolarDate().toLocalDate();
        LocalDate maxDate = solarData.get(solarData.size() - 1).getSolarDate().toLocalDate();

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

    private void configureChoiceBox() {

        ArrayList<Integer> SIDs = createSiDArrayList();

        sitePicker.getItems().clear();
        sitePicker.getItems().addAll(SIDs);
    }

    private ArrayList<Integer> createSiDArrayList() {
        ArrayList<Integer> SIDs = new ArrayList<>();

        for (SolarData data : solarData) {
            if (!SIDs.contains(data.getSID())) {
                SIDs.add(data.getSID());
            }
        }
        return SIDs;
    }

}
    public BarChart<String, Number> solarGraph;

    /**
     *
     * @param solarData
     * @param SID
     * @param startDate
     * @param endDate
     * @return
     */
    public ArrayList<SolarData> populateFilteredALWithSolarData(ArrayList<SolarData> solarData, int SID, LocalDateTime startDate, LocalDateTime endDate) {
        ArrayList<SolarData> solarDataForSIDAndDate = new ArrayList<>();

        for (SolarData data : solarData) {
            if (data.getSID() == SID) {
                if (!data.getSolarDate().isBefore(startDate) && !data.getSolarDate().isAfter(endDate)){
                    solarDataForSIDAndDate.add(data);
                }
            }
        }
        return solarDataForSIDAndDate;
    }

    /**
     *
     *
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
            for (SolarData data : solarDataForSIDAndDate) {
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
