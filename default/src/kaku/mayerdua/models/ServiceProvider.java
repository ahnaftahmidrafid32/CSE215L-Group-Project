package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public class ServiceProvider extends User {

    private String serviceName;
    private String serviceType;
    private String description;
    private double servicePrice;
    private boolean available;

    // Constructor 1: Basic constructor
    public ServiceProvider(String name, String id, String email,
                           String password, String orgid,
                           String serviceName, String serviceType) {

        super(name, id, email, password, orgid, Role.SERVICE_PROVIDER);

        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.description = "No description available";
        this.servicePrice = 0.0;
        this.available = true;
    }

    // Constructor 2: Full constructor (overloading)
    public ServiceProvider(String name, String id, String email,
                           String password, String orgid,
                           String serviceName, String serviceType,
                           String description, double servicePrice,
                           boolean available) {

        super(name, id, email, password, orgid, Role.SERVICE_PROVIDER);

        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.description = description;
        this.servicePrice = servicePrice;
        this.available = available;
    }

    // Getters
    public String getServiceName() {
        return serviceName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getDescription() {
        return description;
    }

    public double getServicePrice() {
        return servicePrice;
    }

    public boolean isAvailable() {
        return available;
    }

    // Setters
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Method overloading 1: Update service details
    public void updateService(String serviceName, String serviceType) {
        this.serviceName = serviceName;
        this.serviceType = serviceType;
    }

    // Method overloading 2: Update service details with description
    public void updateService(String serviceName, String serviceType,
                              String description) {
        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.description = description;
    }

    // Method overloading 3: Update service details with price
    public void updateService(String serviceName, String serviceType,
                              String description, double servicePrice) {
        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.description = description;
        this.servicePrice = servicePrice;
    }

    // Update service price
    public void setServicePrice(double servicePrice) {
        if (servicePrice >= 0) {
            this.servicePrice = servicePrice;
        } else {
            System.out.println("Invalid service price.");
        }
    }

    // Method overloading: Availability
    public void setAvailability(boolean available) {
        this.available = available;
    }

    public void setAvailability(String status) {
        if (status.equalsIgnoreCase("available")) {
            this.available = true;
        } else if (status.equalsIgnoreCase("unavailable")) {
            this.available = false;
        } else {
            System.out.println("Invalid availability status.");
        }
    }

    // Change password using the existing User password
    public void changePassword(String oldPassword, String newPassword) {
        if (getPassword().equals(oldPassword)) {
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                setPassword(newPassword);
                System.out.println("Password updated successfully.");
            } else {
                System.out.println("New password cannot be empty.");
            }
        } else {
            System.out.println("Incorrect old password.");
        }
    }

    // Display service provider information
    @Override
    public void displayInfo() {
        System.out.println("Service Provider Information");
        System.out.println("Name: " + getName());
        System.out.println("ID: " + getId());
        System.out.println("Email: " + getEmail());
        System.out.println("Organization ID: " + getOrgid());
        System.out.println("Role: " + getRole());
        System.out.println("Service Name: " + serviceName);
        System.out.println("Service Type: " + serviceType);
        System.out.println("Description: " + description);
        System.out.println("Service Price: " + servicePrice);
        System.out.println("Availability: " +
                           (available ? "Available" : "Unavailable"));
    }

    // Convert service provider information into a record
    @Override
    public String toRecord() {
        return super.toRecord() + "|" +
               serviceName + "|" +
               serviceType + "|" +
               description + "|" +
               servicePrice + "|" +
               available;
    }
}
