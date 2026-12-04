package org.example.solarcellproject;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDate;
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

    @FXML
    public void initialize() {
        startDatePicker.setDisable(true);
        endDatePicker.setDisable(true);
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
