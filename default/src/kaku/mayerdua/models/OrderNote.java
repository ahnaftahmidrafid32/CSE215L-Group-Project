package com.mayerdua.enums.OrderStatus;

public class OrderNote {
    private final String orderId;
    private final String authorId;
    private final String authorName;
    private final String dateTime;
    private final String message;

    public OrderNote(String orderId, String authorId, String authorName, String dateTime, String message) {
        this.orderId = orderId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.dateTime = dateTime;
        this.message = message;
    }

    public String getOrderId() { 
        return orderId;
    }
    public String getAuthorId() { 
        return authorId;
    }
    public String getAuthorName() { 
        return authorName;
    } 
    public String getDateTime() { 
        return dateTime;
    } 
    public String getMessage() { 
        return message;
    } 

    @Override
    public String toString() { 
        return dateTime + " | " + authorName + ": " + message; 
    }
}
