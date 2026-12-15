package kaku.mayerdua.services;

import kaku.mayerdua.enums.OrderStatus;
import kaku.mayerdua.enums.Role;
import kaku.mayerdua.exceptions.AuthorizationException;
import kaku.mayerdua.exceptions.ValidationException;
import kaku.mayerdua.models.CustomerOrder;
import kaku.mayerdua.models.Event;
import kaku.mayerdua.models.OrderNote;
import kaku.mayerdua.models.User;
import kaku.mayerdua.storage.FileManager;
import kaku.mayerdua.storage.OrderManager;
import kaku.mayerdua.utility.IDGenerator;
import kaku.mayerdua.utility.Validation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Business rules for customer orders; existing booking methods remain unchanged. */
public class OrderWorkFlowService {
    private final FileManager files;
    private final OrderManager orders;

    public OrderWorkFlowService(FileManager files) {
        this.files = files;
        this.orders = new OrderManager(files.getDataDirectory());
    }

    public CustomerOrder submitOrder(User actor, String eventId, String title, String requestedService,
                                     String description, String preferredDate, double budget) {
        if (actor == null || actor.getRole() != Role.CUSTOMER) {
            throw new AuthorizationException("Only a customer can submit a customer order.");
        }
        Validation.required(title, "Order title");
        Validation.required(requestedService, "Requested service");
        Validation.required(description, "Order description");
        Validation.date(preferredDate);
        if (budget < 0) throw new ValidationException("Estimated budget cannot be negative.");

        Event selectedEvent = null;
        for (Event event : files.events()) {
            if (event.getId().equals(eventId)) { selectedEvent = event; break; }
        }
        if (selectedEvent == null) throw new ValidationException("Select an existing event first.");
        if (!selectedEvent.getOwnerId().equals(actor.getId())) {
            throw new AuthorizationException("You can submit orders only for your own events.");
        }

        CustomerOrder order = new CustomerOrder(nextOrderId(), actor.getId(), eventId,
                title.trim(), requestedService.trim(), description.trim(), preferredDate,
                budget, OrderStatus.SUBMITTED);
        orders.saveOrder(order);
        addSystemNote(order, actor, "Customer submitted this order for administrator review.");
        return order;
    }

    public List<CustomerOrder> visibleOrders(User actor) {
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        List<CustomerOrder> result = new ArrayList<>();
        for (CustomerOrder order : orders.orders()) {
            if (actor.getRole() == Role.ADMIN
                    || (actor.getRole() == Role.CUSTOMER && actor.getId().equals(order.getCustomerId()))
                    || ((actor.getRole() == Role.EVENT_ORGANIZER || actor.getRole() == Role.SERVICE_PROVIDER)
                        && isIssuedOrLater(order.getStatus()))) {
                result.add(order);
            }
        }
        return result;
    }

    private boolean isIssuedOrLater(OrderStatus status) {
        return status == OrderStatus.ISSUED || status == OrderStatus.IN_PROGRESS
                || status == OrderStatus.ON_HOLD || status == OrderStatus.COMPLETED;
    }

    public void approveOrder(User actor, String orderId, String note) {
        requireAdmin(actor);
        CustomerOrder order = findOrder(orderId);
        requireStatus(order, OrderStatus.SUBMITTED, "Only submitted orders can be approved.");
        order.setStatus(OrderStatus.APPROVED);
        orders.updateOrder(order);
        addNote(order, actor, noteOrDefault(note, "Administrator approved the customer order."));
    }

    public void rejectOrder(User actor, String orderId, String note) {
        requireAdmin(actor);
        CustomerOrder order = findOrder(orderId);
        requireStatus(order, OrderStatus.SUBMITTED, "Only submitted orders can be rejected.");
        order.setStatus(OrderStatus.REJECTED);
        orders.updateOrder(order);
        addNote(order, actor, noteOrDefault(note, "Administrator rejected the customer order."));
    }

    /** Issuing publishes an approved order to every organizer and service provider account. */
    public void issueOrder(User actor, String orderId, String note) {
        requireAdmin(actor);
        CustomerOrder order = findOrder(orderId);
        requireStatus(order, OrderStatus.APPROVED, "Approve the order before issuing it.");
        order.setStatus(OrderStatus.ISSUED);
        orders.updateOrder(order);
        addNote(order, actor, noteOrDefault(note, "Administrator issued this order to the operations team."));
    }

