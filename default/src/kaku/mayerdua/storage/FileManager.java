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



}
