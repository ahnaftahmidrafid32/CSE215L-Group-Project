package kaku.mayerdua.services;

import kaku.mayerdua.enums.OrderStatus;
import kaku.mayerdua.enums.Role;
import kaku.mayerdua.exceptions.AuthorizationException;
import kaku.mayerdua.exceptions.ValidationException;
import kaku.mayerdua.models.CustomerOrder;
import kaku.mayerdua.models.OrderNote;
import kaku.mayerdua.models.User;
import kaku.mayerdua.storage.FileManager;
import kaku.mayerdua.storage.OrderManager;
import kaku.mayerdua.utility.Validation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderWorkFlowService {
    private final FileManager files;
    private final OrderManager orders;

    public OrderWorkFlowService(FileManager files) {
        this.files = files;
        this.orders = new OrderManager(files.getDataDirectory());
    }

    private void requireStatus(CustomerOrder order, OrderStatus expected, String message) {
        if (!(order.getStatus() == expected)) {
            throw new ValidationException(message);
        }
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

    public void rejectOrder(User actor, String orderId, String note) {
        requireAdmin(actor);
        CustomerOrder order = findOrder(orderId);
        requireStatus(order, OrderStatus.SUBMITTED, "Only submitted orders can be rejected.");
        order.setStatus(OrderStatus.REJECTED);
        orders.updateOrder(order);
        addNote(order, actor, noteOrDefault(note, "Administrator rejected the customer order."));
    }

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
private <Event> JPanel tasksPanel() {
        JPanel p = panel();
        p.add(label("Tasks and event-day schedule", 15, 12, 300, 25));
        JComboBox<Event> event = new JComboBox<>();
        JLabel empty = label("", 15, 35, 400, 22);
        p.add(empty);
        refreshEvent(event, empty);
        p.add(event);
        DefaultListModel<Task> tasks = new DefaultListModel<>();
        refresh(tasks, service.files().tasks());
        DefaultListModel<ScheduleItem> schedules = new DefaultListModel<>();
        refresh(schedules, service.files().schedules());
        p.add(new JScrollPane(new JList<>(tasks)) {
            {
                setBounds(15, 105, 400, 150);
            }
        });
        p.add(new JScrollPane(new JList<>(schedules)) {
            {
                setBounds(15, 280, 400, 100);
            }
        });
        JTextField name = field(470, 80, 280), person = field(470, 140, 280), deadline = field(470, 200, 280);
        addField(p, "Task / activity name", name, 470, 58, 280);
        addField(p, "Person / start time", person, 470, 118, 280);
        addField(p, "Deadline / end time", deadline, 470, 178, 280);
        p.add(button("Refresh events", 15, 400, 140, 32, () -> refreshEvents(event, empty)));
        p.add(button("Add task", 470, 250, 130, 32, () -> {
            Event e = selectedEvent(event);
            service.files().saveTask(new Task(IdGenerator.next("TSK"), e.getId(), name.getText(), person.getText(),
                    deadline.getText(), TaskStatus.PENDING.name()));
            refresh(tasks, service.files().tasks());
        }));
        p.add(button("Add schedule", 615, 250, 135, 32, () -> {
            Event e = selectedEvent(event);
            service.files().saveSchedule(new ScheduleItem(IdGenerator.next("SCH"), e.getId(), name.getText(),
                    person.getText(), deadline.getText()));
            refresh(schedules, service.files().schedules());
        }));
        return p;
    }
    
}
