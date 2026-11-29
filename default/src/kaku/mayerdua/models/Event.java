package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public abstract class Event implements RecordConvertible {
    private String id, title, date, time, location, status, ownerid;
    private int guestCount;
    private double budget;

    public Event(String id, String title, String date, String time, String location, String status,
                 String ownerid, int guestCount, double budget) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.location = location;
        this.status = status;
        this.ownerid = ownerid;
        this.guestCount = guestCount;
        this.budget = budget;
    }

    public abstract EventCategory getCategory();

    public abstract String categorySummary();

    public String getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDate() {
        return this.date;
    }

    public String getTime() {
        return this.time;
    }

    public String getLocation() {
        return this.location;
    }

    public String getStatus() {
        return this.status;
    }

    public String getOwnerid() {
        return this.ownerid;
    }

    public int getGuestCount() {
        return this.guestCount;
    }

    public double getBudget() {
        return this.budget;
    }

    public void setId(String id, String AdminPass) {
        if (AdminPass.equals("Admin@123")) {
            this.id = id;
        } else {
            System.out.println("Access Denied");
        }
    }

    public void setTitle(String title, String AdminPass) {
        if (AdminPass.equals("Admin@123")) {
            this.title = title;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setDate(String date, String AdminPass) {
        if (AdminPass.equals("Admin@123")) {
            this.date = date;
        } else {
            System.out.println("Access Denied");
        }
    }

    public void setTime(String time, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.time = time;
        } else {
            System.out.println("Access Denied");
        }
    }

    public void setLocation(String location, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.location = location;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setGuestCount(int guestCount, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.guestCount = guestCount;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setStatus(String status, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.status = status;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setOwnerid(String ownerid, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.ownerid = ownerid;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setBudget(double budget, String AdminPass) {
        if(AdminPass.equals("Admin@123")) {
            this.budget = budget;
        } else {
            System.out.println("Access denied");
        }
    }
    @Override
    public String toRecord() {
        return String.join("|",id,title,getCategory().name(),date,time,location," "+guestCount," "+budget,status,ownerid);
    }

    public void displayInfo() {
        System.out.println(title + " | " + getCategory() + " | " + date + " | " + status);
    }
}