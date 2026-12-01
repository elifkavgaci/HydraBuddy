package ui;

import model.DrinkGoal;
import model.DrinkRecord;
import model.Beverage;
import model.Coffee;
import model.Tea;
import model.Other;
import database.DatabaseManagerHome;

import java.awt.*;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;

public class HomePanel extends JPanel {
    private final String username;
    private final DatabaseManagerHome databaseManagerHome;
    private final ImageIcon backgroundImage = loadIcon("/hydrabuddyBackground.jpg");
    private final JLabel image = new JLabel("", SwingConstants.CENTER);
    private final JLabel beverageName = new JLabel("Water");
    private final JProgressBar progress = new JProgressBar();
    private final JLabel status = new JLabel(" ");
    private final JButton previous = new JButton("‹");
    private final JButton next = new JButton("›");
    private final JButton add = new RoundedButton("+", true);
    private final JButton addLimit = new RoundedButton("ADD NEW LIMIT", false);
    private final JButton calendar = new RoundedButton("VIEW CALENDAR", false);
    private final JLabel reached = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel avatar = new JLabel("", SwingConstants.CENTER);
    private final JLabel title = new JLabel("YOUR GOAL");
    private List<DrinkGoal> goals = new ArrayList<>();
    private int selected;
    private int waterStreak;
    private boolean busy;

    //Constructor
    public HomePanel(String username, DatabaseManagerHome databaseManagerHome) {
        super(new BorderLayout());
        this.username = username;
        this.databaseManagerHome = databaseManagerHome;
        //Adding the panels 
        add(createGoalPanel(), BorderLayout.NORTH);
        add(createCharacterPanel(), BorderLayout.CENTER);
        add(createActionsPanel(), BorderLayout.SOUTH);
        //Adding the listeners to the buttons
        previous.addActionListener(event -> select(-1));
        next.addActionListener(event -> select(1));
        add.addActionListener(event -> addDrink());
        addLimit.addActionListener(event -> createLimit());
        calendar.addActionListener(event -> openCalendar());
        updateButtons();
        refresh();
    }

