package kaku.mayerdua.services;

import java.util.*;

public class AnalyticsData {
    private final Map<String, Number> bookingStatuses = new LinkedHashMap<>();
    private final Map<String, Number> monthlyBookings = new LinkedHashMap<>();
    private final Map<String, Number> yearlyEventGrowth = new LinkedHashMap<>();
    private final Map<String, Number> serviceAvailability = new LinkedHashMap<>();

    private int eventCount;
    private double bookingValue;

    public Map<String, Number> getBookingstatuses() { return bookingStatuses; }

    public Map<String, Number> getMonthlyBookings() { return monthlyBookings; }

    public Map<String, Number> getYearlyEventGrowth() { return yearlyEventGrowth; }

    public Map<String,Number> getServiceAvailability() { return serviceAvailability; }

    public int getEventCount() { return eventCount; }

    public double getBookingValue() { return bookingValue; }

    public void setEventCount(int eventCount) {
        this.eventCount = eventCount;
    }

    public void setBookingValue(double bookingValue) {
        this.bookingValue = bookingValue;
    }
}
