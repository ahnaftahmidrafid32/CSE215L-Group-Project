package kaku.mayerdua.services;

import kaku.mayerdua.models.*;
import kaku.mayerdua.storage.FileManager;

public class AppService {
    private final FileManager files;
    private final AuthorizationService authorize = new AuthorizationService();

    public AppService() {
        files = new FileManager();
        files.seed();
    }

    public FileManager files() { return files; }

    public AuthorizationService authorization() { return authorize; }

    public User login(String name, String email, String password) {
        return login("", email, password);
    }
}
