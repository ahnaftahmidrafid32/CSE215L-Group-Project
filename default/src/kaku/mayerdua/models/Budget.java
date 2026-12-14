package kaku.mayerdua.models;
import java.util.*;

public class Budget {
    private double limit;
    private final List<Expense> expenses = new ArrayList<>();

    public Budget(double limit) {
        this.limit = limit;
    }

    public void addExpense(Expense e) {
        expenses.add(e);
    }

    public double totalExpenses() {
        double t = 0;
        for (Expense e : expenses)
            t += e.getAmount();
        return t;
    }

    public double remaining() {
        return limit - totalExpenses();
    }

    public List<Expense> getExpenses() {
        return expenses;
    }
}
