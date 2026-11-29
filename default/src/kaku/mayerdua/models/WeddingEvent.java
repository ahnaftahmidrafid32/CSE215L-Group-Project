package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public class WeddingEvent extends Event {

    private String brideName;
    private String groomName;
    private String weddingTheme;
    private String weddingStyle;
    private String packageName;

    // Constructor 1: Basic constructor
    public WeddingEvent(String id, String title, String date,
                        String time, String location, String status,
                        String ownerid, int guestCount, double budget) {

        super(id, title, date, time, location, status,
              ownerid, guestCount, budget);

        this.brideName = "Not specified";
        this.groomName = "Not specified";
        this.weddingTheme = "Not specified";
        this.weddingStyle = "Not specified";
        this.packageName = "Standard";
    }

    // Constructor 2: Full constructor (overloading)
    public WeddingEvent(String id, String title, String date,
                        String time, String location, String status,
                        String ownerid, int guestCount, double budget,
                        String brideName, String groomName,
                        String weddingTheme, String weddingStyle,
                        String packageName) {

        super(id, title, date, time, location, status,
              ownerid, guestCount, budget);

        this.brideName = brideName;
        this.groomName = groomName;
        this.weddingTheme = weddingTheme;
        this.weddingStyle = weddingStyle;
        this.packageName = packageName;
    }

    // Getters
    public String getBrideName() {
        return brideName;
    }

    public String getGroomName() {
        return groomName;
    }

    public String getWeddingTheme() {
        return weddingTheme;
    }

    public String getWeddingStyle() {
        return weddingStyle;
    }

    public String getPackageName() {
        return packageName;
    }

    // Setters
    public void setBrideName(String brideName) {
        this.brideName = brideName;
    }

    public void setGroomName(String groomName) {
        this.groomName = groomName;
    }

    public void setWeddingTheme(String weddingTheme) {
        this.weddingTheme = weddingTheme;
    }

    public void setWeddingStyle(String weddingStyle) {
        this.weddingStyle = weddingStyle;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    // Method overloading 1: Update wedding details
    public void updateWeddingDetails(String brideName,
                                    String groomName) {
        this.brideName = brideName;
        this.groomName = groomName;
    }

    // Method overloading 2: Update wedding details with theme
    public void updateWeddingDetails(String brideName,
                                    String groomName,
                                    String weddingTheme) {
        this.brideName = brideName;
        this.groomName = groomName;
        this.weddingTheme = weddingTheme;
    }

    // Method overloading 3: Update all wedding details
    public void updateWeddingDetails(String brideName,
                                    String groomName,
                                    String weddingTheme,
                                    String weddingStyle,
                                    String packageName) {
        this.brideName = brideName;
        this.groomName = groomName;
        this.weddingTheme = weddingTheme;
        this.weddingStyle = weddingStyle;
        this.packageName = packageName;
    }

    // Implement abstract method from Event
    @Override
    public EventCategory getCategory() {
        return EventCategory.WEDDING;
    }

    // Implement abstract method from Event
    @Override
    public String categorySummary() {
        return "Wedding Event: " + brideName + " and " +
               groomName + " | Theme: " + weddingTheme +
               " | Style: " + weddingStyle +
               " | Package: " + packageName;
    }

    // Display wedding event information
    @Override
    public void displayInfo() {
        super.displayInfo();

        System.out.println("Bride Name: " + brideName);
        System.out.println("Groom Name: " + groomName);
        System.out.println("Wedding Theme: " + weddingTheme);
        System.out.println("Wedding Style: " + weddingStyle);
        System.out.println("Package Name: " + packageName);
        System.out.println(categorySummary());
    }

    // Convert wedding event information into a record
    @Override
    public String toRecord() {
        return super.toRecord() + "|" +
               brideName + "|" +
               groomName + "|" +
               weddingTheme + "|" +
               weddingStyle + "|" +
               packageName;
    }
}
