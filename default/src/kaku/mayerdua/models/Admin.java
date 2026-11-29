package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public class Admin extends User {
    private String AdminPass;
    private boolean available;

    public Admin(String name, String id, String email, String password, String orgid, Role role, String AdminPass, boolean available) {
        super(name, id, email, password, orgid, Role.ADMIN);
        this.AdminPass = AdminPass;
        this.available = available;
    }

    public boolean getAvailable() { return available; }
    public String getAdminPass() {
        if(AdminPass.equals("Admin@123")) {
            return this.AdminPass;
        }
        return "check access first";
    }

    public void setAvailable(boolean available) {
        if(AdminPass.equals("Admin@123")) {
            this.available = available;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminOrgID(String orgid) {
        if(AdminPass.equals("Admin@123")) {
            super.setOrgid(orgid);
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminID(String id) {
        if(AdminPass.equals("Admin@123")) {
            super.setId(id);
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminPass(String pass) {
        if(AdminPass.equals("Admin@123")) {
            this.AdminPass = pass;
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminEmail(String email) {
        if(AdminPass.equals("Admin@123")) {
            super.setEmail(email);
        } else {
            System.out.println("Access denied");
        }
    }

    public void setAdminName(String name) {
        if(AdminPass.equals("Admin@123")) {
            super.setName(name);
        } else {
            System.out.println("Access Denied");
        }
    }
    
    public void todisplay() {
        System.out.println("Admin in Duty :- ");
        System.out.println("Name : "+getName());
        System.out.println("Organization ID : "+getOrgid());
        System.out.println("E-Mail : "+getEmail());
    }
}
