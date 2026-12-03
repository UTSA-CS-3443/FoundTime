package edu.utsa.cs3443.foundtime.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Manages the User functionality for the FoundTime calendar application.
 */
public class User {
    private String username;
    private String password;
    private int userID;
    private static User currentUser;

    /**
     * Performs the User operation.
     * @param username the username value
     * @param password the password value
     * @param userID the userID value
     */
    public User(String username, String password, int userID) {
        this.username = username;
        this.password = password;
        this.userID = userID;
    }

    /**
     * Returns the username.
     * @return the resulting text
     */
    public String getUsername() {
        return username;
    }

    /**
     * Updates the username.
     * @param username the username value
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the password.
     * @return the resulting text
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the password.
     * @param password the password value
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the user ID associated with this event or account.
     * @return the resulting integer value
     */
    public int getUserID() {
        return userID;
    }

    /**
     * Updates the user ID.
     * @param userID the userID value
     */
    private void setUserID(int userID) {
        this.userID = userID;
    }


    //Finds the user in the users.csv file.
    /**
     * Checks the user data file for matching login credentials.
     * @param username the username value
     * @param password the password value
     * @return the matching user, or {@code null} if no match exists
     */
    public static User authenticate(String username, String password){
        String filePath = "data/users.csv";

        try {
            //username, password, userid
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            scanner.nextLine(); //Throws out the first row
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                String fileUsername = data[0].trim();
                String filePassword = data[1].trim();
                int fileUserID = Integer.parseInt(data[2].trim());

                if (fileUsername.equals(username) && filePassword.equals(password)) {
                    return new User(
                            fileUsername,
                            filePassword,
                            fileUserID
                    );
                }
            }

            scanner.close();
        } catch (IOException e) {
            System.err.println("Details: " + e.getMessage());
        }

        return null;
    }

    /**
     * Checks whether a username already exists in the user data file.
     * @param username the username value
     * @return whether the operation succeeded
     */
    public static boolean findUsername(String username){
        String filePath = "data/users.csv";

        try {
            //username, password, userid
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            scanner.nextLine(); //Throws out the first row
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                String fileUsername = data[0].trim();

                if (fileUsername.equals(username)) {
                    return true; //if it was true then we found the user in the users.csv
                }
            }

            scanner.close();
        } catch (IOException e) {
            System.err.println("Details: " + e.getMessage());
        }

        return false;
    }

    /**
     * Adds a user to the user data file.
     * @param currUser the currUser value
     */
    public static void addUser(User currUser){
        String filePath = "data/users.csv";

        ArrayList<User> users = new ArrayList<>();
        try {
            //username, password, userid
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            scanner.nextLine(); //Throws out the first row
            //Grabs all current users in the file.
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                users.add(lineToUser(line));
            }
            users.add(currUser);
            scanner.close();
        } catch (IOException e) {
            System.err.println("Details: " + e.getMessage());
        }

        try{
            FileWriter fileWriter = new FileWriter(filePath);
            fileWriter.write("username,password,userID\n");
            for (User user : users){
                fileWriter.write(userToLine(user));
            }
            fileWriter.close();
        }
        catch (IOException e){
            System.err.println("Details: " + e.getMessage());
        }

    }

    /**
     * Converts a user object into a CSV row.
     * @param user the user value
     * @return the resulting text
     */
    private static String userToLine(User user){
        if(user == null){
            return null;
        }

        return (user.getUsername() + "," + user.getPassword() + "," + user.getUserID() + "\n");
    }

    /**
     * Creates a user object from a CSV row.
     * @param line the line value
     * @return the matching user, or {@code null} if no match exists
     */
    private static User lineToUser(String line){
        if(line.trim().isEmpty()){
            return null;
        }

        String [] data = line.split(",");

        return new User(data[0].trim(), data[1].trim(), Integer.parseInt(data[2].trim()));
    }

    /**
     * Sets the current user when a non-null user is supplied.
     * @param user the user value
     */
    public static void setCurrentUser(User user){
        if (user != null){
            currentUser = user;
        }
    }
    public static User getCurrentUser() {return currentUser; }


    /**
     * Converts the time value into display text.
     * @return the resulting text
     */
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", userID=" + userID +
                '}';
    }
}
