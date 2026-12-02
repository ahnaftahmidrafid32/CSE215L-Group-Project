package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public class Customer extends User {

    private String phone;

    public Customer(String name, String id, String email,
                    String password, String orgid, String phone) {

        super(name, id, email, password, orgid, Role.CUSTOMER);
        this.phone = phone;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @Override
    public void displayInfo() {
        System.out.println("Customer Information: ");
        System.out.println("Name: " + getName());
        System.out.println("ID: " + getId());
        System.out.println("Email: " + getEmail());
        System.out.println("Phone: " + phone);
    }

    @Override
    public String toRecord() {
        return super.toRecord() + "|" + phone;
    }
}