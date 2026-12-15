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
public User changeUserRole(Admin actor, String targetId, Role newRole) {
    for (User user : files.users())
        if (user.getId().equals(targetId)) return updateUserByAdmin(actor, targetId, user.getName(), newRole);
    throw new ValidationException("The selected user does not exist.");
}

    private User makeUser(String id, String name, String email, String password, Role role) {
        return switch (role) {
            case ADMIN -> new Admin(id, name, email, password);
            case CUSTOMER -> new Customer(id, name, email, password);
            case ORGANIZER -> new Organizer(id, name, email, password);
            case SERVICE_PROVIDER -> new ServiceProvider(id, name, email, password);
        };
    }

    public Event createEvent(String title, EventCategory category, String date, String time, String location, int guests, double budget, String owner) {
        return createEvent(findUser(owner), title, category, date, time, location, guests, budget);
    }

    public Event createEvent(User actor, String title, EventCategory category, String date, String time, String location, int guests, double budget) {
        if (actor == null || (actor.getRole() != Role.ADMIN && actor.getRole() != Role.CUSTOMER
                && actor.getRole() != Role.ORGANIZER))
            throw new AuthorizationException("Only admins, customers, and organizers may create events.");
        Validation.required(title, "Title");
        Validation.required(date, "Date");
        Validation.date(date);
        Validation.required(time, "Time");
        Validation.required(location, "Location");
        if (guests < 1)
            throw new ValidationException("Guest count must be positive.");
        if (budget < 0)
            throw new ValidationException("Budget cannot be negative.");
        String id = IdGenerator.next("EVT");
        Event event = switch (category) {
            case WEDDING -> new WeddingEvent(id, title, date, time, location, guests, budget, "PLANNED", actor.getId());
            case BIRTHDAY ->
                    new BirthdayEvent(id, title, date, time, location, guests, budget, "PLANNED", actor.getId());
            case CORPORATE ->
                    new CorporateEvent(id, title, date, time, location, guests, budget, "PLANNED", actor.getId());
        };
        files.saveEvent(event);
        return event;
    }
    public User login(String name, String email, String password) {
        Validation.required(email, "Email");
        Validation.required(password, "Password");
        for (User user : files.users()) {
            boolean nameMatches = name == null || name.isBlank() || user.getName().equalsIgnoreCase(name.trim());
            if (nameMatches && user.getEmail().equalsIgnoreCase(email.trim())
                    && SimplePassword.matches(password, user.getPassword()))
                return user;
        }
        throw new AuthorizationException("Incorrect name, email, or password.");
    }

    public User register(String name, String email, String password, Role role) {
        Validation.required(name, "Name");
        Validation.email(email);
        Validation.required(password, "Password");
        if (password.length() < 8)
            throw new ValidationException("Password must contain at least 8 characters.");
        for (User user : files.users())
            if (user.getEmail().equalsIgnoreCase(email))
                throw new ValidationException("Email is already registered.");
        if (role == null || role == Role.ADMIN)
            throw new AuthorizationException("Admin accounts are created by an administrator.");
        User user = makeUser(IdGenerator.next("USR"), name, email, SimplePassword.store(password), role);
        files.saveUser(user);
        return user;
    }

    public User registerByAdmin(Admin actor, String name, String email, String password, Role role) {
        authorization.requireAdmin(actor);
        Validation.required(name, "Name");
        Validation.email(email);
        Validation.required(password, "Password");
        if (password.length() < 8)
            throw new ValidationException("Password must contain at least 8 characters.");
        if (role == null)
            throw new ValidationException("Role is required.");
        for (User user : files.users())
            if (user.getEmail().equalsIgnoreCase(email.trim()))
                throw new ValidationException("Email is already registered.");
        User user = makeUser(IdGenerator.next("USR"), name.trim(), email.trim(), SimplePassword.store(password), role);
        files.saveUser(user);
        return user;
    }

    public User updateUserByAdmin(Admin actor, String targetId, String newName, Role newRole) {
        authorization.requireAdmin(actor);
        Validation.required(newName, "Name");
        List<User> users = files.users();
        for (User user : users)
            if (user.getId().equals(targetId)) {
                if (newRole == null)
                    throw new ValidationException("Role is required.");
                User replacement = makeUser(user.getId(), newName, user.getEmail(), user.getPassword(), newRole);
                replacement.setOrganizationId(user.getOrganizationId());
                users.set(users.indexOf(user), replacement);
                files.replaceUsers(users);
                return replacement;
            }
        throw new ValidationException("The selected user does not exist.");
    }
}