    //The panel for 
    private JPanel createGoalPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints position = new GridBagConstraints();
        //Setting the features and the position of the title and adding it to the panel
        position.gridx = 0;
        position.gridy = 0;
        title.setFont(Theme.regular(24f));
        title.setForeground(Theme.TEXT_PRIMARY);
        panel.add(title, position);
        position.gridy = 1;
        position.fill = GridBagConstraints.HORIZONTAL;
        //The white rectangle background for the bar
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        progress.setPreferredSize(new Dimension(340, 28));
        progress.setStringPainted(true);
        progress.setForeground(new Color(38, 166, 224));
        progress.setBackground(Color.WHITE);
        progress.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3, true)); //So that the 3 pixel white frame is seen
        bar.add(progress);
        panel.add(bar, position);
        position.gridy = 2;
        panel.add(reached, position);
        return panel;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }

    private JPanel createCharacterPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints position = new GridBagConstraints();

        position.insets = new Insets(0, 8, 0, 8);
        previous.setText("❮");
        next.setText("❯");
        JButton[] arrows = {previous, next};
        for (JButton arrow : arrows) {
            arrow.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 46));
            arrow.setContentAreaFilled(false);
            arrow.setBorderPainted(false);
        }
        panel.add(previous, position);

        JPanel character = new JPanel(new BorderLayout());
        character.setOpaque(false);

        setAvatar(loadIcon("/avatar.png"));
        character.add(avatar, BorderLayout.CENTER);

        JPanel drink = new JPanel(new BorderLayout());
        drink.setOpaque(false);
        drink.add(image, BorderLayout.CENTER);
        beverageName.setHorizontalAlignment(SwingConstants.CENTER);
        drink.add(beverageName, BorderLayout.SOUTH);
        character.add(drink, BorderLayout.WEST);
        panel.add(character, position);
        panel.add(next, position);
        return panel;
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actions.setOpaque(false);

        actions.add(calendar);
        actions.add(add);
        actions.add(addLimit);

        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setForeground(Theme.TEXT_PRIMARY);

        panel.add(actions, BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);

        return panel;
    }

    public void setAvatar(ImageIcon icon) {
        avatar.setIcon(scaleIcon(icon, 275));
    }

    private static ImageIcon loadIcon(String path) {
        URL resource = HomePanel.class.getResource(path);
        if (resource == null) {
            return null;
        } else {
            return new ImageIcon(resource);
        }
    }

    private static ImageIcon scaleIcon(ImageIcon icon, int maxSize) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return null;
        }
        double scale = Math.min(1.0, (double) maxSize / Math.max(icon.getIconWidth(), icon.getIconHeight()));
        int width = Math.max(1, (int) (icon.getIconWidth() * scale));
        int height = Math.max(1, (int) (icon.getIconHeight() * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    private static class RoundedButton extends JButton {
        private final boolean round;
        private final ImageIcon bubbleImage = loadIcon("/bubble.png");

        RoundedButton(String text, boolean round) {
            super(text);
            this.round = round;
            setContentAreaFilled(false);
            setBorderPainted(false);

            if (round) {
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(92, 92));
            } else {
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                setForeground(Theme.TEXT_PRIMARY);
                setPreferredSize(new Dimension(146, 44));
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D paint = (Graphics2D) graphics.create();
            paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            if (round) {
                paint.drawImage(bubbleImage.getImage(), 0, 0, width, height, this);
            } else {
                if (getModel().isRollover()){ //If the mouse is on the button 
                    paint.setColor(new Color(220, 240, 255));
                } else {
                    paint.setColor(new Color(38, 166, 224));
                }
                paint.fillRoundRect(0, 0, width, height, height, height);
            }
            paint.dispose();
            super.paintComponent(graphics);
        }
    }

    public void refresh() {
        String name = "Water";
        if (!goals.isEmpty()) {
            name = goals.get(selected).getBeverage().getName();
        }
        loadDashboard(name, null, null);
    }

    private void select(int offset) {
        if (busy || goals.isEmpty()) {
            return;
        }
        int index = selected + offset;
        if (index < 0) {
            index = goals.size() - 1;
        } else if (index >= goals.size()) {
            index = 0;
        }
        loadDashboard(goals.get(index).getBeverage().getName(), null, null);
    }

    private void loadDashboard(String name, DrinkRecord record, DrinkGoal newLimit) {
        if (busy) {
            return;
        }
        busy = true;
        updateButtons();
        status.setText("Loading...");
        new DashboardWorker(name, record, newLimit).execute();
    }

    private void loadDashboard(String name, DrinkRecord record, DrinkGoal newLimit) {
        try {
            if (record != null) {
                databaseManagerHome.addDrinkRecord(username, record);
            } else if (newLimit != null) {
                databaseManagerHome.saveDrinkGoal(username, newLimit);
            }
            List<DrinkGoal> loadedGoals = databaseManagerHome.getDrinkGoals(username);
            int waterIndex = -1;
            int selectedIndex = -1;

            for (int i = 0; i < loadedGoals.size(); i++) {
                String beverageName = loadedGoals.get(i).getBeverage().getName();

                if (waterIndex == -1 && "Water".equals(beverageName)) {
                    waterIndex = i;
                }
                if (selectedIndex == -1 && name.equals(beverageName)) {
                    selectedIndex = i;
                }
            }
            if (waterIndex == -1) {
                System.err.println("No water goal found for this user.");
                return;
            }
            if (selectedIndex == -1) {
                selectedIndex = waterIndex;
            }
            LocalDate today = LocalDate.now();
            DrinkGoal waterGoal = loadedGoals.get(waterIndex);
            Beverage beverage = loadedGoals.get(selectedIndex).getBeverage();

            int total = databaseManagerHome.getDailyTotalMl(username, today, beverage);
            int streak = databaseManagerHome.getWaterStreak(username, today, waterGoal.getTargetMl());
            goals = loadedGoals;
            selected = selectedIndex;
            waterStreak = streak;
            render(total);
        } catch (SQLException exception) {
            exception.printStackTrace();
        } finally {
            updateButtons();
        }
    }

    private void render(int total) {
        DrinkGoal goal = goals.get(selected);
        if (goal.getIsLimit()) {
            title.setText("YOUR LIMIT");
            progress.setForeground(new Color(104, 42, 12));
        } else {
            title.setText("YOUR GOAL");
            progress.setForeground(new Color(38, 166, 224));
        }
        Beverage beverage = goal.getBeverage();
        beverageName.setText(beverage.getName());
        ImageIcon icon;
        if (beverage.getImg() == null || beverage.getImg().isBlank()) {
            icon = null;
        } else {
            icon = loadIcon("/" + beverage.getImg());
        }
        image.setIcon(scaleIcon(icon, 100));
        reached.setText(Math.round(total * 100.0 / goal.getTargetMl()) + "% reached");
        progress.setMaximum(goal.getTargetMl());
        progress.setValue(Math.min(total, goal.getTargetMl()));
        String progressText = total + " / " + goal.getTargetMl() + " mL";
        if (goal.getIsLimit()) {
            progressText += " limit";
        }
        progress.setString(progressText);
    }

    private void addDrink() {
        Integer amount = askAmount("Liquid amount (mL)");
        if (amount == null) {
            return;
        }
        Beverage beverage = goals.get(selected).getBeverage();
        DrinkRecord record = new DrinkRecord(beverage, amount, LocalDateTime.now());
        loadDashboard(beverage.getName(), record, null);
    }

    private void createLimit() {
        String option = (String) JOptionPane.showInputDialog(this, "Choose a beverage",
                "Daily limit", JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Coffee", "Tea", "Other"}, "Coffee");
        if (option == null) {
            return;
        }
        Beverage beverage;
        if ("Coffee".equals(option)) {
            beverage = new Coffee();
        } else if ("Tea".equals(option)) {
            beverage = new Tea();
        } else {
            String name = JOptionPane.showInputDialog(this, "Beverage name");
            if (name == null) {
                return;
            }
            name = name.trim();
            if (name.isEmpty() || name.length() > 64
                    || name.equalsIgnoreCase("Water")
                    || name.equalsIgnoreCase("Coffee") || name.equalsIgnoreCase("Tea")) {
                status.setText("Enter a distinct beverage name of 1–64 characters.");
                return;
            }
            beverage = new Other(name, "");
        }
        Integer amount = askAmount("Daily limit (mL)");
        if (amount == null) {
            return;
        }
        DrinkGoal goal = new DrinkGoal(beverage, amount, true);
        loadDashboard(beverage.getName(), null, goal);
    }

    private Integer askAmount(String prompt) {
        String input = JOptionPane.showInputDialog(this, prompt);
        if (input == null) {
            return null;
        }
        try {
            int amount = Integer.parseInt(input.trim());
            if (amount > 0) {
                return amount;
            }
        } catch (NumberFormatException ignored) {

        }
        status.setText("Enter a positive whole number.");
        return null;
    }

    private void updateButtons() {
        previous.setEnabled(!busy && goals.size() > 1);
        next.setEnabled(!busy && goals.size() > 1);
        add.setEnabled(!busy && !goals.isEmpty());
        addLimit.setEnabled(!busy && !goals.isEmpty());
        calendar.setEnabled(!busy && !goals.isEmpty());
    }

    private void showCalendarPopup(YearMonth month, Set<LocalDate> completedDays) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Water Calendar",
                Dialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(new Color(126, 192, 226));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel streakTitle = new JLabel("YOUR STREAK COUNT 💧");
        streakTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        JLabel streakCount = new JLabel(String.valueOf(waterStreak), SwingConstants.CENTER);
        streakCount.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        streakCount.setOpaque(true);
        streakCount.setBackground(Color.WHITE);
        streakCount.setPreferredSize(new Dimension(60, 40));

        header.add(streakTitle, BorderLayout.WEST);
        header.add(streakCount, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        JPanel calendarPanel = new JPanel(new BorderLayout(0, 8));
        calendarPanel.setBackground(Color.WHITE);
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
        JLabel monthTitle = new JLabel(month.format(formatter).toUpperCase(Locale.ENGLISH));
        monthTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        calendarPanel.add(monthTitle, BorderLayout.NORTH);

        JPanel weekdays = new JPanel(new GridLayout(1, 7));
        String[] names = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
        for (String name : names) {
            weekdays.add(new JLabel(name, SwingConstants.CENTER));
        }

        // Pazartesi 1, pazar 7. % 7 ile pazar ilk sütun olur.
        int firstColumn = month.atDay(1).getDayOfWeek().getValue() % 7;
        int daysInMonth = month.lengthOfMonth();
        int weeks = (firstColumn + daysInMonth + 6) / 7;

        JPanel days = new JPanel(new GridLayout(weeks, 7));
        days.setPreferredSize(new Dimension(490, weeks * 52));

        for (int i = 0; i < weeks * 7; i++) {
            JPanel cell = new JPanel(new BorderLayout());
            cell.setBackground(Color.WHITE);
            cell.setBorder(BorderFactory.createLineBorder(new Color(195, 195, 195)));

            int day = i - firstColumn + 1;
            if (day >= 1 && day <= daysInMonth) {
                JLabel number = new JLabel(String.valueOf(day));
                number.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));
                cell.add(number, BorderLayout.NORTH);

                if (completedDays.contains(month.atDay(day))) {
                    JLabel drop = new JLabel("💧", SwingConstants.CENTER);
                    drop.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
                    cell.add(drop, BorderLayout.CENTER);
                }
            }

            days.add(cell);
        }

        JPanel grid = new JPanel(new BorderLayout());
        grid.add(weekdays, BorderLayout.NORTH);
        grid.add(days, BorderLayout.CENTER);
        calendarPanel.add(grid, BorderLayout.CENTER);
        content.add(calendarPanel, BorderLayout.CENTER);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openCalendar() {
        for (DrinkGoal goal : goals) {
            if ("Water".equals(goal.getBeverage().getName())) {
                loadCalendar(YearMonth.now(), goal.getTargetMl());
                return;
            }
        }
    }

    private void loadCalendar(YearMonth month, int targetMl) {
        try {
            Set<LocalDate> completedDays = databaseManagerHome.getCompletedWaterDays(
                    username, month.atDay(1), targetMl
            );

            status.setText("");
            showCalendarPopup(month, completedDays);
        } catch (SQLException exception) {
            status.setText("Could not load the calendar.");
        }
    }
}
