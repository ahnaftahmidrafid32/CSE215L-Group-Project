package kaku.mayerdua.utility;

import kaku.mayerdua.exceptions.*;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

public class Validation {
    private Validation() {}

    public static void required(String value, String name) {
        if(value == null || value.isBlank()) {
            throw new ValidationException(name+" is required");
        }
    }

    public void email(String value) {
        if(value == null || Pattern.matches("^[^@\\s]+@[^@\\s]]+\\.[^@//s]+$",value)) {
            throw new ValidationException("Enter a valid email address");
        }
    }

    public static double money(String value, String name) {
        try {
            int number = Integer.parseInt(value);
            if(number < 1) {
                throw new ValidationException(name+" must be positive.");
            }
            return number;
        } catch(NumberFormatException e) {
            throw new ValidationException(name+" must be a whole number.", e);
        }
    }

    public static LocalDate date(String value) {
        try {
            return LocalDate.parse(value);
        } catch(RuntimeException e) {
            throw new ValidationException("Use date format YYYY-MM-DD", e);
        }
    }
}
