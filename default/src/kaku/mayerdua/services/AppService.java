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

    private User findUser(String id) {
        for (User user : files.users())
            if (user.getId().equals(id))
                return user;
        throw new AuthorizationException("Unknown event owner.");
    }

    public Booking requestBooking(String eventId, String serviceId, String customerId, String date) {
        Validation.date(date);
        EventService service = findService(serviceId);
        if (!service.isAvailable())
            throw new BookingException("This service is unavailable.");
        for (Booking booking : files.bookings())
            if (booking.getServiceId().equals(serviceId) && booking.getDate().equals(date)
                    && booking.getStatus() != BookingStatus.REJECTED && booking.getStatus() != BookingStatus.CANCELLED)
                throw new BookingException("The service already has a booking on that date.");
        Booking booking = new Booking(IdGenerator.next("BKG"), eventId, serviceId, customerId, date,
                BookingStatus.PENDING.name());
        files.saveBooking(booking);
        return booking;
    }

    public Booking requestBooking(User actor, String eventId, String serviceId, String date) {
        Validation.date(date);
        Event event = findEvent(eventId);
        if (actor == null || (actor.getRole() != Role.ADMIN && actor.getRole() != Role.CUSTOMER))
            throw new AuthorizationException("Only a customer or administrator may request a booking.");
        if (actor.getRole() == Role.CUSTOMER && !actor.getId().equals(event.getOwnerId()))
            throw new AuthorizationException("Customers may book only for their own events.");
        EventService service = findService(serviceId);
        if (!service.isAvailable())
            throw new BookingException("This service is unavailable.");
        for (Booking booking : files.bookings())
            if (booking.getServiceId().equals(serviceId) && booking.getDate().equals(date)
                    && booking.getStatus() != BookingStatus.REJECTED && booking.getStatus() != BookingStatus.CANCELLED)
                throw new BookingException("The service already has a booking on that date.");
        Booking booking = new Booking(IdGenerator.next("BKG"), eventId, serviceId, actor.getId(), date,
                BookingStatus.PENDING.name());
        files.saveBooking(booking);
        return booking;
    }

    public void updateBookingStatus(User actor, String bookingId, BookingStatus status) {
        for (Booking booking : files.bookings())
            if (booking.getId().equals(bookingId)) {
                authorization.requireBookingManagement(actor, findService(booking.getServiceId()));
                booking.setStatus(status);
                files.updateBooking(booking);
                return;
            }
        throw new BookingException("The selected booking does not exist.");
    }

    
}
