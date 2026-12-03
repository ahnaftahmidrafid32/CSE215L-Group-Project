package kaku.mayerdua.models;

public class EventService implements RecordConvertible {
    private String id, name, type, providerId, description;
    private double price;
    private boolean available;

    public EventService(String id, String name, String type, String providerId, String description, double price,
                        boolean available) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.providerId = providerId;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getProviderId() {
        return providerId;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public String toRecord() {
        return String.join("|", id, name, type, providerId, description, "" + price, "" + available);
    }

    public String toString() {
        return name + " | " + type + " | $" + String.format("%.2f", price)
                + (available ? " | Available" : " | Unavailable");
    }
}
