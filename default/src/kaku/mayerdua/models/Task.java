package kaku.mayerdua.models;

public class Task implements RecordConvertible {
    private String id, eventId, title, assignee, deadline, status;
    public Task(String id, String eventId, String title, String assignee, String deadline, String status) { this.id=id; this.eventId=eventId; this.title=title; this.assignee=assignee; this.deadline=deadline; this.status=status; }
    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getAssignee() { return assignee; }
    public String getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public String toRecord() { return String.join("|", id, eventId, title, assignee, deadline, status); }
    @Override public String toString() { return title + " | " + assignee + " | due " + deadline + " | " + status; }
}
