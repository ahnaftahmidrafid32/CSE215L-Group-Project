package com.mayerdua.enums.OrderStatus;

public class Organization implements RecordConvertible {
    private String id;
    private String name; 
    private String contactEmail;
    private String description;

    public Organization(String id, String name, String email, String description) {
        this.id = id;
        this.name = name;
        this.contactEmail = email;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String toRecord() {
        return String.join("|", id, name, contactEmail, description);
    }

    public String toString() {
        return name + " (" + contactEmail + ")";
    }
}