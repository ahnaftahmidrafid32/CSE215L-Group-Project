public abstract class Event implements RecordConvertible {
    private String id, title,date,time, location, status, ownerid;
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

    public String getId() { return this.id; }

    public String getTitle() { return this.title; }

    public String getDate() { return this.date; }

    public String getTime() { return this.time; }

    public String getLocation() { return this.location; }

    public String getStatus() { return this.status; }

    public String getOwnerid() { return this.ownerid; }

    public int getGuestCount() { return this.guestCount; }

    public double getBudget() { return this.budget; }

    public void setId(String id) { this.id = id; }

    public void setTitle(String title) { this.title = title; }

    public void setDate(String date) { this.date = date; }

    public void setTime(String time) { this.time = time; }

    public void setLocation(String location) { this.location = location; }

    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public void setStatus(String status) { this.status = status; }

    public void setOwnerid(String ownerid) { this.ownerid = ownerid; }

    public void setBudget(double budget) { this.budget = budget; }

    @Override
    public String toRecord() {
        return String.join("|",id,title,getCategory().name(),date,time,location," "+guestCount," "+budget,status,ownerid);
    }

    public void displayInfo() {
        System.out.println(title + " | " + getCategory() + " | " + date + " | " + status);
    }
}