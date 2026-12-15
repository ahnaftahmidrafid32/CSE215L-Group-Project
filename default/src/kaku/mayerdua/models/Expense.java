package kaku.mayerdua.models;

public class Expense implements RecordConvertible {
    private String id, eventId, category, description;
    private double amount;

    public Expense(String id, String eventId, String category, String description, double amount) {
        this.id = id;
        this.eventId = eventId;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public String getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public String toRecord() {
        return String.join("|", id, eventId, category, description, "" + amount);
    }

    public String toString() {
        return category + " | " + description + " | $" + String.format("%.2f", amount);
    }
}

