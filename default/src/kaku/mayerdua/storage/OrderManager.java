package kaku.mayerdua.storage;

import kaku.mayerdua.enums.OrderStatus;
import kaku.mayerdua.exceptions.StorageException;
import kaku.mayerdua.models.CustomerOrder;
import kaku.mayerdua.models.OrderNote;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes customer orders using ordinary TXT files. */
public class OrderManager {
    private final File ordersFile;
    private final File notesFile;

    public OrderManager(String dataDirectory) {
        File folder = new File(dataDirectory);

        // Create the data folder if it does not exist.
        if (!folder.exists() && !folder.mkdirs()) {
            throw new StorageException("Cannot create order storage folder.");
        }

        ordersFile = new File(folder, "customer_orders.txt");
        notesFile = new File(folder, "order_updates.txt");

        createFileIfNeeded(ordersFile);
        createFileIfNeeded(notesFile);
    }

    // Create an empty TXT file the first time the program needs it.
    private void createFileIfNeeded(File file) {
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new StorageException("Cannot create " + file.getName(), e);
        }
    }

    // Escape special characters so one order always stays on one line.
    private String encode(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                    .replace("|", "\\p")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    // Split a saved line at | while keeping escaped | characters inside a field.
    private List<String> split(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);

            if (escaped) {
                if (character == 'p') current.append('|');
                else if (character == 'n') current.append('\n');
                else if (character == 'r') current.append('\r');
                else current.append(character);
                escaped = false;
            } else if (character == '\\') {
                escaped = true;
            } else if (character == '|') {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }

        if (escaped) current.append('\\');
        values.add(current.toString());
        return values;
    }

    // Read every line from a TXT file and return the lines in an ArrayList.
    private List<String> readLines(File file) {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new StorageException("Cannot read " + file.getName(), e);
        }

        return lines;
    }

    // Save one new line at the end of a TXT file. true means append mode.
    private void appendLine(File file, String line) {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(file, StandardCharsets.UTF_8, true))) {
            writer.println(line);
            if (writer.checkError()) {
                throw new StorageException("Cannot write " + file.getName());
            }
        } catch (IOException e) {
            throw new StorageException("Cannot write " + file.getName(), e);
        }
    }

    // Replace the contents of a TXT file. This is used when an order is updated.
    private void rewriteFile(File file, List<String> lines) {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.println(line);
            }
            if (writer.checkError()) {
                throw new StorageException("Cannot update " + file.getName());
            }
        } catch (IOException e) {
            throw new StorageException("Cannot update " + file.getName(), e);
        }
    }

    // Convert the lines in customer_orders.txt back into CustomerOrder objects.
    public List<CustomerOrder> orders() {
        List<CustomerOrder> result = new ArrayList<>();
        List<String> lines = readLines(ordersFile);

        for (String line : lines) {
            try {
                List<String> fields = split(line);
                if (fields.size() < 9) {
                    continue;
                }

                CustomerOrder order = new CustomerOrder(
                        fields.get(0), fields.get(1), fields.get(2), fields.get(3),
                        fields.get(4), fields.get(5), fields.get(6),
                        Double.parseDouble(fields.get(7)),
                        OrderStatus.valueOf(fields.get(8))
                );
                result.add(order);
            } catch (RuntimeException e) {
                // Skip a damaged line instead of stopping the whole program.
            }
        }

        return result;
    }

    // Convert an order object into text and append it to customer_orders.txt.
    public void saveOrder(CustomerOrder order) {
        String line = String.join("|",
                encode(order.getId()),
                encode(order.getCustomerId()),
                encode(order.getEventId()),
                encode(order.getTitle()),
                encode(order.getRequestedService()),
                encode(order.getDescription()),
                encode(order.getPreferredDate()),
                String.valueOf(order.getEstimatedBudget()),
                order.getStatus().name()
        );
        appendLine(ordersFile, line);
    }

    // Find the selected order, replace it, and save the full list again.
    public void updateOrder(CustomerOrder updatedOrder) {
        List<CustomerOrder> allOrders = orders();
        List<String> lines = new ArrayList<>();
        boolean found = false;

        for (CustomerOrder order : allOrders) {
            if (order.getId().equals(updatedOrder.getId())) {
                order = updatedOrder;
                found = true;
            }

            String line = String.join("|",
                    encode(order.getId()), encode(order.getCustomerId()),
                    encode(order.getEventId()), encode(order.getTitle()),
                    encode(order.getRequestedService()), encode(order.getDescription()),
                    encode(order.getPreferredDate()),
                    String.valueOf(order.getEstimatedBudget()), order.getStatus().name()
            );
            lines.add(line);
        }

        if (!found) {
            throw new StorageException("The selected order was not found.");
        }

        rewriteFile(ordersFile, lines);
    }

    // Add a comment/update made by an admin, organizer, or service provider.
    public void addNote(OrderNote note) {
        String line = String.join("|",
                encode(note.getOrderId()),
                encode(note.getAuthorId()),
                encode(note.getAuthorName()),
                encode(note.getDateTime()),
                encode(note.getMessage())
        );
        appendLine(notesFile, line);
    }

    // Return only the updates that belong to the selected order.
    public List<OrderNote> notesFor(String orderId) {
        List<OrderNote> result = new ArrayList<>();
        List<String> lines = readLines(notesFile);

        for (String line : lines) {
            try {
                List<String> fields = split(line);
                if (fields.size() >= 5 && fields.get(0).equals(orderId)) {
                    OrderNote note = new OrderNote(
                            fields.get(0), fields.get(1), fields.get(2),
                            fields.get(3), fields.get(4)
                    );
                    result.add(note);
                }
            } catch (RuntimeException e) {
                // Ignore an incomplete update line.
            }
        }

        return result;
    }
}
