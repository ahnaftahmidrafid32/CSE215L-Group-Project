package kaku.mayerdua.models;

import kaku.mayerdua.enums.Role;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents an individual event organizer or an organizer working
 * for an organization. Common account fields are inherited from User.
 */
public class Organizer extends User {
    private String contactNumber;
    private String designation;
    private boolean active;
    private final List<String> managedEventIds;

    public Organizer(String name, String id, String email, String password,
                     String orgid, String contactNumber, String designation) {
        this(name, id, email, password, orgid, contactNumber, designation,
             true, new ArrayList<String>());
    }

    public Organizer(String name, String id, String email, String password,
                     String orgid, String contactNumber, String designation,
                     boolean active, List<String> managedEventIds) {
        super(name, id, email, password, orgid, Role.EVENT_ORGANIZER);
        this.contactNumber = requireText(contactNumber, "Contact number");
        this.designation = requireText(designation, "Designation");
        this.active = active;
        this.managedEventIds = new ArrayList<String>();
        if (managedEventIds != null) {
            for (String eventId : managedEventIds) {
                addManagedEvent(eventId);
            }
        }
    }

    public String getContactNumber() { return contactNumber; }
    public String getDesignation() { return designation; }
    public boolean isActive() { return active; }
    public List<String> getManagedEventIds() {
        return Collections.unmodifiableList(managedEventIds);
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = requireText(contactNumber, "Contact number");
    }

    public void setDesignation(String designation) {
        this.designation = requireText(designation, "Designation");
    }

    public void setActive(boolean active) { this.active = active; }

    public void addManagedEvent(String eventId) {
        String value = requireText(eventId, "Event ID");
        if (!managedEventIds.contains(value)) managedEventIds.add(value);
    }

    public void removeManagedEvent(String eventId) {
        managedEventIds.remove(eventId);
    }

    public boolean managesEvent(String eventId) {
        return managedEventIds.contains(eventId);
    }

    public boolean canManageEvent(Event event) {
        if (event == null || !active) return false;
        return getId().equals(event.getOwnerid())
                || managesEvent(event.getId())
                || (getOrgid() != null && !getOrgid().trim().isEmpty()
                    && getOrgid().equals(event.getOwnerid()));
    }

    @Override
    public String toRecord() {
        return super.toRecord() + "|" + encode(contactNumber) + "|"
                + encode(designation) + "|" + active + "|"
                + encode(String.join(",", managedEventIds));
    }

    public static Organizer fromRecord(String record) {
        String[] p = record.split("\\|", -1);
        if (p.length != 10) {
            throw new IllegalArgumentException("Invalid organizer record: expected 10 fields.");
        }
        if (!Role.EVENT_ORGANIZER.name().equals(p[5])) {
            throw new IllegalArgumentException("Record does not represent an organizer.");
        }
        List<String> ids = new ArrayList<String>();
        String decodedIds = decode(p[9]);
        if (!decodedIds.isEmpty()) {
            for (String id : decodedIds.split(",")) ids.add(id);
        }
        return new Organizer(decode(p[0]), decode(p[1]), decode(p[2]),
                decode(p[3]), decode(p[4]), decode(p[6]), decode(p[7]),
                Boolean.parseBoolean(p[8]), ids);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    // URL-safe Base64 avoids breaking the project's pipe-delimited records.
    private static String encode(String value) {
        return java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(java.util.Base64.getUrlDecoder().decode(value),
                java.nio.charset.StandardCharsets.UTF_8);
    }
}
