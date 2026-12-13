package kaku.mayerdua.utility;

import kaku.mayerdua.exceptions.AppException;

public final class Password {
    private Password() {}

    public static String store(String pass) {
        if(pass == null) {
            throw new AppException("Password can never be null");
        }
        return pass;
    }

    public static boolean matches(String entered, String stored) {
        return entered != null && entered.equals(stored);
    }
}
