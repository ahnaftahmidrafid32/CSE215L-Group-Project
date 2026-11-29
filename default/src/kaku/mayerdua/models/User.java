package kaku.mayerdua.models;

import kaku.mayerdua.enums.*;

public abstract class User implements RecordConvertible {
    private String name, id, email, password, orgid;
    private Role role;

    public User(String name, String id, String email, String password, String orgid, Role role) {
        this.name = name;
        this.id = id;
        this.email = email;
        this.password = password;
        this.orgid = orgid;
        this.role = role;
    }

    public String getName() { return this.name; }
    public String getId() { return this.id; }
    public String getEmail() { return this.email; }
    public String getPassword() { return this.password; }
    public String getOrgid() { return this.orgid; }
    public Role getRole() { return this.role; }

    public void setName(String name) { this.name = name; }
    public void setId(String id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setOrgid(String orgid) { this.orgid = orgid; }
    public void setRole(Role role) { this.role = role; }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public String toRecord() {
        return String.join("|", name, id, email, password, orgid, role.name());
    }

    public void displayInfo() {
        System.out.println("( "+name+", "+email+", "+password+", "+orgid+" )");
    }
}
