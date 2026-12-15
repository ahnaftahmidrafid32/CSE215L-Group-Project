package kaku.mayerdua.models;

import kaku.mayerdua.enums.BookingStatus;

public class Booking implements RecordConvertible {
    private String id, eventId, serviceId, customerId, date, status;

    public Booking(String id, String eventId, String serviceId, String customerId, String date, String status) {
        this.id = id;
        this.eventId = eventId;
        this.serviceId = serviceId;
        this.customerId = customerId;
        this.date = date;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDate() {
        return date;
    }

    public String getEventId() {
        return eventId;
    }

    public String getServiceId() {
        return serviceId;
    }

    public BookingStatus getStatus() {
        return BookingStatus.valueOf(status);
    }

    public void setStatus(BookingStatus s) {
        this.status = s.name();
    }

    public String toRecord() {
        return String.join("|", id, eventId, serviceId, customerId, date, status);
    }

    public String toString() {
        return id + " | event=" + eventId + " | service=" + serviceId + " | " + status;
    }
}
