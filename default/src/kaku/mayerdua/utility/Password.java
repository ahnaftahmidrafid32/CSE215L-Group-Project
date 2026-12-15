package kaku.mayerdua.utility;

import kaku.mayerdua.exceptions.AppException;

/**
 * Stores and checks passwords as plain text for this educational project.
 * This simple approach keeps the example easy for students to understand.
 */
public final class Password {
    private Password() { }

    public static String store(String password) {
        if (password == null) throw new AppException("Password cannot be null.");
        return password;
    }

    public static boolean matches(String entered, String stored) {
        return entered != null && entered.equals(stored);
    }
}
