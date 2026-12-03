package edu.utsa.cs3443.foundtime;

import edu.utsa.cs3443.foundtime.model.User;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;


/**
 * Manages the LoginController functionality for the FoundTime calendar application.
 */
public class LoginController {
    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private Hyperlink signUpLink;
    @FXML private Label errorLabel;
    private final String usersFilePath = "data/users.csv";
    public static User currentUser;

    //Do we need this?
    public void initialize(){

    }

    //TODO: Implement this
    /**
     * Attempts to sign in and opens the main calendar screen when authentication succeeds.
     * @param event the event value
     */
    public void handleLoginButton(ActionEvent event){
        if(login(username.getText(), password.getText())){
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/main-screen.fxml"));
                Parent newRoot = fxmlLoader.load();
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                Scene scene = stage.getScene();
                scene.setRoot(newRoot);
                stage.setTitle("FoundTime");

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else{
            errorLabel.setText("Incorrect username or password.");
        }
    }

    //TODO: Implement this
    /**
     * Opens the sign-up screen.
     * @param event the event value
     */
    public void handleSignUp(ActionEvent event){
        //Just changes the screen, doesn't need any other authentication
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(CalendarApplication.class.getResource("layouts/signup-screen.fxml"));
            Parent newRoot = fxmlLoader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();
            scene.setRoot(newRoot);
            stage.setTitle("FoundTime: Login");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //TODO: This authenticates the users
    /**
     * Authenticates the supplied credentials and updates the current user.
     * @param username the username value
     * @param password the password value
     * @return whether the operation succeeded
     */
    private boolean login(String username, String password){
        currentUser = User.authenticate(username, password);
        User.setCurrentUser(currentUser);
        return currentUser != null;
    }


}
