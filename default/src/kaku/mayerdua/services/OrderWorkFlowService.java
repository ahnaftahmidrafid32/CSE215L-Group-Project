package kaku.mayerdua.services;

public class OrderWorkFlowService {
    private final FileManager files;
    private final OrderManager orders;

    public OrderWorkflowService(FileManager files) {
        this.files = files;
        this.orders = new OrderManager(files.getDataDirectory());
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