    public void updateWorkStatus(User actor, String orderId, OrderStatus newStatus, String note) {
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        CustomerOrder order = findOrder(orderId);
        if (newStatus == null) throw new ValidationException("Select a new status.");
        if (actor.getRole() == Role.ADMIN) {
            if (newStatus == OrderStatus.SUBMITTED || newStatus == OrderStatus.APPROVED
                    || newStatus == OrderStatus.ISSUED || newStatus == OrderStatus.REJECTED
                    || newStatus == OrderStatus.CANCELLED) {
                throw new ValidationException("Use the dedicated approval, issue, reject, or cancel action for that status.");
            }
            if (!isIssuedOrLater(order.getStatus())) {
                throw new ValidationException("Issue the order before changing its work status.");
            }
        } else if (actor.getRole() == Role.EVENT_ORGANIZER || actor.getRole() == Role.SERVICE_PROVIDER) {
            if (!isIssuedOrLater(order.getStatus())) {
                throw new AuthorizationException("This order is not issued to the operations team yet.");
            }
            if (newStatus != OrderStatus.IN_PROGRESS && newStatus != OrderStatus.ON_HOLD
                    && newStatus != OrderStatus.COMPLETED) {
                throw new AuthorizationException("Operational staff can set In Progress, On Hold, or Completed.");
            }
        } else {
            throw new AuthorizationException("Customers cannot change operational order status.");
        }
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new ValidationException("Completed orders are closed. Ask an administrator to review the order.");
        }
        if (order.getStatus() == OrderStatus.ISSUED && newStatus == OrderStatus.COMPLETED) {
            throw new ValidationException("Move the order to In Progress before completing it.");
        }
        order.setStatus(newStatus);
        orders.updateOrder(order);
        addNote(order, actor, noteOrDefault(note, "Status changed to " + newStatus + "."));
    }

    public void addProgressNote(User actor, String orderId, String message) {
        Validation.required(message, "Progress note");
        CustomerOrder order = findOrder(orderId);
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        if (actor.getRole() == Role.CUSTOMER) {
            if (!actor.getId().equals(order.getCustomerId())) throw new AuthorizationException("You cannot view this order.");
            throw new AuthorizationException("Customers can view progress notes but cannot add operational notes.");
        }
        if (actor.getRole() == Role.EVENT_ORGANIZER || actor.getRole() == Role.SERVICE_PROVIDER) {
            if (!isIssuedOrLater(order.getStatus())) throw new AuthorizationException("This order has not been issued yet.");
        } else if (actor.getRole() != Role.ADMIN) {
            throw new AuthorizationException("You cannot add an order note.");
        }
        addNote(order, actor, message.trim());
    }

    public List<OrderNote> notesFor(User actor, String orderId) {
        CustomerOrder order = findOrder(orderId);
        if (actor == null) throw new AuthorizationException("Please sign in first.");
        if (actor.getRole() == Role.CUSTOMER && !actor.getId().equals(order.getCustomerId())) {
            throw new AuthorizationException("You cannot view this order.");
        }
        if ((actor.getRole() == Role.EVENT_ORGANIZER || actor.getRole() == Role.SERVICE_PROVIDER)
                && !isIssuedOrLater(order.getStatus())) {
            throw new AuthorizationException("This order has not been issued yet.");
        }
        return orders.notesFor(orderId);
    }

    /** Avoid reusing an order ID when the application is restarted. */
    private String nextOrderId() {
        String id;
        boolean exists;
        do {
            id = IDGenerator.next("ORD");
            exists = false;
            for (CustomerOrder order : orders.orders()) {
                if (order.getId().equals(id)) { exists = true; break; }
            }
        } while (exists);
        return id;
    }

    private CustomerOrder findOrder(String id) {
        for (CustomerOrder order : orders.orders()) if (order.getId().equals(id)) return order;
        throw new ValidationException("The selected customer order does not exist.");
    }

    private void requireAdmin(User actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new AuthorizationException("Only an administrator can approve, reject, or issue orders.");
        }
    }

    private void requireStatus(CustomerOrder order, OrderStatus expected, String message) {
        if (order.getStatus() != expected) throw new ValidationException(message);
    }

    private String noteOrDefault(String note, String fallback) {
        return note == null || note.isBlank() ? fallback : note.trim();
    }

    private void addSystemNote(CustomerOrder order, User actor, String message) {
        addNote(order, actor, message);
    }

    private void addNote(CustomerOrder order, User actor, String message) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        orders.addNote(new OrderNote(order.getId(), actor.getId(), actor.getName(), now, message));
    }
}
