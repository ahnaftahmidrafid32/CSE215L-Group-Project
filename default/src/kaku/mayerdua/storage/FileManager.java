package kaku.mayerdua.storage;

import kaku.mayerdua.enums.*;
import kaku.mayerdua.exceptions.StorageException;
import kaku.mayerdua.models.*;
import kaku.mayerdua.utility.Password;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.*;
import java.util.*;

public class FileManager {
    private final File dir;

    public FileManager() {
        this(defaultDataDirectory().toPath());
    }

    private static File defaultDataDirectory() {
        String customFolder = System.getProperty("mayerdua.data.dir");
        if (customFolder != null && !customFolder.isBlank()) {
            return new File(customFolder).getAbsoluteFile();
        }

        File workingDirectory = new File(System.getProperty("user.dir")).getAbsoluteFile();
        File projectRoot = findProjectRoot(workingDirectory);
        if (projectRoot != null) {
            return new File(projectRoot, "data");
        }

        try {
            File applicationLocation = new File(
                    FileManager.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (applicationLocation.isFile()) {
                applicationLocation = applicationLocation.getParentFile();
            }
            projectRoot = findProjectRoot(applicationLocation);
            if (projectRoot != null) {
                return new File(projectRoot, "data");
            }
            if (applicationLocation != null) {
                return new File(applicationLocation, "data");
            }
        } catch (Exception ignored) {
            // Fall back to the working directory if the launch location is unavailable.
        }

        return new File(workingDirectory, "data");
    }

    private static File findProjectRoot(File start) {
        File current = start;
        while (current != null) {
            if (new File(current, "pom.xml").isFile()
                    && new File(current, "src/main").isDirectory()) {
                return current;
            }
            current = current.getParentFile();
        }
        return null;
    }

    /**
     * Returns the exact folder where this application reads and writes TXT files.
     */
    public String getDataDirectory() {
        return dir.getAbsolutePath();
    }

    public FileManager(java.nio.file.Path folderPath) {
        this.dir = folderPath.toFile();

        // File.mkdirs() creates the data folder if it does not already exist.
        if (!dir.exists() && !dir.mkdirs()) {
            throw new StorageException("Cannot create storage folder.");
        }
        if (!dir.isDirectory()) {
            throw new StorageException("The data path is not a folder.");
        }
    }

    private File file(String name) {
        return new File(dir, name);
    }

    private String encode(String value) {
        if (value == null)
            return "";
        return value.replace("\\", "\\\\").replace("|", "\\p")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    private List<String> fields(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean escaped = false;
        for (char c : line.toCharArray()) {
            if (escaped) {
                if (c == 'p')
                    field.append('|');
                else if (c == 'n')
                    field.append('\n');
                else if (c == 'r')
                    field.append('\r');
                else
                    field.append(c);
                escaped = false;
            } else if (c == '\\')
                escaped = true;
            else if (c == '|') {
                result.add(field.toString());
                field.setLength(0);
            } else
                field.append(c);
        }
        if (escaped)
            field.append('\\');
        result.add(field.toString());
        return result;
    }

    private List<String> read(String name) {
        List<String> records = new ArrayList<>();
        File dataFile = file(name);

        try {
            // Create an empty text file the first time it is needed.
            if (!dataFile.exists()) {
                dataFile.createNewFile();
            }

            // Read one line at a time, as demonstrated in the file-handling lesson.
            try (BufferedReader reader = new BufferedReader(new FileReader(dataFile, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    records.add(line);
                }
            }
        } catch (IOException e) {
            throw new StorageException("Cannot read " + name + ".");
        }

        return records;
    }

    private void rewriteFile(String name, List<String> lines) {
        // This beginner-friendly version rewrites the TXT file using PrintWriter.
        try (PrintWriter writer = new PrintWriter(new FileWriter(file(name), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.println(line);
            }

            if (writer.checkError()) {
                throw new StorageException("Cannot update " + name + ".");
            }
        } catch (IOException e) {
            throw new StorageException("Cannot update " + name + ".");
        }
    }

    private void append(String name, String record) {
        // The second FileWriter argument is true, so new records are appended.
        try (PrintWriter writer = new PrintWriter(new FileWriter(file(name), StandardCharsets.UTF_8, true))) {
            writer.println(record);

            if (writer.checkError()) {
                throw new StorageException("Cannot save " + name + ".");
            }
        } catch (IOException e) {
            throw new StorageException("Cannot save " + name + ".");
        }
    }

    public void saveService(EventService s) {
        append("services.txt", String.join("|", encode(s.getId()), encode(s.getName()), encode(s.getType()),
                encode(s.getProviderId()), "", "" + s.getPrice(), "" + s.isAvailable()));
    }

    public List<Booking> bookings() {
        return simpleBookings("bookings.txt");
    }

    private List<Booking> simpleBookings(String name) {
        List<Booking> out = new ArrayList<>();
        for (String line : read(name))
            try {
                List<String> f = fields(line);
                if (enough(f, 6))
                    out.add(new Booking(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4), f.get(5)));
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveBooking(Booking b) {
        append("bookings.txt", String.join("|", encode(b.getId()), encode(b.getEventId()), encode(b.getServiceId()),
                encode(b.getCustomerId()), encode(b.getDate()), b.getStatus().name()));
    }

    public List<Guest> guests() {
        List<Guest> out = new ArrayList<>();
        for (String line : read("guests.txt"))
            try {
                List<String> f = fields(line);
                if (enough(f, 7))
                    out.add(new Guest(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4), f.get(5),
                            Boolean.parseBoolean(f.get(6))));
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveGuest(Guest g) {
        append("guests.txt", String.join("|", encode(g.getId()), encode(g.getEventId()), encode(g.getName()),
                encode(g.getEmail()), "SENT", "PENDING", "false"));
    }

    public List<Expense> expenses() {
        List<Expense> out = new ArrayList<>();
        for (String line : read("expenses.txt"))
            try {
                List<String> f = fields(line);
                if (enough(f, 5))
                    out.add(new Expense(f.get(0), f.get(1), f.get(2), f.get(3), Double.parseDouble(f.get(4))));
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveExpense(Expense e) {
        append("expenses.txt", String.join("|", encode(e.getId()), encode(e.getEventId()), encode(e.getCategory()),
                encode(e.getDescription()), "" + e.getAmount()));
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
