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
  public List<Task> tasks(){
        List<Task> out = new ArrayList<>();
        for(String line: read("tasks.txt"))
            try{
                List<String> f = fields(line);
                if(enough(f, 6)) out.add(new Task(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4), f.get(5)));
            }
        catch (RuntimeException ignored){}
        return out;
}
public void saveTask(Task t){
    append("tasks.txt", String.join("|", encode(t.getId()), encode(t.getEventId()), encode(t.getTitle()), encode(t.getAssignee()), encode(t.getDeadline()), encode(t.getStatus())));
}

    public List<ScheduleItem> schedules() {
        List<ScheduleItem> out = new ArrayList<>();
        for (String line : read("schedules.txt"))
            try {
                List<String> f = fields(line);
                if (enough(f, 5))
                    out.add(new ScheduleItem(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4)));
            } catch (RuntimeException ignored) {
            }
        return out;
}
    public void saveSchedule(ScheduleItem s) {
        append("schedules.txt", String.join("|", encode(s.getId()), encode(s.getEventId()), encode(s.getName()), encode(s.getStart()), encode(s.getEnd())));
    }

    public void updateBooking(Booking target) {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings()) {
            Booking chosen = b.getId().equals(target.getId()) ? target : b;
            lines.add(String.join("|", encode(chosen.getId()), encode(chosen.getEventId()), encode(chosen.getServiceId()), encode(chosen.getCustomerId()), encode(chosen.getDate()), chosen.getStatus().name()));
        }
        rewriteFile("bookings.txt", lines);
    }
    public void replaceUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users)
            lines.add(String.join("|", encode(u.getId()), encode(u.getName()), encode(u.getEmail()), encode(u.getPassword()), u.getRole().name(), encode(u.getOrganizationId())));
        rewriteFile("users.txt", lines);
    }

    public void deleteEvent(String id) {
        List<String> lines = new ArrayList<>();
        for (Event e : events())
            if (!e.getId().equals(id))
                lines.add(String.join("|", encode(e.getId()), encode(e.getTitle()), e.getCategory().name(), encode(e.getDate()), encode(e.getTime()), encode(e.getLocation()), "" + e.getGuestCount(), "" + e.getBudget(), encode(e.getStatus()), encode(e.getOwnerId())));
        rewriteFile("events.txt", lines);
    }

    public void seed() {
        if (users().isEmpty()) {
            saveUser(new Admin("USRADMIN", "System Admin", "admin@mayerdua.com", Password.store("Admin@123")));
            saveUser(new ServiceProvider("USRPROV", "Mayer Dua Services", "provider@mayerdua.com", Password.store("Provider@123")));
        }
        if (services().isEmpty())
            saveService(new EventService("SRVDEMO", "Classic Decoration", "Decoration", "USRPROV", "Elegant venue styling", 750, true));
    }

    private boolean enough(List<String> fields, int count) {
        return fields != null && fields.size() >= count;
    }

    private boolean enough(List<String> fields, int count) {
        return fields.size() >= count;
    }

    public List<User> users() {
        List<User> out = new ArrayList<>();
        for (String line : read("users.txt"))
            try {
                List<String> f = fields(line);
                if (!enough(f, 6))
                    continue;
                Role role = Role.valueOf(f.get(4));
                User user;

               
                if (role == Role.ADMIN) {
                    user = new Admin(f.get(0), f.get(1), f.get(2), f.get(3));
                } else if (role == Role.CUSTOMER) {
                    user = new Customer(f.get(0), f.get(1), f.get(2), f.get(3));
                } else if (role == Role.EVENT_ORGANIZER) {
                    user = new Organizer(f.get(0), f.get(1), f.get(2), f.get(3));
                } else {
                    user = new ServiceProvider(f.get(0), f.get(1), f.get(2), f.get(3));
                }

                user.setOrganizationId(f.get(5));
                out.add(user);
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveUser(User u) {
        append("users.txt", String.join("|", encode(u.getId()), encode(u.getName()),
                encode(u.getEmail()), encode(u.getPassword()), u.getRole().name(), encode(u.getOrganizationId())));
    }

    public List<Organization> organizations() {
        List<Organization> out = new ArrayList<>();
        for (String line : read("organizations.txt"))
            try {
                List<String> f = fields(line);
                if (enough(f, 4))
                    out.add(new Organization(f.get(0), f.get(1), f.get(2), f.get(3)));
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveOrganization(Organization o) {
        append("organizations.txt", String.join("|", encode(o.getId()), encode(o.getName()), "", ""));
    }

    public List<Event> events() {
        List<Event> out = new ArrayList<>();
        for (String line : read("events.txt"))
            try {
                List<String> f = fields(line);
                if (!enough(f, 10))
                    continue;
                String[] a = f.toArray(new String[0]);
                EventCategory category = EventCategory.valueOf(a[2]);

               
                if (category == EventCategory.WEDDING) {
                    event = new WeddingEvent(a[0], a[1], a[3], a[4], a[5],
                            Integer.parseInt(a[6]), Double.parseDouble(a[7]), a[8], a[9]);
                } else if (category == EventCategory.BIRTHDAY) {
                    event = new BirthdayEvent(a[0], a[1], a[3], a[4], a[5],
                            Integer.parseInt(a[6]), Double.parseDouble(a[7]), a[8], a[9]);
                } else {
                    event = new CorporateEvent(a[0], a[1], a[3], a[4], a[5],
                            Integer.parseInt(a[6]), Double.parseDouble(a[7]), a[8], a[9]);
                }

                out.add(event);
            } catch (RuntimeException ignored) {
            }
        return out;
    }

    public void saveEvent(Event e) {
        append("events.txt",
                String.join("|", encode(e.getId()), encode(e.getTitle()), e.getCategory().name(), encode(e.getDate()),
                        encode(e.getTime()), encode(e.getLocation()), "" + e.getGuestCount(), "" + e.getBudget(),
                        encode(e.getStatus()), encode(e.getOwnerId())));
    }

    public List<EventService> services() {
        List<EventService> out = new ArrayList<>();
        for (String line : read("services.txt"))
            try {
                List<String> f = fields(line);
                if (enough(f, 7))
                    out.add(new EventService(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4),
                            Double.parseDouble(f.get(5)), Boolean.parseBoolean(f.get(6))));
            } catch (RuntimeException ignored) {
            }
        return out;
    }
}
