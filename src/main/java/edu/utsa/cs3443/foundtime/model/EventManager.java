package edu.utsa.cs3443.foundtime.model;

import javafx.scene.Node;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class EventManager {
    private ArrayList<Event> allEvents = new ArrayList<>();
    private String eventsFilePath;

    public EventManager() {
        loadEvents();
        eventsFilePath = "data/events.csv";
    }

    public void addEvent(Event event) throws IOException {
        User currentUser = User.getCurrentUser();
        if(currentUser == null){
            throw new IllegalStateException("User is not logged in");
        }
        event.setUserID(currentUser.getUserID());
        allEvents.add(event);
        saveAllEvents();
    }

    public void editEvent(Event oldEvent, Event newEvent) throws IOException {
        User currentUser = User.getCurrentUser();
        if(currentUser == null){
            throw new IllegalStateException("User is not logged in");
        }

        if(allEvents.contains(oldEvent) && oldEvent.getUserID() == currentUser.getUserID()){
            int index = allEvents.indexOf(oldEvent);
            allEvents.set(index, newEvent);
        }

        saveAllEvents();
    }

    public boolean removeEvent(Event event){
        User currentUser = User.getCurrentUser();
        if(allEvents.contains(event) && event.getUserID() == currentUser.getUserID()){
            allEvents.remove(event);
            saveAllEvents();
            return true;
        }
        saveAllEvents();
        return false;
    }

    public ArrayList<Event> getCurrentUserEvents(){
        User currentUser = User.getCurrentUser();
        ArrayList<Event> userEvents = new ArrayList<>();

        for(Event event : allEvents){
            if(event.getUserID() == currentUser.getUserID()){
                userEvents.add(event);
            }
        }

        return userEvents;
    }


    public ArrayList<Event> getEventsByDate(LocalDate date){
        User currentUser = User.getCurrentUser();
        ArrayList<Event> list = new ArrayList<>();
        for(Event event : allEvents){
               if(!date.isBefore(event.getStartDate()) && !date.isAfter(event.getEndDate()) && event.getUserID()==currentUser.getUserID()){
                    list.add(event);
               }
        }

        return list;
    }

    //TODO: Implement and print a formated event.
    public void displayEvent(){
        System.out.println("PLACEHOLDER: just print all the events in the csv to test");
        for(Event event : allEvents){
            System.out.println(event.toString());
        }
    }

    public String displayEventDetails(Event e){
        return String.format("_________________\n" +
                        "Event Details\n" +
                        "____________________\n\n" +
                        "Date: %s - %s\n"+
                        "Time: %s - %s\n"+
                        "Location: %s\n" +
                        "Type: %s\n" +
                        "Description: %s\n" +
                        "_____________________\n",
                e.getStartDate(), e.getEndDate(), e.getStartTime(), e.getEndTime(), e.getLocation(), e.getType(), e.getDescription());
    }

    public String getColor(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("event must not be null");
        }

        String type = event.getType();
        if (type == null) {
            return "#D3C4F3";
        }

        return switch (type.trim().toLowerCase(Locale.ROOT)) {
            case "event" -> "#A7C7E7";
            case "task" -> "#B7D7A8";
            default -> "#D3C4F3";
        };
    }

    //TODO: This is gonna save to the events file??
    public void saveAllEvents(){
        try{
            FileWriter fileWriter = new FileWriter(eventsFilePath);
            fileWriter.write("userID,Name,Description,Date Start,Date End,Time Start,Time end,Location,Type\n");
            for (Event event : allEvents){
                fileWriter.write(convertEventToLine(event) + "\n");
            }
            fileWriter.close();
        }
        catch (IOException e){
            System.err.println("Details: " + e.getMessage());
        }
    }

    private String convertEventToLine(Event event) {
        //userID,Name,Description,Date Start,Date End,Time Start,Time end,Location,Type
        DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("M/d/yyyy");
        DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

        String startDateText = (event.getStartDate() != null) ? event.getStartDate().format(DATE_FORMATTER) : "";
        String endDateText = (event.getEndDate() != null) ? event.getEndDate().format(DATE_FORMATTER) : "";
        String startTimeText = (event.getStartTime() != null) ? event.getStartTime().format(TIME_FORMATTER) : "LocalTime.MIN";
        String endTimeText   = (event.getEndTime() != null)   ? event.getEndTime().format(TIME_FORMATTER)   : "LocalTime.MAX";

        return event.getUserID() + "," + event.getName() + "," + event.getDescription() + "," + startDateText + "," + endDateText
                + "," + startTimeText + "," + endTimeText + "," + event.getLocation() + "," + event.getType();
    }

    //TODO: Reads and grabs the users events from the events file
    public void loadEvents(){
        String filePath = "data/events.csv";

        try {
            //userID,Name,Description,Date Start,Date End,Time Start,Time end,Location,Type
            File file = new File(filePath);
            Scanner scanner = new Scanner(file);

            scanner.nextLine(); //Throws out the first row
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("M/d/yyyy");
                DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

                int userId = Integer.parseInt(data[0]);
                String eventName = data[1].trim();
                String eventDescription = data[2].trim();
                LocalDate startDate = LocalDate.parse(data[3].trim(), DATE_FORMATTER);
                LocalDate endDate = LocalDate.parse(data[4].trim(), DATE_FORMATTER);

                String rawStartTime = data[5].trim();
                String rawEndTime   = data[6].trim();
                LocalTime startTime = rawStartTime.equals("LocalTime.MIN") ? LocalTime.MIN : LocalTime.parse(rawStartTime, TIME_FORMATTER);
                LocalTime endTime   = rawEndTime.equals("LocalTime.MAX")   ? LocalTime.MAX : LocalTime.parse(rawEndTime, TIME_FORMATTER);

                String eventLocation = data[7].trim();
                String eventLabel = data[8].trim();

                allEvents.add(new Event(userId, eventName, eventDescription, startDate, endDate, startTime, endTime, eventLocation, eventLabel));
            }

            scanner.close();
        } catch (IOException e) {
            System.err.println("Details: " + e.getMessage());
        }

        //Should call the lineToEvent method
    }

    @Override
    public String toString(){
        return "PLACEHOLDER";
    }
}
