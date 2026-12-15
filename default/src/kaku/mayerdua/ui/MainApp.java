package kaku.mayerdua.ui;

import kaku.mayerdua.enums.*;
import kaku.mayerdua.exceptions.*;
import kaku.mayerdua.models.*;
import kaku.mayerdua.services.*;
import kaku.mayerdua.utility.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.*;

public class MainApp {
    private final AppService service = new AppService();
    private final OrderWorkFlowService orderWorkflow = new OrderWorkFlowService(service.files());
    private DefaultListModel<CustomerOrder> customerOrderModel;
    private JList<CustomerOrder> customerOrderList;
    private JTextArea customerOrderDetails;
    private JFrame frame;
    private JPanel cards;
    private JPanel screen;
    private int screenNumber = 0;
    private User current;
    private JLabel status;
    private final ArrayList<EventSelector> eventSelectors = new ArrayList<>();

    /** Keeps each event dropdown connected to the latest saved event records. */
    private static class EventSelector<Event> {
        private final JComboBox<Event> combo;
        private final JLabel emptyMessage;

        private EventSelector(JComboBox<Event> combo, JLabel emptyMessage) {
            this.combo = combo;
            this.emptyMessage = emptyMessage;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().showLogin());
    }

    private void setupFrame(String title, int width, int height) {
        if (frame == null) {
            frame = new JFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // CardLayout keeps every screen inside this one JFrame.
            cards = new JPanel(new CardLayout());
            cards.setBackground(Color.WHITE);
            frame.setContentPane(cards);
        }

        frame.setTitle(title);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);

        // Each screen is a JPanel. setBounds() follows the method shown in class.
        screen = new JPanel(null);
        screen.setBackground(Color.WHITE);

        String cardName = "screen" + screenNumber;
        screenNumber++;
        cards.add(screen, cardName);
        ((CardLayout) cards.getLayout()).show(cards, cardName);
    }

    private JPanel panel() {
        JPanel p = new JPanel(null);
        p.setBackground(Color.WHITE);
        return p;
    }

    private JLabel label(String text, int x, int y, int w, int h) {
        JLabel value = new JLabel(text);
        value.setBounds(x, y, w, h);
        return value;
    }

    private JTextField field(int x, int y, int w) {
        JTextField value = new JTextField();
        value.setBounds(x, y, w, 28);
        return value;
    }

    private JPasswordField passwordField(int x, int y, int w) {
        JPasswordField value = new JPasswordField();
        value.setBounds(x, y, w, 28);
        return value;
    }

    private void addField(JPanel panel, String caption, JTextField value, int x, int y, int w) {
        panel.add(label(caption, x, y, w, 22));
        value.setBounds(x, y + 22, w, 28);
        panel.add(value);
    }

    private JButton button(String text, int x, int y, int w, int h, Runnable action) {
        JButton value = new JButton(text);
        value.setBounds(x, y, w, h);
        value.addActionListener(new ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                runSafely(action);
            }
        });
        return value;
    }


