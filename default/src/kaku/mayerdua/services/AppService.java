package kaku.mayerdua.services;

import kaku.mayerdua.models.*;
import kaku.mayerdua.storage.FileManager;

public class AppService {
    private final FileManager files;
    private final AuthorizationService authorize = new AuthorizationService();

    public AppService() {
        files = new FileManager();
        files.seed();
    }

    public FileManager files() { return files; }

    public AuthorizationService authorization() { return authorize; }

    public User login(String name, String email, String password) {
        return login("", email, password);
    }

    private Event findEvent(String id) {
        for (Event event : files.events())
            if (event.getId().equals(id))
                return event;
        throw new BookingException("The selected event does not exist.");
    }

    private EventService findService(String id) {
        for (EventService service : files.services())
            if (service.getId().equals(id))
                return service;
        throw new BookingException("The selected service does not exist.");
    }

    public double totalExpenses(String eventId) {
        double total = 0;
        for (Expense expense : files.expenses())
            if (expense.getEventId().equals(eventId))
                total += expense.getAmount();
        return total;
    }

    public String report() {
        double expenses = 0;
        for (Expense expense : files.expenses())
            expenses += expense.getAmount();
        return "Events: " + files.events().size() + "\nBookings: " + files.bookings().size() + "\nGuests: "
                + files.guests().size() + "\nExpenses: $" + String.format("%.2f", expenses) + "\nTasks: "
                + files.tasks().size();
    }
}
