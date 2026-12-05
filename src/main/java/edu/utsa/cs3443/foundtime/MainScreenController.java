package edu.utsa.cs3443.foundtime;

import edu.utsa.cs3443.foundtime.model.Event;
import edu.utsa.cs3443.foundtime.model.EventManager;
import edu.utsa.cs3443.foundtime.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.Animation;


import java.net.URL;
import java.util.*;
import java.time.*;

import javafx.event.ActionEvent;
import javafx.stage.Window;

import java.io.IOException;

/**
 * Manages the MainScreenController functionality for the FoundTime calendar application.
 */
public class MainScreenController {
    private EventManager eventManager;
    //private GridPane calendarGrid;
    @FXML
    private GridPane calendarPane;

    @FXML
    private Button weekButton;
    @FXML
    private Button addEventButton;
    @FXML
    private Button logOutButton;


    @FXML
    private Label showUsername;

    @FXML
    private Button forwardMonthButton;

    @FXML
    private Button backMonthButton;

    @FXML
    private Label monthLabel;
    @FXML
    private Label yearLabel;
    ZonedDateTime dateTime;
    ZonedDateTime today;
    private Map<LocalDate, ArrayList<Event>> events;
    private User currentUser;

    @FXML
    private Label nextEventLabel;
    private Timeline eventTimer;

