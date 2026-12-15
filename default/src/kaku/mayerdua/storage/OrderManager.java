package kaku.mayerdua.storage;

import kaku.mayerdua.enums.OrderStatus;
import kaku.mayerdua.exceptions.StorageException;
import kaku.mayerdua.models.CustomerOrder;
import kaku.mayerdua.models.OrderNote;
import java.io.*;
import java.nio.*;
import java.util.*;

public class OrderManager {
    private final File ordersFile;
    private final File notesFile;

    public OrderManager(String dataDirectory) {
        File folder = new File(dataDirectory);

        if (!folder.exists() && !folder.mkdirs()) {
            throw new StorageException("Cannot create order storage folder.");
        }

        ordersFile = new File(folder, "customer_orders.txt");
        notesFile = new File(folder, "order_updates.txt");

        createFileIfNeeded(ordersFile);
        createFileIfNeeded(notesFile);
    }

    private void createFileIfNeeded(File file) {
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new StorageException("Cannot create " + file.getName(), e);
        }
    }

    private String encode(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
public void updateOrder(CustomerOrder updatedOrder) {
        List<CustomerOrder> allOrders = orders();
        List<String> lines = new ArrayList<>();
        boolean found = false;

        for (CustomerOrder order : allOrders) {
            if (order.getId().equals(updatedOrder.getId())) {
                order = updatedOrder;
                found = true;
            }

            String line = String.join("|", encode(order.getId()), encode(order.getCustomerId()), encode(order.getEventId()), encode(order.getTitle()), encode(order.getRequestedService()), encode(order.getDescription()), encode(order.getPreferredDate()), String.valueOf(order.getEstimatedBudget()), order.getStatus().name());
            lines.add(line);
        }

        if (!found) {
            throw new StorageException("The selected order was not found.");
        }

        rewriteFile(ordersFile, lines);
    }
    
    public void addNote(OrderNote note) {
        String line = String.join("|", encode(note.getOrderId()), encode(note.getAuthorId()), encode(note.getAuthorName()), encode(note.getDateTime()), encode(note.getMessage()));
        appendLine(notesFile, line);
    }
    
    public List<OrderNote> notesFor(String orderId) {
        List<OrderNote> result = new ArrayList<>();
        List<String> lines = readLines(notesFile);
        for (String line : lines) {
            try {
                List<String> fields = split(line);
                if (fields.size() >= 5 && fields.get(0).equals(orderId)) {
                    OrderNote note = new OrderNote(fields.get(0), fields.get(1), fields.get(2), fields.get(3), fields.get(4));
                    result.add(note);
                }
            } catch (RuntimeException e) {}
        }
        return result;
    }
    
}
