package kaku.mayerdua.storage;

import kaku.mayerdua.enums.*;
import kaku.mayerdua.exceptions.StorageException;
import kaku.mayerdua.models.*;
import kaku.mayerdua.utility.Password;
import java.io.*;
import java.nio.file.*;
import java.nio.*;
import java.util.*;

public class FileManager {
    private final File dir;

    public FileManager() {
        this(defaultDataDirectory().toPath());
    }


}
