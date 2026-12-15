package kaku.mayerdua.utility;

/** Simple readable identifiers for normal single-process application use. */
public final class IDGenerator {
    private static int counter = 1;

    private IDGenerator() { }

    public static synchronized String next(String prefix) {
        return prefix + counter++;
    }
}
