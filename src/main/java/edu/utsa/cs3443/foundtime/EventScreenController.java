package edu.utsa.cs3443.foundtime;

import edu.utsa.cs3443.foundtime.model.Event;
import edu.utsa.cs3443.foundtime.model.EventManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;

/**
 * Manages the EventScreenController functionality for the FoundTime calendar application.
 */
public class EventScreenController {
    public CheckBox allDayCheckBox;
    public Label editLabel;
    public ComboBox<String> typeComboBox;
    private EventManager eventManager;
    private Event selectedEvent;

    @FXML private TextField titleLabel;
    @FXML private DatePicker startDateIn;
    @FXML private DatePicker endDateIn;
    @FXML private TextField startTimeIn;
    @FXML private TextField endTimeIn;
    @FXML private TextField Location;
    @FXML private TextArea descriptionArea;
    @FXML private ChoiceBox<String> typeIn;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    private Event eventToEdit;

    @FXML private ComboBox<LocalTime> timeComboBoxTime;
    @FXML private ComboBox<LocalTime> timeComboBox2;

    /**
     * Initializes the JavaFX screen after its FXML elements have been loaded.
     */
    @FXML
    public void initialize() {
        // Populate 30-minute intervals across the day
        LocalTime time = LocalTime.MIDNIGHT;
        do {
            timeComboBoxTime.getItems().add(time);
            timeComboBox2.getItems().add(time);
            time = time.plusMinutes(15);
        } while (!time.equals(LocalTime.MIDNIGHT));

        // Format display as "9:30 AM" while keeping LocalTime objects underneath
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
        timeComboBoxTime.setConverter(new StringConverter<LocalTime>() {
            /**
             * Converts the time value into display text.
             * @param t the t value
             * @return the resulting text
             */
            @Override
            public String toString(LocalTime t) {
                return (t == null) ? "" : t.format(formatter);
            }

            /**
             * Converts text into the corresponding time value.
             * @param s the s value
             * @return the selected time
             */
            @Override
            public LocalTime fromString(String s) {
                return (s == null || s.isEmpty()) ? null : LocalTime.parse(s, formatter);
            }
        });

        timeComboBox2.setConverter(new StringConverter<LocalTime>() {
            /**
             * Converts the time value into display text.
             * @param t the t value
             * @return the resulting text
             */
            @Override
            public String toString(LocalTime t) {
                return (t == null) ? "" : t.format(formatter);
            }

            /**
             * Converts text into the corresponding time value.
             * @param s the s value
             * @return the selected time
             */
            @Override
            public LocalTime fromString(String s) {
                return (s == null || s.isEmpty()) ? null : LocalTime.parse(s, formatter);
            }
        });

        timeComboBoxTime.setValue(LocalTime.of(9, 0)); // Default to 9:00 AM
        timeComboBox2.setValue(LocalTime.of(9, 30)); // Default to 9:30 AM

        timeComboBoxTime.visibleProperty().bind(allDayCheckBox.selectedProperty().not());
        timeComboBoxTime.managedProperty().bind(allDayCheckBox.selectedProperty().not());

        timeComboBox2.visibleProperty().bind(allDayCheckBox.selectedProperty().not());
        timeComboBox2.managedProperty().bind(allDayCheckBox.selectedProperty().not());


        allDayCheckBox.selectedProperty().addListener((observable, wasSelected, isNowSelected) -> {
            timeComboBoxTime.setDisable(isNowSelected);
            timeComboBox2.setDisable(isNowSelected);
        });

        typeComboBox.getItems().addAll("Event", "Task", "School", "Personal", "Meeting", "Other", "Work");
        typeComboBox.setValue("Event");
    }

    //TODO
    /**
     * Sets the event manager used by this screen.
     * @param eventManager the eventManager value
     */
    public void setEventManager(EventManager eventManager){
        this.eventManager = eventManager;
    }

    //TODO
    /**
     * Loads an existing event's information into the event editor.
     * @param selectedEvent the selectedEvent value
     */
    public void setEventToEdit(Event selectedEvent){
        this.selectedEvent = selectedEvent;
        titleLabel.setText(selectedEvent.getName());
        startDateIn.setValue(selectedEvent.getStartDate());
        endDateIn.setValue(selectedEvent.getEndDate());
        timeComboBoxTime.setValue(selectedEvent.getStartTime());
        timeComboBox2.setValue(selectedEvent.getEndTime());
        Location.setText(selectedEvent.getLocation());
        descriptionArea.setText(selectedEvent.getDescription());

        boolean isAllDay = selectedEvent.isAllDayEvent();
        allDayCheckBox.setSelected(isAllDay);
        timeComboBoxTime.setDisable(isAllDay);
        timeComboBox2.setDisable(isAllDay);

        typeComboBox.setValue(selectedEvent.getType());


    }

    //TODO
    /**
     * Validates and saves the event, then closes the editor.
     * @param event the event value
     * @throws IOException if the operation cannot be completed
     */
    public void handleSaveButton(ActionEvent event) throws IOException {
        String title = titleLabel.getText();
        String location = (Location.getText().isEmpty()) ? "N/A" : Location.getText();
        String description = (descriptionArea.getText().isEmpty()) ? "N/A" : descriptionArea.getText();

        LocalDate startDate = startDateIn.getValue();
        LocalDate endDate = (endDateIn.getValue() != null) ? endDateIn.getValue() : startDate;
        boolean isAllDay = allDayCheckBox.isSelected();

        LocalTime startTime = isAllDay ? LocalTime.MIDNIGHT : timeComboBoxTime.getValue();
        LocalTime endTime = isAllDay ? LocalTime.of(23, 59) : timeComboBox2.getValue();

        String type = typeComboBox.getValue();

        if (selectedEvent != null) {
            eventManager.editEvent(selectedEvent, new Event(LoginController.currentUser.getUserID(), title, description, startDate, endDate, startTime, endTime, location, type));
        } else {
            eventManager.addEvent(new Event(LoginController.currentUser.getUserID(), title, description, startDate, endDate, startTime, endTime, location, type));
        }

        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }

    //TODO
    /**
     * Closes the event editor without saving changes.
     * @param event the event value
     */
    public void handleCancelButton(ActionEvent event){
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    //TODO
    /**
     * Deletes the selected event and closes the editor.
     * @param event the event value
     */
    public void handleDeleteButton(ActionEvent event){
        eventManager.removeEvent(selectedEvent);

        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }
}
