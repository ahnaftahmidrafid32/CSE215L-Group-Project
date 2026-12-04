package kaku.mayerdua.utility;

import java.util.UUID;

public class IDGenerator {
    private IDGenerator() {}

    public String nextID(String prefix) {
        return prefix+UUID.randomUUID().toString().substring(0,8).toUpperCase();
    }
}
