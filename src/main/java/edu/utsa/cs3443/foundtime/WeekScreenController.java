package edu.utsa.cs3443.foundtime;

import edu.utsa.cs3443.foundtime.model.EventManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import edu.utsa.cs3443.foundtime.model.Event;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import java.io.IOException;
import java.util.Optional;

/**
 * Manages the WeekScreenController functionality for the FoundTime calendar application.
 */
public class WeekScreenController {
    private EventManager eventManager;
    @FXML private GridPane weekGrid;
    private ArrayList<Label> displayedEventLabels = new ArrayList<>();
    @FXML private Button monthButton;
    @FXML private Button dayButton;
    @FXML private Button addEventButton;
    @FXML private Button logOutButton;
    private LocalDate currentWeekStart = LocalDate.now()
            .with(java.time.temporal.TemporalAdjusters.previousOrSame(
                    java.time.DayOfWeek.SUNDAY));

    @FXML private Label dateRangeLabel;
    @FXML private Label sunday;
    @FXML private Label monday;
    @FXML private Label tuesday;
    @FXML private Label wednesday;
    @FXML private Label thursday;
    @FXML private Label friday;
    @FXML private Label saturday;

    @FXML private VBox sunAllDay, monAllDay, tueAllDay, wedAllDay, thuAllDay, friAllDay, satAllDay;

    //TODO
    /**
     * Initializes the JavaFX screen after its FXML elements have been loaded.
     */
    public void initialize(){
        updateWeekHeader();
    }

    //TODO
    /**
     * Sets the event manager used by this screen.
     * @param eventManager the eventManager value
     */
    public void setEventManager(EventManager eventManager){
        this.eventManager = eventManager;
        displayWeekEvents();
    }

