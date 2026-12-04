package org.example.solarcellproject;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import javafx.event.ActionEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;


public class SolarCellController {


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

//udfører handlingen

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
}