package edu.utsa.cs3443.foundtime;

import edu.utsa.cs3443.foundtime.model.Event;
import edu.utsa.cs3443.foundtime.model.EventManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Optional;


public class DayScreenController {

    private EventManager eventManager;
    private ArrayList<Label> displayedEventLabels = new ArrayList<>();
    private LocalDate currentDate = LocalDate.now();
    @FXML private GridPane dayGrid;
    @FXML private Button monthButton;
    @FXML private Button weekButton;
    @FXML private Button addEventButton;
    @FXML private Button logOutButton;

    @FXML private Label dateLabel;
    @FXML private Label dayOfWeekLabel;
    @FXML private Label dayNumberLabel;

    //TODO
    public void initialize(){
        updateDayHeader();
    }

    //TODO
    public void setEventManager(EventManager eventManager){
        this.eventManager = eventManager;
        displayDayEvents();
    }

    //TODO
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
    public void handleWeekButton(ActionEvent event){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/week-screen.fxml"));
            Parent newRoot = fxmlLoader.load();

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

    //TODO
    public void handleAddEventButton(ActionEvent event){
        openEventScreen(null);
    }

    @FXML
    public void handleTodayButton(ActionEvent actionEvent) {
        currentDate = LocalDate.now();
        updateDayHeader();
    }

    //TODO
    public void handleLogOutButton(ActionEvent event){
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/login-screen.fxml"));
            Parent newRoot = fxmlLoader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(newRoot);
            stage.setTitle("FoundTime: Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleForwardButton(ActionEvent actionEvent) {
        currentDate = currentDate.plusDays(1);
        updateDayHeader();
    }

    public void handleBackButton(ActionEvent actionEvent) {
        currentDate = currentDate.minusDays(1);
        updateDayHeader();
    }

    private void updateDayHeader() {
        dateLabel.setText(currentDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));

        if (dayOfWeekLabel != null) {
            dayOfWeekLabel.setText(currentDate.format(DateTimeFormatter.ofPattern("EEEE")).toUpperCase());
        }

        if (dayNumberLabel != null) {
            dayNumberLabel.setText(currentDate.format(DateTimeFormatter.ofPattern("d")));
        }

        if (eventManager != null) {
            displayDayEvents();
        }
    }

    private void displayDayEvents() {
        dayGrid.getChildren().removeAll(displayedEventLabels);
        displayedEventLabels.clear();

        ArrayList<Event> events = eventManager.getEventsByDate(currentDate);

        for (Event event : events) {
            Label eventLabel = new Label(event.getName());

            eventLabel.setWrapText(true);
            eventLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            eventLabel.setMinHeight(0);

            eventLabel.setStyle(
                    "-fx-background-color: #FFB3D4;" +
                            "-fx-background-radius: 5;" +
                            "-fx-padding: 5;" +
                            "-fx-text-fill: #66334A;"
            );

            GridPane.setFillWidth(eventLabel, true);
            GridPane.setFillHeight(eventLabel, true);
            GridPane.setValignment(eventLabel, VPos.TOP);

            int column = 1; // Column 0 is time labels, Column 1 is the day's events
            int row = event.getStartTime().getHour();

            int endRow = event.getEndTime().getHour();
            int rowSpan = endRow - row;

            if (event.getEndTime().getMinute() > 0) {
                rowSpan++;
            }

            rowSpan = Math.max(1, rowSpan);

            dayGrid.add(eventLabel, column, row, 1, rowSpan);

            eventLabel.setOnMouseClicked(e -> showEvent(event));

            displayedEventLabels.add(eventLabel);
        }
    }

    private void showEvent(Event e){
        Alert event = new Alert(Alert.AlertType.INFORMATION);
        DialogPane pane = event.getDialogPane();
        pane.setStyle("-fx-background-color: #FFF8EF");
        event.setGraphic(null);

        Node header = pane.lookup(".header-panel");
        if (header != null) {
            header.setStyle("-fx-background-color: #FFB3D4");
        }

        event.setTitle("Event Details");
        event.setHeaderText(e.getName());
        event.setContentText(eventManager.displayEventDetails(e));

        ButtonType editEvent = new ButtonType("Edit Event", ButtonBar.ButtonData.OTHER);
        event.getButtonTypes().setAll(editEvent, ButtonType.CLOSE);

        Optional<ButtonType> result = event.showAndWait();

        if (result.isPresent() && result.get() == editEvent) {
            openEventScreen(e);
        }
    }

    private void openEventScreen(Event selectedEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/event-screen.fxml"));

            Scene scene = new Scene(fxmlLoader.load());

            EventScreenController controller = fxmlLoader.getController();
            controller.setEventManager(eventManager);
            if (selectedEvent != null) {
                controller.setEventToEdit(selectedEvent);
            }

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(selectedEvent == null ? "Add Event" : "Edit Event");
            stage.setScene(scene);
            stage.showAndWait();

            displayDayEvents();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    //Ignore this stuff, I was playing around with javaFX features. specifically stack panes

    // Matches fx:id="optionsBtn" in FXML (only needed if opening on left-click)
    @FXML
    private Button optionsBtn;

    // Matches fx:id="myContextMenu" in FXML (only needed if opening on left-click)
    @FXML
    private ContextMenu myContextMenu;

    // Matches onAction="#handleEdit" on the first MenuItem
    @FXML
    public void handleEdit(ActionEvent event) {
        System.out.println("Edit option clicked!");
    }

    @FXML
    public void handleDelete(ActionEvent event) {
        System.out.println("Delete option clicked!");
    }

    // Optional: Add onAction="#showMenu" to the <Button> in FXML to open on left-click
    @FXML
    public void showMenu(ActionEvent event) {
        // Toggle behavior: close if already open, otherwise show below the button
        if (myContextMenu.isShowing()) {
            myContextMenu.hide();
        } else {
            myContextMenu.show(optionsBtn, Side.BOTTOM, 0, 0);
        }
    }

    @FXML
    private VBox popupMenu;

    // Stores the mouse offset during a drag
    private double dragOffsetX;
    private double dragOffsetY;

    @FXML
    private void openPopup() {
        // Optional: Reset position to center each time it opens
        popupMenu.setTranslateX(0);
        popupMenu.setTranslateY(0);

        popupMenu.setVisible(true);
        popupMenu.setManaged(true);
    }

    @FXML
    private void closePopup() {
        popupMenu.setVisible(false);
        popupMenu.setManaged(false);
    }

    @FXML
    private void handleMousePressed(MouseEvent event) {
        dragOffsetX = event.getSceneX() - popupMenu.getTranslateX();
        dragOffsetY = event.getSceneY() - popupMenu.getTranslateY();
    }

    @FXML private StackPane rootPane;

    @FXML
    private void handleMouseDragged(MouseEvent event) {
        double targetX = event.getSceneX() - dragOffsetX;
        double targetY = event.getSceneY() - dragOffsetY;

        // Calculate maximum distance from center before hitting an edge
        double maxX = Math.max(0, (rootPane.getWidth() - popupMenu.getWidth()) / 2.0);
        double maxY = Math.max(0, (rootPane.getHeight() - popupMenu.getHeight()) / 2.0);

        // Clamp values between -max and +max
        double clampedX = Math.max(-maxX, Math.min(maxX, targetX));
        double clampedY = Math.max(-maxY, Math.min(maxY, targetY));

        popupMenu.setTranslateX(clampedX);
        popupMenu.setTranslateY(clampedY);
    }
}
