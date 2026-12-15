package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public class BirthdayEvent extends Event {

    private String celebrantName;
    private int celebrantAge;
    private String theme;

    public BirthdayEvent(String id, String title, String date,
                         String time, String location, String status,
                         String orgid, int guestCount, double budget,
                         String celebrantName, int celebrantAge, String theme) {

        super(id, title, date, time, location, status,
                orgid, guestCount, budget);

        this.celebrantName = celebrantName;
        this.celebrantAge = celebrantAge;
        this.theme = theme;
    }

    public String getCelebrantName() {
        return celebrantName;
    }

    public int getCelebrantAge() {
        return celebrantAge;
    }

    public String getTheme() {
        return theme;
    }

    public void setCelebrantName(String celebrantName) {
        this.celebrantName = celebrantName;
    }

    public void setCelebrantAge(int celebrantAge) {
        this.celebrantAge = celebrantAge;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public boolean isCancelled() {
        return getStatus().equalsIgnoreCase("CANCELLED");
    }

    public boolean isLargeParty() {
        return getGuestCount() > 100;
    }

    @Override
    public EventCategory getCategory() {
        return EventCategory.BIRTHDAY;
    }

    @Override
    public String categorySummary() {
        return "Birthday Event: " + celebrantName +
                " turning " + celebrantAge +
                " | Theme: " + theme;
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println(categorySummary());
    }

    @Override
    public String toRecord() {
        return super.toRecord() + "|" +
                celebrantName + "|" +
                celebrantAge + "|" +
                theme;
    }

    @Override
    public String toString() {
        return "Birthday: " + celebrantName + " on " + getDate() +
                " at " + getLocation() +
                " (" + getGuestCount() + " guests, " + getStatus() + ")";
    }
}