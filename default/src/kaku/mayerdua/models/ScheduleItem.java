package kaku.mayerdua.models;

public class ScheduleItem implements RecordConvertible {
    private String id, eventId, name, start, end;
    public ScheduleItem(String id, String eventId, String name, String start, String end) { this.id=id; this.eventId=eventId; this.name=name; this.start=start; this.end=end; }
    public String getId() { return id; }
    public String getEventId() { return eventId; }
    public String getName() { return name; }
    public String getStart() { return start; }
    public String getEnd() { return end; }
    public String toRecord() { return String.join("|", id, eventId, name, start, end); }
    @Override public String toString() { return start + " - " + end + " | " + name; }
}
