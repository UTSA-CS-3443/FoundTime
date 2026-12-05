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
    @FXML private Button deleteButton;
    private Event eventToEdit;

    @FXML private ComboBox<LocalTime> timeComboBoxTime;
    @FXML private ComboBox<LocalTime> timeComboBox2;

    /**
     * Initializes the JavaFX screen after its FXML elements have been loaded.
     */
    @FXML
    public void initialize() {
        deleteButton.setVisible(false);
        deleteButton.setManaged(false);
        typeIn.getItems().setAll("Event", "Task", "School", "Personal", "Meeting", "Other", "Work");
        typeIn.setValue("Event");
        startDateIn.setValue(LocalDate.now());
        endDateIn.setValue(LocalDate.now());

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
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
        titleLabel.setText(selectedEvent.getName());
        startDateIn.setValue(selectedEvent.getStartDate());
        endDateIn.setValue(selectedEvent.getEndDate());
        timeComboBoxTime.setValue(selectedEvent.getStartTime());
        timeComboBox2.setValue(selectedEvent.getEndTime());
        Location.setText(selectedEvent.getLocation());
        descriptionArea.setText(selectedEvent.getDescription());
        typeIn.setValue(selectedEvent.getType());
        editLabel.setText("Edit Event");

        boolean isAllDay = selectedEvent.isAllDayEvent();
        allDayCheckBox.setSelected(isAllDay);
        timeComboBoxTime.setDisable(isAllDay);
        timeComboBox2.setDisable(isAllDay);

    }

    //TODO
    /**
     * Validates and saves the event, then closes the editor.
     * @param event the event value
     * @throws IOException if the operation cannot be completed
     */
    public void handleSaveButton(ActionEvent event) throws IOException {
        String title = titleLabel.getText().trim();
        String location = (Location.getText().isEmpty()) ? "N/A" : Location.getText();
        String description = (descriptionArea.getText().isEmpty()) ? "N/A" : descriptionArea.getText();

        LocalDate startDate = startDateIn.getValue();
        LocalDate endDate = endDateIn.getValue();
        boolean isAllDay = allDayCheckBox.isSelected();
        String type = typeIn.getValue();

        if (title.isEmpty()) {
            showValidationError("Enter an event name.");
            return;
        }
        if (startDate == null || endDate == null) {
            showValidationError("Choose a start and end date.");
            return;
        }
        if (endDate.isBefore(startDate)) {
            showValidationError("The end date must not be before the start date.");
            return;
        }

        LocalTime startTime = isAllDay ? LocalTime.MIDNIGHT : timeComboBoxTime.getValue();
        LocalTime endTime = isAllDay ? LocalTime.of(23, 59) : timeComboBox2.getValue();
        if (startTime == null || endTime == null) {
            showValidationError("Choose a start and end time.");
            return;
        }
        if (startDate.equals(endDate) && endTime.isBefore(startTime)) {
            showValidationError("The end time must not be before the start time.");
            return;
        }

        if (selectedEvent != null) {
            eventManager.editEvent(selectedEvent, new Event(LoginController.currentUser.getUserID(), title, description, startDate, endDate, startTime, endTime, location, type));
        } else {
            eventManager.addEvent(new Event(LoginController.currentUser.getUserID(), title, description, startDate, endDate, startTime, endTime, location, type));
        }

        Stage stage = (Stage) titleLabel.getScene().getWindow();
        stage.close();
    }

    private void showValidationError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.setTitle("Invalid Event");
        alert.showAndWait();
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


    //Ignore this stuff, I was playing around with javaFX features. specifically stack panes
//    // Matches fx:id="optionsBtn" in FXML (only needed if opening on left-click)
//    @FXML
//    private Button optionsBtn;
//
//    // Matches fx:id="myContextMenu" in FXML (only needed if opening on left-click)
//    @FXML
//    private ContextMenu myContextMenu;
//
//    // Matches onAction="#handleEdit" on the first MenuItem
//    @FXML
//    private void handleEdit(ActionEvent event) {
//        System.out.println("Edit option clicked!");
//    }
//
//    // Matches onAction="#handleDelete" on the second MenuItem
//    @FXML
//    private void handleDelete(ActionEvent event) {
//        System.out.println("Delete option clicked!");
//    }
//
//    // Optional: Add onAction="#showMenu" to the <Button> in FXML to open on left-click
//    @FXML
//    private void showMenu(ActionEvent event) {
//        // Toggle behavior: close if already open, otherwise show below the button
//        if (myContextMenu.isShowing()) {
//            myContextMenu.hide();
//        } else {
//            myContextMenu.show(optionsBtn, Side.BOTTOM, 0, 0);
//        }
//    }
//
//    @FXML
//    private VBox popupMenu;
//
//    // Stores the mouse offset during a drag
//    private double dragOffsetX;
//    private double dragOffsetY;
//
//    @FXML
//    private void openPopup() {
//        // Optional: Reset position to center each time it opens
//        popupMenu.setTranslateX(0);
//        popupMenu.setTranslateY(0);
//
//        popupMenu.setVisible(true);
//        popupMenu.setManaged(true);
//    }
//
//    @FXML
//    private void closePopup() {
//        popupMenu.setVisible(false);
//        popupMenu.setManaged(false);
//    }
//
//    @FXML
//    private void handleMousePressed(MouseEvent event) {
//        dragOffsetX = event.getSceneX() - popupMenu.getTranslateX();
//        dragOffsetY = event.getSceneY() - popupMenu.getTranslateY();
//    }
//
//    @FXML private StackPane rootPane;
//
//    @FXML
//    private void handleMouseDragged(MouseEvent event) {
//        double targetX = event.getSceneX() - dragOffsetX;
//        double targetY = event.getSceneY() - dragOffsetY;
//
//        // Calculate maximum distance from center before hitting an edge
//        double maxX = Math.max(0, (rootPane.getWidth() - popupMenu.getWidth()) / 2.0);
//        double maxY = Math.max(0, (rootPane.getHeight() - popupMenu.getHeight()) / 2.0);
//
//        // Clamp values between -max and +max
//        double clampedX = Math.max(-maxX, Math.min(maxX, targetX));
//        double clampedY = Math.max(-maxY, Math.min(maxY, targetY));
//
//        popupMenu.setTranslateX(clampedX);
//        popupMenu.setTranslateY(clampedY);
//    }
}
