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

    
}