    //TODO
    /**
     * Switches to the month calendar view.
     * @param event the event value
     */
    public void handleMonthButton(ActionEvent event){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/main-screen.fxml"));
            Parent newRoot = fxmlLoader.load();

            MainScreenController controller = fxmlLoader.getController();

            // Pass the existing EventManager
            controller.setEventManager(this.eventManager);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime: Month View");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //TODO
    /**
     * Switches to the day calendar view.
     * @param event the event value
     */
    public void handleDayButton(ActionEvent event){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/day-screen.fxml"));
            Parent newRoot = fxmlLoader.load();

            DayScreenController controller = fxmlLoader.getController();

            // Pass the existing EventManager
            controller.setEventManager(this.eventManager);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime: Day View");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns to the month calendar screen.
     * @param actionEvent the actionEvent value
     */
    public void onBackButtonClick(ActionEvent actionEvent){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/main-screen.fxml"));
            Parent newRoot = fxmlLoader.load();
            Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //TODO
    /**
     * Opens the event editor to create a new event.
     * @param event the event value
     */
    public void handleAddEventButton(ActionEvent event){
        openEventScreen(null);
    }

    //TODO
    /**
     * Returns to the login screen.
     * @param event the event value
     */
    public void handleLogOutButton(ActionEvent event){

    }

    /**
     * Moves the displayed date or week backward.
     * @param actionEvent the actionEvent value
     */
    public void handleBackButton(ActionEvent actionEvent) {
        currentWeekStart = currentWeekStart.minusWeeks(1);
        updateWeekHeader();
    }

    /**
     * Moves the displayed date or week forward.
     * @param actionEvent the actionEvent value
     */
    public void handleForwardButton(ActionEvent actionEvent) {
        currentWeekStart = currentWeekStart.plusWeeks(1);
        updateWeekHeader();
    }

    /**
     * Refreshes the week date range and individual day labels.
     */
    private void updateWeekHeader() {
        LocalDate sundayDate = currentWeekStart;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM d");

        dateRangeLabel.setText(
                sundayDate.format(formatter) + " - "
                        + sundayDate.plusDays(6).format(
                        DateTimeFormatter.ofPattern("MMMM d, yyyy"))
        );

        sunday.setText(sundayDate.format(
                DateTimeFormatter.ofPattern("d")));

        monday.setText(sundayDate.plusDays(1).format(
                DateTimeFormatter.ofPattern("d")));

        tuesday.setText(sundayDate.plusDays(2).format(
                DateTimeFormatter.ofPattern("d")));

        wednesday.setText(sundayDate.plusDays(3).format(
                DateTimeFormatter.ofPattern("d")));

        thursday.setText(sundayDate.plusDays(4).format(
                DateTimeFormatter.ofPattern("d")));

        friday.setText(sundayDate.plusDays(5).format(
                DateTimeFormatter.ofPattern("d")));

        saturday.setText(sundayDate.plusDays(6).format(
                DateTimeFormatter.ofPattern("d")));

        if (eventManager != null){
            displayWeekEvents();
        }
    }

    /**
     * Displays all-day and timed events in the currently selected week.
     */
    private void displayWeekEvents() {

        // Remove previously displayed event labels
        weekGrid.getChildren().removeAll(displayedEventLabels);
        displayedEventLabels.clear();

        // Clear previous all-day events
        VBox[] allDayBoxes = {sunAllDay, monAllDay, tueAllDay, wedAllDay, thuAllDay, friAllDay, satAllDay};
        for (VBox box : allDayBoxes) {
            box.getChildren().clear();
        }
        //TODO: IF the event starts in day 1 and crosses over to day 2, it should go in the top alongside all day events.

        // Go through each day of the week
        for (int day = 0; day < 7; day++) {

            LocalDate date = currentWeekStart.plusDays(day);

            // Get events for this date
            ArrayList<Event> events = eventManager.getEventsByDate(date);

            for (Event event : events) {

                Label eventLabel = new Label(event.getName());

                eventLabel.setWrapText(true);
                eventLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                eventLabel.setMinHeight(0);

                eventLabel.setStyle("-fx-background-color: " + eventManager.getColor(event) + ";" + "-fx-background-radius: 3;");

                eventLabel.setOnMouseClicked(e -> showEvent(event));

                if (event.isAllDayEvent()) {
                    allDayBoxes[day].getChildren().add(eventLabel);
                } else {
                    eventLabel.setMaxHeight(Double.MAX_VALUE);
                    eventLabel.setMinHeight(0);
                    GridPane.setFillWidth(eventLabel, true);
                    GridPane.setFillHeight(eventLabel, true);
                    GridPane.setValignment(eventLabel, javafx.geometry.VPos.TOP);

                    int column = day + 1;
                    int row = event.getStartTime().getHour();
                    int endRow = event.getEndTime().getHour();
                    int rowSpan = Math.max(1, endRow - row + (event.getEndTime().getMinute() > 0 ? 1 : 0));

                    weekGrid.add(eventLabel, column, row, 1, rowSpan);
                    displayedEventLabels.add(eventLabel);
                }
            }
        }
    }

    /**
     * Displays the selected event's details and provides an option to edit it.
     * @param e the e value
     */
    private void showEvent(Event e){
        Alert event = new Alert(Alert.AlertType.INFORMATION);
        DialogPane pane = event.getDialogPane();
        pane.setStyle("-fx-background-color: #FFF8EF");
        event.setGraphic(null);

        Node header = pane.lookup(".header-panel");
        if (header != null) {header.setStyle("-fx-background-color: " + eventManager.getColor(e) + ";" + "-fx-background-radius: 3;");}

        ButtonType editButton = new ButtonType("Edit", ButtonBar.ButtonData.OTHER);

        event.setTitle("Event Details");
        event.setHeaderText(e.getName());
        event.setContentText(eventManager.displayEventDetails(e));

        ButtonType editEvent = new ButtonType("Edit Event", ButtonBar.ButtonData.OTHER);
        event.getButtonTypes().setAll(editEvent, ButtonType.CLOSE);

        Optional<ButtonType> result = event.showAndWait();

        if (result.isPresent() && result.get() == editEvent){
            openEventScreen(e);
        }
    }

    /**
     * Opens the event editor for creating or editing an event.
     * @param selectedEvent the selectedEvent value
     */
    private void openEventScreen(Event selectedEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(
                    CalendarApplication.class.getResource("layouts/event-screen.fxml"));

            Scene scene = new Scene(fxmlLoader.load());

            EventScreenController controller = fxmlLoader.getController();

            if (selectedEvent != null) {
                controller.setEventToEdit(selectedEvent);
                controller.editLabel.setText("Edit Event");
            } else {
                controller.editLabel.setText("Add Event");
            }

            controller.setEventManager(this.eventManager);

            Stage stage = new Stage();
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(weekGrid.getScene().getWindow());

            stage.setTitle("FoundTime: Event Editor");
            stage.setScene(scene);
            stage.showAndWait();

            displayWeekEvents();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns the displayed calendar to the current date or week.
     * @param actionEvent the actionEvent value
     */
    @FXML
    public void handleTodayButton(ActionEvent actionEvent) {
        currentWeekStart = LocalDate.now().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.SUNDAY));
        updateWeekHeader();
    }

}
