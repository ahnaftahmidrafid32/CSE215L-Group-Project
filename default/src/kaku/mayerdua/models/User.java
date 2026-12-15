package kaku.mayerdua.models;

import kaku.mayerdua.enums.Role;

public abstract class User implements RecordConvertible {
    protected String id, name, email, password, organizationId;
    protected Role role;

    protected User(String id, String name, String email, String password, Role role) {
        this.id = id; this.name = name; this.email = email; this.password = password; this.role = role;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getOrganizationId() { return organizationId; }
    public void setName(String value) { name = value; }
    public void setEmail(String value) { email = value; }
    public void setOrganizationId(String value) { organizationId = value; }
    public String toRecord() { return String.join("|", id, name, email, password, role.name(), organizationId == null ? "" : organizationId); }
    public String display() { return name + " (" + role + ", " + email + ")"; }
    @Override public String toString() { return name + " | " + role + " | " + email + " | " + id; }
    public String authorityLevel() { return role == Role.ADMIN ? "Full system authority" : "Scoped " + role.name().toLowerCase().replace('_', ' ') + " authority"; }
}
