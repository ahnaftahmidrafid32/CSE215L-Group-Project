package kaku.mayerdua.models;

import kaku.mayerdua.enums.EventCategory;

/** Represents a wedding celebration event. */
public class WeddingEvent extends Event {

    // The constructor receives the common event information and sends it to Event.
    public WeddingEvent(String id, String title, String date, String time,
                         String location, int guestCount, double budget,
                         String status, String ownerId) {
        super(id, title, date, time, location, guestCount, budget, status, ownerId);
    }

    // This method tells the program which type of event this object represents.
    @Override
    public EventCategory getCategory() {
        return EventCategory.WEDDING;
    }

    // A short description that can be shown in the application.
    @Override
    public String categorySummary() {
        return "Wedding celebration";
    }
}
