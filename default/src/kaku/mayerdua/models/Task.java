package kaku.mayerdua.models;

public class Task implements RecordConvertible {
    private String id;
    private String eventid;
    private String title;
    private String assignee;
    private String deadline;
    private String status;

    public Task(String id, String eventid, String title, String assignee, String deadline, String status) {
        this.id = id;
        this.eventid = eventid;
        this.title = title;
        this.assignee = assignee;
        this.deadline = deadline;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getEventId() {
        return eventid;
    }

    public String getTitle() {
        return title;
    }

    public String getAssignee() {
        return assignee;
    }

    public String getDeadline() {
        return deadline;
    }

    public String getStatus() {
        return status;
    }

    public String toRecord() {
        return String.join("|", id, eventid, title, assignee, deadline, status);
    }

    @Override
    public String toString() {
        return title + " | " + assignee + " | due " + deadline + " | " + status;
    }
}