    //TODO
    /**
     * Initializes the JavaFX screen after its FXML elements have been loaded.
     */
    public void initialize(){
        currentUser = User.getCurrentUser();
        eventManager = new EventManager();
        eventTimer = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(1), event -> updateEventTimer())
        );
        eventTimer.setCycleCount(Animation.INDEFINITE);
        eventTimer.play();
        updateEventTimer();
        events = new HashMap<>();
        dateTime = ZonedDateTime.now();
        today = ZonedDateTime.now();
        drawCalendar();
    }

    /**
     * Advances the month calendar by one month.
     * @param event the event value
     */
    public void clickForwardMonthButton(ActionEvent event){
        dateTime = dateTime.plusMonths(1);
        drawCalendar();
    }

    /**
     * Moves the month calendar back by one month.
     * @param event the event value
     */
    public void clickBackMonthButton(ActionEvent event){
        dateTime = dateTime.minusMonths(1);
        drawCalendar();
    }

    //TODO
    /**
     * Sets the event manager used by this screen.
     * @param eventManager the eventManager value
     */
    public void setEventManager(EventManager eventManager){
        this.eventManager = eventManager;
    }

    //*TODO*
    /**
     * Switches to the week calendar view.
     * @param event the event value
     */
    public void handleWeekButton(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/week-screen.fxml"));

            Parent newRoot = fxmlLoader.load();

            // Get the WeekScreenController
            WeekScreenController controller = fxmlLoader.getController();

            // Pass the existing EventManager
            controller.setEventManager(this.eventManager);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime: Week View");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //*TODO*
    /**
     * Switches to the day calendar view.
     * @param event the event value
     */
    public void handleDayButton(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/day-screen.fxml"));

            Parent newRoot = fxmlLoader.load();

            // Get the WeekScreenController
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
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/login-screen.fxml"));
            Parent newRoot = fxmlLoader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime: Log In");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Builds the month calendar and displays the events for each date.
     */
    public void drawCalendar(){
        showUsername.setText(currentUser.getUsername());
        monthLabel.setText(String.valueOf(dateTime.getMonth()));
        yearLabel.setText(String.valueOf(dateTime.getYear()));

        calendarPane.getChildren().clear();
        calendarPane.setStyle("-fx-background-color: #FFF8EF; -fx-padding: 1;");
        calendarPane.setHgap(2);
        calendarPane.setVgap(2);


        int endOfMonth = dateTime.getMonth().maxLength();
        int offset = ZonedDateTime.of(dateTime.getYear(), dateTime.getMonthValue(),
                1,0,0,0,0,dateTime.getZone()).getDayOfWeek().getValue() % 7;


        for (int i = 0; i < 6; i++){
            for (int j = 0; j < 7; j++){
                StackPane pane = new StackPane();
                pane.setMinHeight(0);
                pane.setStyle("-fx-background-color: #EEE0E1");

                Rectangle clip = new Rectangle();
                clip.widthProperty().bind(pane.widthProperty());
                clip.heightProperty().bind(pane.widthProperty());
                pane.setClip(clip);

                //adds date text for each box
                int calcDate = (j+1)+(7*i);
                int currDate = calcDate - offset;

                if(dateTime.getYear() % 4 != 0 && endOfMonth == 29){
                    endOfMonth = 28;
                }

                if (currDate >= 1 && currDate <= endOfMonth){
                    LocalDate date = LocalDate.of(dateTime.getYear(),dateTime.getMonthValue(),currDate);

                    BorderPane event = new BorderPane();
                    event.setMinSize(0,0);

                    Text day = new Text(String.valueOf(currDate));
                    day.setFont(Font.font(10));
                    BorderPane.setMargin(day, new Insets(4,4,4,6));
                    event.setTop(day);

                    VBox list = new VBox(2);
                    list.setPadding(new Insets(0,4,4,6));
                    list.setFillWidth(true);

                    List<Event> userEvents = eventManager.getEventsByDate(date);

                    for (Event e : userEvents){
                                Label eventLabel = new Label(e.getName());
                                eventLabel.setMaxWidth(Double.MAX_VALUE);
                                eventLabel.setPadding(new Insets(1, 3, 1, 3));
                                eventLabel.setStyle("-fx-background-color: " + eventManager.getColor(e) + ";" + "-fx-background-radius: 3;");
                                eventLabel.setOnMouseClicked(mouseEvent -> showEvent(e));
                                list.getChildren().add(eventLabel);
                    }

                    ScrollPane scroll = new ScrollPane(list);
                    scroll.setFitToWidth(true);
                    scroll.setPadding(Insets.EMPTY);
                    scroll.setMinHeight(0);
                    scroll.setPrefHeight(0);
                    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                    scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

                    scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

                    event.setCenter(scroll);
                    pane.getChildren().add(event);
                }
                    calendarPane.add(pane,j,i);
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
        if (header != null) {header.setStyle("-fx-background-color: " + eventManager.getColor(e) + ";" + "-fx-text-alignment: center;");}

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
    private void openEventScreen(Event selectedEvent){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/event-screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            EventScreenController controller = fxmlLoader.getController();
            if (selectedEvent != null){
                controller.setEventToEdit(selectedEvent);
                controller.editLabel.setText("Edit Event");
            }
            else{
                controller.editLabel.setText("Add Event");
            }

            controller.setEventManager(this.eventManager);

            Stage stage = new Stage();
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(calendarPane.getScene().getWindow());

            stage.setTitle("FoundTime: Event Editor");
            stage.setScene(scene);
            stage.showAndWait();

            drawCalendar();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateEventTimer(){
        LocalDateTime now = LocalDateTime.now();

        Event nextEvent = eventManager.getCurrentUserEvents().stream()
                .filter(e -> e.getStartDate() != null && e.getStartTime() != null)
                .filter(e -> e.getStartDate().atTime(e.getStartTime()).isAfter(now))
                .min(Comparator.comparing(e -> e.getStartDate().atTime(e.getStartTime())))
                .orElse(null);

        if(nextEvent == null){
            nextEventLabel.setText("--:--:--");
            return;
        }

        LocalDateTime start = nextEvent.getStartDate().atTime(nextEvent.getStartTime());
        long seconds = Duration.between(now, start).getSeconds();
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        nextEventLabel.setText(String.format("%02d:%02d:%02d", hours, minutes, remainingSeconds));
    }

    @FXML
    public void handleTodayButton(ActionEvent actionEvent) {
        today = ZonedDateTime.now();
        dateTime = today;
        drawCalendar();
    }
}