private JPanel customerOrdersPanel() {
        JPanel p = panel();
        p.add(label("Customer order management", 15, 12, 300, 25));
        customerOrderModel = new DefaultListModel<>();
        customerOrderList = new JList<>(customerOrderModel);
        JScrollPane orderScroll = new JScrollPane(customerOrderList);
        orderScroll.setBounds(15, 45, 385, 365);
        p.add(orderScroll);

        customerOrderDetails = new JTextArea();
        customerOrderDetails.setEditable(false);
        customerOrderDetails.setLineWrap(true);
        customerOrderDetails.setWrapStyleWord(true);
        JScrollPane detailsScroll = new JScrollPane(customerOrderDetails);
        detailsScroll.setBounds(415, 45, 405, 185);
        p.add(detailsScroll);

        customerOrderList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                showCustomerOrderDetails(customerOrderList.getSelectedValue());
        });

        JTextField note = field(415, 262, 405);
        if (current.getRole() != Role.CUSTOMER) {
            addField(p, "Administrative / progress note", note, 415, 240, 405);
        }

        if (current.getRole() == Role.CUSTOMER) {
            p.add(label("Submit a new order", 415, 300, 250, 22));
            JComboBox<Event> event = new JComboBox<>();
            event.setBounds(415, 325, 405, 27);
            p.add(event);
            JLabel eventHint = label("Select one of your events", 415, 352, 405, 12);
            eventHint.setForeground(Color.DARK_GRAY);
            p.add(eventHint);
            refreshEvents(event, eventHint);

            JTextField title = field(415, 390, 195);
            JTextField requested = field(625, 390, 195);
            addField(p, "Order title", title, 415, 365, 195);
            addField(p, "Requested service", requested, 625, 365, 195);
            JTextField date = field(415, 445, 195);
            JTextField budget = field(625, 445, 195);
            addField(p, "Preferred date (YYYY-MM-DD)", date, 415, 420, 195);
            addField(p, "Estimated budget (BDT)", budget, 625, 420, 195);
            JTextArea description = new JTextArea();
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            JScrollPane descriptionScroll = new JScrollPane(description);
            descriptionScroll.setBounds(15, 435, 385, 55);
            p.add(descriptionScroll);
            p.add(label("Order requirements / description", 15, 412, 300, 20));
            p.add(button("Submit order", 665, 475, 155, 30, () -> {
                Event selected = (Event) event.getSelectedItem();
                if (selected == null)
                    throw new ValidationException("Create an event before submitting an order.");
                orderWorkflow.submitOrder(current, selected.getId(), title.getText(), requested.getText(),
                        description.getText(), date.getText(), Validation.money(budget.getText(), "Estimated budget"));
                title.setText("");
                requested.setText("");
                description.setText("");
                date.setText("");
                budget.setText("");
                refreshCustomerOrders();
                status.setText("Order submitted. It is waiting for administrator approval.");
            }));
        } else {
            JComboBox<OrderStatus> workStatus = new JComboBox<>(new OrderStatus[] {
                    OrderStatus.IN_PROGRESS, OrderStatus.ON_HOLD, OrderStatus.COMPLETED });
            workStatus.setBounds(415, 355, 190, 28);
            p.add(label("Update work status", 415, 330, 200, 22));
            p.add(workStatus);
            p.add(button("Update status", 620, 355, 200, 30, () -> {
                CustomerOrder selected = selectedCustomerOrder();
                orderWorkflow.updateWorkStatus(current, selected.getId(),
                        (OrderStatus) workStatus.getSelectedItem(), note.getText());
                note.setText("");
                refreshCustomerOrders();
                selectCustomerOrder(selected.getId());
            }));
            p.add(button("Add progress note", 620, 295, 200, 30, () -> {
                CustomerOrder selected = selectedCustomerOrder();
                orderWorkflow.addProgressNote(current, selected.getId(), note.getText());
                note.setText("");
                showCustomerOrderDetails(selected);
            }));

            if (current.getRole() == Role.ADMIN) {
                p.add(button("Accept order", 415, 410, 125, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.approveOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(button("Reject order", 550, 410, 125, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.rejectOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(button("Issue order", 685, 410, 135, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.issueOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(label("Accept first, then issue. Issued orders become visible to organizers and providers.",
                        415, 455, 405, 35));
            } else {
                p.add(label("Only administrator-approved and issued orders appear here.", 415, 410, 405, 35));
            }
        }
        refreshCustomerOrders();
        return p;
    }

private CustomerOrder selectedCustomerOrder() {
        CustomerOrder selected = customerOrderList == null ? null : customerOrderList.getSelectedValue();
        if (selected == null)
            throw new ValidationException("Select a customer order first.");
        return selected;
    }

    private void refreshCustomerOrders() {
        if (customerOrderModel == null || current == null)
            return;
        refresh(customerOrderModel, orderWorkflow.visibleOrders(current));
        if (customerOrderList != null && customerOrderList.getSelectedValue() == null) {
            customerOrderDetails.setText("Select an order to see its details and progress history.");
        }
    }

    private void selectCustomerOrder(String id) {
        if (customerOrderList == null)
            return;
        for (int i = 0; i < customerOrderModel.size(); i++) {
            if (customerOrderModel.get(i).getId().equals(id)) {
                customerOrderList.setSelectedIndex(i);
                return;
            }
        }
    }

    private void showCustomerOrderDetails(CustomerOrder order) {
        if (customerOrderDetails == null)
            return;
        if (order == null) {
            customerOrderDetails.setText("Select an order to see its details and progress history.");
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append("Order ID: ").append(order.getId()).append('\n');
        for (User customer : service.files().users()) {
            if (customer.getId().equals(order.getCustomerId())) {
                text.append("Customer: ").append(customer.getName()).append(" | ")
                        .append(customer.getEmail()).append('\n');
                break;
            }
        }
        text.append("Title: ").append(order.getTitle()).append('\n');
        text.append("Requested service: ").append(order.getRequestedService()).append('\n');
        text.append("Event ID: ").append(order.getEventId()).append('\n');
        for (Event event : service.files().events()) {
            if (event.getId().equals(order.getEventId())) {
                text.append("Event: ").append(event.getTitle()).append(" | ")
                        .append(event.getCategory()).append(" | ").append(event.getDate())
                        .append(" | ").append(event.getLocation()).append('\n');
                break;
            }
        }
        text.append("Preferred date: ").append(order.getPreferredDate()).append('\n');
        text.append("Estimated budget: BDT ").append(String.format("%.2f", order.getEstimatedBudget())).append('\n');
        text.append("Status: ").append(order.getStatus()).append("\n\n");
        text.append("Customer requirements:\n").append(order.getDescription()).append("\n\n");
        text.append("Progress history:\n");
        for (OrderNote update : orderWorkflow.notesFor(current, order.getId())) {
            text.append("- ").append(update).append('\n');
        }
        customerOrderDetails.setText(text.toString());
        customerOrderDetails.setCaretPosition(0);
    }

    private JPanel guestsPanel() {
        JPanel p = panel();
        p.add(label("Guests and invitations", 15, 12, 250, 25));

        DefaultListModel<Guest> model = new DefaultListModel<>();
        refresh(model, service.files().guests());
        JScrollPane guestScroll = new JScrollPane(new JList<>(model));
        guestScroll.setBounds(15, 45, 420, 330);
        p.add(guestScroll);

        // Keep the event label, combo box, and empty-state message on separate rows.
        p.add(label("Select event", 480, 25, 280, 22));
        JComboBox<Event> event = new JComboBox<>();
        event.setBounds(480, 50, 280, 28);
        p.add(event);
        JLabel empty = label("", 480, 82, 280, 22);
        empty.setForeground(Color.DARK_GRAY);
        p.add(empty);
        refreshEvents(event, empty);

        JTextField name = field(480, 147, 280);
        JTextField email = field(480, 207, 280);
        addField(p, "Guest name", name, 480, 125, 280);
        addField(p, "Guest email", email, 480, 185, 280);

        p.add(button("Refresh events", 480, 250, 140, 32,
                () -> refreshEvents(event, empty)));
        p.add(button("Add guest", 630, 250, 130, 32, () -> {
            Event selected = selectedEvent(event);
            Validation.required(name.getText(), "Guest name");
            service.files().saveGuest(new Guest(IdGenerator.next("GST"), selected.getId(),
                    name.getText(), email.getText(), "SENT", "PENDING", false));
            refresh(model, service.files().guests());
        }));
        return p;
    }

    private JPanel budgetPanel() {
        JPanel p = panel();
        p.add(label("Budget and expenses", 15, 12, 250, 25));

        // Event selector and its empty-state message have their own rows.
        p.add(label("Select event", 15, 45, 400, 22));
        JComboBox<Event> event = new JComboBox<>();
        event.setBounds(15, 70, 400, 28);
        p.add(event);
        JLabel empty = label("", 15, 102, 400, 22);
        empty.setForeground(Color.DARK_GRAY);
        p.add(empty);
        refreshEvents(event, empty);

        DefaultListModel<Expense> model = new DefaultListModel<>();
        refresh(model, service.files().expenses());
        JScrollPane expenseScroll = new JScrollPane(new JList<>(model));
        expenseScroll.setBounds(15, 135, 400, 230);
        p.add(expenseScroll);

        JTextField category = field(470, 80, 280);
        JTextField description = field(470, 140, 280);
        JTextField amount = field(470, 200, 280);
        addField(p, "Budget category", category, 470, 58, 280);
        addField(p, "Description", description, 470, 118, 280);
        addField(p, "Amount", amount, 470, 178, 280);

        JLabel total = label("", 470, 295, 330, 30);
        p.add(total);

        p.add(button("Refresh events", 15, 380, 140, 32,
                () -> refreshEvents(event, empty)));
        p.add(button("Add expense", 470, 250, 140, 32, () -> {
            Event selected = selectedEvent(event);
            service.files().saveExpense(new Expense(IdGenerator.next("EXP"), selected.getId(),
                    category.getText(), description.getText(),
                    Validation.money(amount.getText(), "Amount")));
            refresh(model, service.files().expenses());
            total.setText(String.format("Total: $%.2f / Budget: $%.2f",
                    service.totalExpenses(selected.getId()), selected.getBudget()));
        }));
        p.add(button("Refresh summary", 625, 250, 140, 32, () -> {
            Event selected = selectedEvent(event);
            total.setText(String.format("Total: $%.2f / Budget: $%.2f",
                    service.totalExpenses(selected.getId()), selected.getBudget()));
        }));
        return p;
    }

















    private JPanel customerOrdersPanel() {
        JPanel p = panel();
        p.add(label("Customer order management", 15, 12, 300, 25));
        customerOrderModel = new DefaultListModel<>();
        customerOrderList = new JList<>(customerOrderModel);
        JScrollPane orderScroll = new JScrollPane(customerOrderList);
        orderScroll.setBounds(15, 45, 385, 365);
        p.add(orderScroll);

        customerOrderDetails = new JTextArea();
        customerOrderDetails.setEditable(false);
        customerOrderDetails.setLineWrap(true);
        customerOrderDetails.setWrapStyleWord(true);
        JScrollPane detailsScroll = new JScrollPane(customerOrderDetails);
        detailsScroll.setBounds(415, 45, 405, 185);
        p.add(detailsScroll);

        customerOrderList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                showCustomerOrderDetails(customerOrderList.getSelectedValue());
        });

        JTextField note = field(415, 262, 405);
        if (current.getRole() != Role.CUSTOMER) {
            addField(p, "Administrative / progress note", note, 415, 240, 405);
        }

        if (current.getRole() == Role.CUSTOMER) {
            p.add(label("Submit a new order", 415, 300, 250, 22));
            JComboBox<Event> event = new JComboBox<>();
            event.setBounds(415, 325, 405, 27);
            p.add(event);
            JLabel eventHint = label("Select one of your events", 415, 352, 405, 12);
            eventHint.setForeground(Color.DARK_GRAY);
            p.add(eventHint);
            refreshEvents(event, eventHint);

            JTextField title = field(415, 390, 195);
            JTextField requested = field(625, 390, 195);
            addField(p, "Order title", title, 415, 365, 195);
            addField(p, "Requested service", requested, 625, 365, 195);
            JTextField date = field(415, 445, 195);
            JTextField budget = field(625, 445, 195);
            addField(p, "Preferred date (YYYY-MM-DD)", date, 415, 420, 195);
            addField(p, "Estimated budget (BDT)", budget, 625, 420, 195);
            JTextArea description = new JTextArea();
            description.setLineWrap(true);
            description.setWrapStyleWord(true);
            JScrollPane descriptionScroll = new JScrollPane(description);
            descriptionScroll.setBounds(15, 435, 385, 55);
            p.add(descriptionScroll);
            p.add(label("Order requirements / description", 15, 412, 300, 20));
            p.add(button("Submit order", 665, 475, 155, 30, () -> {
                Event selected = (Event) event.getSelectedItem();
                if (selected == null)
                    throw new ValidationException("Create an event before submitting an order.");
                orderWorkflow.submitOrder(current, selected.getId(), title.getText(), requested.getText(),
                        description.getText(), date.getText(), Validation.money(budget.getText(), "Estimated budget"));
                title.setText("");
                requested.setText("");
                description.setText("");
                date.setText("");
                budget.setText("");
                refreshCustomerOrders();
                status.setText("Order submitted. It is waiting for administrator approval.");
            }));
        } else {
            JComboBox<OrderStatus> workStatus = new JComboBox<>(new OrderStatus[] {
                    OrderStatus.IN_PROGRESS, OrderStatus.ON_HOLD, OrderStatus.COMPLETED });
            workStatus.setBounds(415, 355, 190, 28);
            p.add(label("Update work status", 415, 330, 200, 22));
            p.add(workStatus);
            p.add(button("Update status", 620, 355, 200, 30, () -> {
                CustomerOrder selected = selectedCustomerOrder();
                orderWorkflow.updateWorkStatus(current, selected.getId(),
                        (OrderStatus) workStatus.getSelectedItem(), note.getText());
                note.setText("");
                refreshCustomerOrders();
                selectCustomerOrder(selected.getId());
            }));
            p.add(button("Add progress note", 620, 295, 200, 30, () -> {
                CustomerOrder selected = selectedCustomerOrder();
                orderWorkflow.addProgressNote(current, selected.getId(), note.getText());
                note.setText("");
                showCustomerOrderDetails(selected);
            }));

            if (current.getRole() == Role.ADMIN) {
                p.add(button("Accept order", 415, 410, 125, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.approveOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(button("Reject order", 550, 410, 125, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.rejectOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(button("Issue order", 685, 410, 135, 32, () -> {
                    CustomerOrder selected = selectedCustomerOrder();
                    orderWorkflow.issueOrder(current, selected.getId(), note.getText());
                    note.setText("");
                    refreshCustomerOrders();
                    selectCustomerOrder(selected.getId());
                }));
                p.add(label("Accept first, then issue. Issued orders become visible to organizers and providers.",
                        415, 455, 405, 35));
            } else {
                p.add(label("Only administrator-approved and issued orders appear here.", 415, 410, 405, 35));
            }
        }
        refreshCustomerOrders();
        return p;
    }

    private JPanel adminPanel() {
        JPanel p = panel();
        p.add(label("Admin-only user and role management", 15, 12, 350, 25));
        DefaultListModel<User> model = new DefaultListModel<>();
        refresh(model, service.files().users());
        JList<User> users = new JList<>(model);
        p.add(new JScrollPane(users) {
            {
                setBounds(15, 45, 430, 330);
            }
        });
        JTextField addName = field(490, 70, 270), addEmail = field(490, 130, 270);
        JPasswordField addPassword = passwordField(490, 190, 270);
        addField(p, "New user name", addName, 490, 48, 270);
        addField(p, "New user email", addEmail, 490, 108, 270);
        addField(p, "New user password", addPassword, 490, 168, 270);
        p.add(label("New user role", 490, 228, 120, 22));
        JComboBox<Role> addRole = new JComboBox<>(Role.values());
        addRole.setBounds(490, 250, 270, 28);
        p.add(addRole);
        p.add(button("Add user", 490, 290, 130, 32, () -> {
            service.registerByAdmin((Admin) current, addName.getText(), addEmail.getText(),
                    new String(addPassword.getPassword()), (Role) addRole.getSelectedItem());
            refresh(model, service.files().users());
            addName.setText("");
            addEmail.setText("");
            addPassword.setText("");
            status.setText("User added successfully.");
        }));
        JTextField updateName = field(490, 370, 270);
        addField(p, "Replacement full name", updateName, 490, 348, 270);
        p.add(label("Updated role", 490, 408, 120, 22));
        JComboBox<Role> updateRole = new JComboBox<>(Role.values());
        updateRole.setBounds(490, 430, 270, 28);
        p.add(updateRole);
        p.add(button("Update selected user", 490, 470, 180, 32, () -> {
            User target = users.getSelectedValue();
            if (target == null)
                throw new ValidationException("Select a user first.");
            service.updateUserByAdmin((Admin) current, target.getId(),
                    updateName.getText().isBlank() ? target.getName() : updateName.getText(),
                    (Role) updateRole.getSelectedItem());
            refresh(model, service.files().users());
        }));
        return p;
    }

    private enum ChartType {
        PIE, BAR, LINE
    }

    private static class ChartPanel extends JPanel {
        private final String title;
        private final Map<String, Number> values;
        private final ChartType type;

        ChartPanel(String t, Map<String, Number> v, ChartType c) {
            title = t;
            values = new LinkedHashMap<>(v);
            type = c;
            setBackground(Color.WHITE);
            setBounds(c == ChartType.PIE ? 15 : c == ChartType.BAR ? 285 : 555, 75, 255, 190);
        }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setColor(Color.BLACK);
            g.drawString(title, 8, 18);
            int left = 28, bottom = 160, width = 205, height = 110;
            if (values.isEmpty()) {
                g.drawString("No data", 90, 90);
                return;
            }
            if (type == ChartType.PIE) {
                int total = values.values().stream().mapToInt(Number::intValue).sum(), angle = 0, i = 0;
                int[] colors = { Color.GRAY.getRGB(), Color.DARK_GRAY.getRGB(), Color.LIGHT_GRAY.getRGB(),
                        Color.BLACK.getRGB() };
                for (Map.Entry<String, Number> e : values.entrySet()) {
                    int extent = total == 0 ? 0 : (int) Math.round(360.0 * e.getValue().intValue() / total);
                    g.setColor(new Color(colors[i++ % colors.length]));
                    g.fill(new Arc2D.Double(45, 42, 105, 105, angle, extent, Arc2D.PIE));
                    g.setColor(Color.BLACK);
                    g.drawString(e.getKey() + ": " + e.getValue(), 155, 55 + i * 20);
                    angle += extent;
                }
                return;
            }
            g.setColor(Color.BLACK);
            g.drawLine(left, 35, left, bottom);
            g.drawLine(left, bottom, left + width, bottom);
            int max = Math.max(1, values.values().stream().mapToInt(Number::intValue).max().orElse(1)), index = 0,
                    count = values.size();
            for (Map.Entry<String, Number> e : values.entrySet()) {
                int x = left + index * width / Math.max(1, count), y = bottom - e.getValue().intValue() * height / max;
                if (type == ChartType.BAR) {
                    g.setColor(Color.GRAY);
                    g.fillRect(x + 5, y, Math.max(10, width / Math.max(1, count) - 8), bottom - y);
                } else {
                    g.setColor(Color.BLACK);
                    if (index > 0) {
                        Map.Entry<String, Number> previous = new ArrayList<>(values.entrySet()).get(index - 1);
                        int px = left + (index - 1) * width / Math.max(1, count),
                                py = bottom - previous.getValue().intValue() * height / max;
                        g.drawLine(px, py, x, y);
                    }
                    g.fillOval(x - 3, y - 3, 6, 6);
                }
                String s = e.getKey().length() > 8 ? e.getKey().substring(0, 8) : e.getKey();
                g.drawString(s, x - 4, bottom + 15);
                index++;
            }
        }
    }

    private <T> void refresh(DefaultListModel<T> model, List<T> values) {
        model.clear();
        for (T value : values)
            model.addElement(value);
    }

private <Event> JPanel tasksPanel() {
        JPanel p = panel();
        p.add(label("Tasks and event-day schedule", 15, 12, 300, 25));
        JComboBox<Event> event = new JComboBox<>();
        JLabel empty = label("", 15, 35, 400, 22);
        p.add(empty);
        refreshEvent(event, empty);
        p.add(event);
        DefaultListModel<Task> tasks = new DefaultListModel<>();
        refresh(tasks, service.files().tasks());
        DefaultListModel<ScheduleItem> schedules = new DefaultListModel<>();
        refresh(schedules, service.files().schedules());
        p.add(new JScrollPane(new JList<>(tasks)) {
            {
                setBounds(15, 105, 400, 150);
            }
        });
        p.add(new JScrollPane(new JList<>(schedules)) {
            {
                setBounds(15, 280, 400, 100);
            }
        });
        JTextField name = field(470, 80, 280), person = field(470, 140, 280), deadline = field(470, 200, 280);
        addField(p, "Task / activity name", name, 470, 58, 280);
        addField(p, "Person / start time", person, 470, 118, 280);
        addField(p, "Deadline / end time", deadline, 470, 178, 280);
        p.add(button("Refresh events", 15, 400, 140, 32, () -> refreshEvents(event, empty)));
        p.add(button("Add task", 470, 250, 130, 32, () -> {
            Event e = selectedEvent(event);
            service.files().saveTask(new Task(IdGenerator.next("TSK"), e.getId(), name.getText(), person.getText(),
                    deadline.getText(), TaskStatus.PENDING.name()));
            refresh(tasks, service.files().tasks());
        }));
        p.add(button("Add schedule", 615, 250, 135, 32, () -> {
            Event e = selectedEvent(event);
            service.files().saveSchedule(new ScheduleItem(IdGenerator.next("SCH"), e.getId(), name.getText(),
                    person.getText(), deadline.getText()));
            refresh(schedules, service.files().schedules());
        }));
        return p;
    }
}
