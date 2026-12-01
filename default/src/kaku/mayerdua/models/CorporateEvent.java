package kaku.mayerdua.models;

import kaku.mayerdua.enums.EventCategory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Corporate event specialization of the existing abstract Event model.
 */
public class CorporateEvent extends Event {
    private String companyName;
    private String corporateEventType;
    private String purpose;
    private String eventFormat;
    private String registrationDeadline;
    private String cateringRequirements;
    private String technicalRequirements;
    private String corporateTheme;
    private final List<String> speakers;
    private final List<AgendaItem> agendaItems;

    public CorporateEvent(String id, String title, String date, String time,
                          String location, String status, String ownerid,
                          int guestCount, double budget, String companyName,
                          String corporateEventType, String purpose) {
        this(id, title, date, time, location, status, ownerid, guestCount,
             budget, companyName, corporateEventType, purpose, "In-person",
             "", "", "", "", new ArrayList<String>(),
             new ArrayList<AgendaItem>());
    }

    public CorporateEvent(String id, String title, String date, String time,
                          String location, String status, String ownerid,
                          int guestCount, double budget, String companyName,
                          String corporateEventType, String purpose,
                          String eventFormat, String registrationDeadline,
                          String cateringRequirements,
                          String technicalRequirements, String corporateTheme,
                          List<String> speakers, List<AgendaItem> agendaItems) {
        super(id, title, date, time, location, status, ownerid, guestCount, budget);
        this.companyName = requireText(companyName, "Company name");
        this.corporateEventType = requireText(corporateEventType, "Corporate event type");
        this.purpose = safe(purpose);
        this.eventFormat = safe(eventFormat);
        this.registrationDeadline = safe(registrationDeadline);
        this.cateringRequirements = safe(cateringRequirements);
        this.technicalRequirements = safe(technicalRequirements);
        this.corporateTheme = safe(corporateTheme);
        this.speakers = new ArrayList<String>();
        if (speakers != null) {
            for (String speaker : speakers) addSpeaker(speaker);
        }
        this.agendaItems = new ArrayList<AgendaItem>();
        if (agendaItems != null) {
            for (AgendaItem item : agendaItems) addAgendaItem(item);
        }
        validateCorporateDetails();
    }

    public String getCompanyName() { return companyName; }
    public String getCorporateEventType() { return corporateEventType; }
    public String getPurpose() { return purpose; }
    public String getEventFormat() { return eventFormat; }
    public String getRegistrationDeadline() { return registrationDeadline; }
    public String getCateringRequirements() { return cateringRequirements; }
    public String getTechnicalRequirements() { return technicalRequirements; }
    public String getCorporateTheme() { return corporateTheme; }
    public List<String> getSpeakers() { return Collections.unmodifiableList(speakers); }
    public List<AgendaItem> getAgendaItems() { return Collections.unmodifiableList(agendaItems); }

    public void setCompanyName(String value) { companyName = requireText(value, "Company name"); }
    public void setCorporateEventType(String value) { corporateEventType = requireText(value, "Corporate event type"); }
    public void setPurpose(String value) { purpose = safe(value); }
    public void setEventFormat(String value) { eventFormat = safe(value); }
    public void setRegistrationDeadline(String value) { registrationDeadline = safe(value); }
    public void setCateringRequirements(String value) { cateringRequirements = safe(value); }
    public void setTechnicalRequirements(String value) { technicalRequirements = safe(value); }
    public void setCorporateTheme(String value) { corporateTheme = safe(value); }

    public void addSpeaker(String speaker) {
        String value = requireText(speaker, "Speaker name");
        if (!speakers.contains(value)) speakers.add(value);
    }

    public void removeSpeaker(String speaker) { speakers.remove(speaker); }

    public void addAgendaItem(AgendaItem item) {
        if (item == null) throw new IllegalArgumentException("Agenda item cannot be null.");
        if (!getId().equals(item.getEventId())) {
            throw new IllegalArgumentException("Agenda item belongs to a different event.");
        }
        for (AgendaItem existing : agendaItems) {
            if (existing.getId().equals(item.getId())) {
                throw new IllegalArgumentException("Duplicate agenda item ID.");
            }
        }
        agendaItems.add(item);
    }

    public void removeAgendaItem(String agendaItemId) {
        agendaItems.removeIf(item -> item.getId().equals(agendaItemId));
    }

    public void validateCorporateDetails() {
        if (getGuestCount() < 0) throw new IllegalArgumentException("Participant count cannot be negative.");
        if (getBudget() < 0) throw new IllegalArgumentException("Budget cannot be negative.");
        if (getDate() == null || getDate().trim().isEmpty()) {
            throw new IllegalArgumentException("Event date cannot be empty.");
        }
    }

    @Override
    public EventCategory getCategory() { return EventCategory.CORPORATE; }

    @Override
    public String categorySummary() {
        return "Corporate " + corporateEventType + " for " + companyName
                + " | Expected participants: " + getGuestCount()
                + " | Format: " + eventFormat;
    }

    @Override
    public String toRecord() {
        StringBuilder speakerData = new StringBuilder();
        for (String speaker : speakers) {
            if (speakerData.length() > 0) speakerData.append(",");
            speakerData.append(encode(speaker));
        }
        StringBuilder agendaData = new StringBuilder();
        for (AgendaItem item : agendaItems) {
            if (agendaData.length() > 0) agendaData.append(";");
            agendaData.append(encode(item.toRecord()));
        }
        return super.toRecord() + "|" + encode(companyName) + "|"
                + encode(corporateEventType) + "|" + encode(purpose) + "|"
                + encode(eventFormat) + "|" + encode(registrationDeadline) + "|"
                + encode(cateringRequirements) + "|" + encode(technicalRequirements) + "|"
                + encode(corporateTheme) + "|" + speakerData + "|" + agendaData;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    private static String safe(String value) { return value == null ? "" : value.trim(); }

    private static String encode(String value) {
        return java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
