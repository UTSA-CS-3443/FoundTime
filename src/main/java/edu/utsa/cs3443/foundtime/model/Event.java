package edu.utsa.cs3443.foundtime.model;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Manages the Event functionality for the FoundTime calendar application.
 */
public class Event {
    private int userID;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location;
    private String type;

    /**
     * Performs the Event operation.
     * @param userID the userID value
     * @param name the name value
     * @param description the description value
     * @param startDate the startDate value
     * @param endDate the endDate value
     * @param startTime the startTime value
     * @param endTime the endTime value
     * @param location the location value
     * @param type the type value
     */
    public Event(int userID, String name, String description, LocalDate startDate, LocalDate endDate, LocalTime startTime, LocalTime endTime, String location, String type) {
        this.userID = userID;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.type = type;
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
    public void setUserID(int userID) {
        this.userID = userID;
    }

    /**
     * Returns the event name.
     * @return the resulting text
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the event name.
     * @param name the name value
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the event description.
     * @return the resulting text
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the event description.
     * @param description the description value
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the event's start date.
     * @return the selected date
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Updates the event's start date.
     * @param startDate the startDate value
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    /**
     * Returns the event's end date.
     * @return the selected date
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Updates the event's end date.
     * @param endDate the endDate value
     */
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    /**
     * Returns the event's start time.
     * @return the selected time
     */
    public LocalTime getStartTime() {
        return startTime;
    }

    /**
     * Updates the event's start time.
     * @param startTime the startTime value
     */
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Returns the event's end time.
     * @return the selected time
     */
    public LocalTime getEndTime() {
        return endTime;
    }

    /**
     * Updates the event's end time.
     * @param endTime the endTime value
     */
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Returns the event location.
     * @return the resulting text
     */
    public String getLocation() {
        return location;
    }

    /**
     * Updates the event location.
     * @param location the location value
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the event type.
     * @return the resulting text
     */
    public String getType() {
        return type;
    }

    /**
     * Updates the event type.
     * @param type the type value
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Determines whether this event should be treated as an all-day event.
     * @return whether the operation succeeded
     */
    public boolean isAllDayEvent(){
        if (startDate == null || endDate == null || startTime == null || endTime == null) {
            return false;
        }
        if(startDate.isEqual(LocalDate.MIN) && endDate.isEqual(LocalDate.MAX)){
            return true;
        }
        if(startTime.equals(LocalTime.MIDNIGHT) && endTime.equals(LocalTime.of(23, 59))){
            return true;
        }

        LocalDateTime start = startDate.atTime(startTime);
        LocalDateTime end = endDate.atTime(endTime);
        return !end.isBefore(start) && Duration.between(start, end).compareTo(Duration.ofHours(24)) >= 0;
    }


    @Override
    public String toString() {
        return "Event{" +
                "userID=" + userID +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", location='" + location + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
