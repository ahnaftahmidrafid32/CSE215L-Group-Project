package kaku.mayerdua.models;

import kaku.mayerdua.enums.OrderStatus;
import kaku.mayerdua.models.RecordConvertible;

public class CustomerOrder implements RecordConvertible {
    private final String id;
    private final String customerId;
    private final String eventId;
    private final String title;
    private final String requestedService;
    private final String description;
    private final String preferredDate;
    private final double estimatedBudget;
    private OrderStatus status;

    public CustomerOrder(String id, String customerId, String eventId, String title, 
            String requestedService, String description, String preferredDate,
                         double estimatedBudget, OrderStatus status) {
        this.id = id;
        this.customerId = customerId;
        this.eventId = eventId;
        this.title = title;
        this.requestedService = requestedService;
        this.description = description;
        this.preferredDate = preferredDate;
        this.estimatedBudget = estimatedBudget;
        this.status = status;
    }

    public String getId() { 
        return id; 
    }
    public String getCustomerId() { 
        return customerId; 
    }
    public String getEventId() { 
        return eventId; 
    }
    public String getTitle() { 
        return title; 
    }
    public String getRequestedService() { 
        return requestedService; 
    }
    public String getDescription() { 
        return description; 
    }
    public String getPreferredDate() { 
        return preferredDate; 
    }
    public double getEstimatedBudget() { 
        return estimatedBudget; 
    }
    public OrderStatus getStatus() { 
        return status; 
    }
    public void setStatus(OrderStatus status) { 
        this.status = status; 
    }

    @Override
    public String toRecord() {
        return String.join("|", id, customerId, eventId, title, requestedService,
                description, preferredDate, String.valueOf(estimatedBudget), status.name());
    }

    @Override
    public String toString() {
        return id + " | " + title + " | " + requestedService + " | " + status;
    }
}