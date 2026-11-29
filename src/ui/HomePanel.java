package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.print.attribute.standard.MediaSize.Other;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import java.awt.Color;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import javax.swing.JDialog;

public class HomePanel extends JPanel{
    private record Dashboard(List<DrinkGoal> goals, int selected, int total, int streak){}
    private final int userId;
    private final DatabaseManager databaseManager;
    private final ImageIcon backgroundImage = loadIcon("/hydrabuddyBackground.jpg");
    private final JLabel image = new JLabel("", SwingConstants.CENTER);
    private final JLabel beverageName = new JLabel("Water");
    private final JLabel streakLabel = new JLabel(" ");
    private final JProgressBar progress = new JProgressBar();
    private final JLabel status = new JLabel(" ");
    private final JButton previous = new JButton("‹");
    private final JButton next = new JButton("›");
    private final JButton add = new RoundedButton("+", true);
    private final JButton addLimit = new RoundedButton("ADD NEW LIMIT", false);
    private final JButton calendar = new RoundedButton("VIEW CALENDAR", false);
    private final JLabel reached = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel avatar = new JLabel("", SwingConstants.CENTER);
    private List<DrinkGoal> goals = new ArrayList<>();
    private int selected;
    private int waterStreak;
    private boolean busy;

    public HomePanel(int userId, DatabaseManager databaseManager){
        super(new BorderLayout());
        this.userId = userId;
        this.databaseManager = databaseManager;
        
        add(createGoalPanel(), BorderLayout.NORTH);
        add(createCharacterPanel(), BorderLayout.CENTER);
        add(createActionsPanel(), BorderLayout.SOUTH);

        previous.addActionListener(event -> select(-1));
        next.addActionListener(event -> select(1));
        add.addActionListener(event -> addDrink());
        addLimit.addActionListener(event -> createLimit());
        reload.addActionListener(event -> refresh());
        setCalendarAction(this::openCalendar);
        updateButtons();
    }

    private JPanel createGoalPanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints position = new GridBagConstraints();
        position.gridx = 0;
        position.gridy = 0;
        JLabel title = new JLabel("YOUR GOAL");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        panel.add(title, position);
        position.gridy = 1;
        position.fill = GridBagConstraints.HORIZONTAL;
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        progress.setPreferredSize(new Dimension(340, 28));
        progress.setStringPainted(true);
        progress.setForeground(new Color(38, 166, 224));
        progress.setBackground(Color.WHITE);
        progress.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3, true));
        bar.add(progress);
        panel.add(bar, position);
        position.gridy = 2;
        panel.add(reached, position);
        return panel;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }

    //The panel for the avatar icon including the arrows
    private JPanel cerateCharacterPanel(){
        //The panel required for the arrow buttons
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        //Setting the position of the arrows
        GridBagConstraints position = new GridBagConstraints();
        //Leaves 8 pixel spaces from right and left
        position.insets = new Insets(0, 8, 0, 8);
        previous.setText("❮");
        next.setText("❯");
        styleArrow(previous, "Previous beverage");
        styleArrow(next, "Next beverage");
        panel.add(previous, position);
        //The panel required for the character 
        JPanel character = new JPanel(new BorderLayout());
        character.setOpaque(false);
        //Sets the avatar's image 
        setAavatar(loadIcon(avatar, BorderLayout.CENTER));
        //The panel required for the drink the avatar is holding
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

    //The method for styling the arrows
    private void styleArrow(JButton button, String description) {
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 46));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        //When the mouse is on the button a little description occurs for the user
        button.getAccessibleContext().setAccessibleName(description);
        button.setToolTipText(description);
    }

    //The panel that has all the action buttons
    private JPanel createActionsPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actions.setOpaque(false);
        actions.add(calendar);
        actions.add(add);
        actions.add(addLimit);

        return actions;
    }
    //ActionListener for the calendar button
    public void setCalendarAction(Runnable openCalendar) {
        calendar.addActionListener(event -> openCalendar.run());
        calendar.setEnabled(true);
    }

     //Changes the avater icon on the home page
    public void setAvatar(ImageIcon icon) {
        avatar.setIcon(scaleIcon(icon, 275));
    }

    //Finds the icon from the folder, returns null if it can't find it
    private static ImageIcon loadIcon(String path) {
        URL resource = HomePanel.class.getResource(path);
        if (resource == null) {
            return null;
        } else {
            return new ImageIcon(resource);
        }
    }

    //If the avatar is too big this method shrinks it
    private static ImageIcon scaleIcon(ImageIcon icon, int maxSize) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return null;
        }
        double scale = Math.min(1.0, (double) maxSize / Math.max(icon.getIconWidth(), icon.getIconHeight()));
        int width = Math.max(1, (int) (icon.getIconWidth() * scale));
        int height = Math.max(1, (int) (icon.getIconHeight() * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    //Creates the buttons acording to if they are rounded or not
    private static class RoundedButton extends JButton {
        private final boolean round;
        private final ImageIcon bubbleImage = loadIcon("/bubble.png");
        //Constructor
        RoundedButton(String text, boolean round) {
            super(text);
            this.round = round;
            setContentAreaFilled(false);
            setBorderPainted(false);
            //Sets the features according to if its rounded or not
            if (round) {
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(92, 92));
            } else {
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                setForeground(Theme.TEXT);
                setPreferredSize(new Dimension(146, 44));
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D paint = (Graphics2D) graphics.create();
            paint.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            boolean mouseOver = getModel().isRollover();
            if (round) {
                //Draw the bubble behind the + sign.
                if (bubbleImage != null) {
                paint.drawImage(bubbleImage.getImage(), 0, 0, width, height, this);
                } else {
                //Use a gradient if the bubble image is unavailable.
                paint.setPaint(new GradientPaint(0, 0, new Color(139, 122, 218), width, height, new Color(28, 55, 100)));
                paint.fillOval(0, 0, width, height);
                }
                //Brighten the bubble while the mouse is over it.
                if (mouseOver) {
                    paint.setColor(new Color(255, 255, 255, 45));
                    paint.fillOval(0, 0, width, height);
                }
            } else {
                //Draws the white buttons for calendar and add limit
                if (mouseOver) {
                    paint.setColor(new Color(220, 240, 255));
                } else {
                    paint.setColor(Color.WHITE);
                }
                paint.fillRoundRect(0, 0, width, height, height, height);
            }
            paint.dispose();
            super.paintComponent(graphics);
        }
    }

    //Refreshes the main page
    public void refresh() {
        String name;
        if (goals.isEmpty()) {
            name = "Water";
        } else {
            name = goals.get(selected).getBeverage().getName();
        }
        run(() -> loadDashboard(name), dashboard -> showDashboard(dashboard), "");
    }

    private Dashboard loadDashboard(String name) throws SQLException {
        List<DrinkGoal> loaded = dao.getDrinkGoals(userId);
        //Finds the goal from database
        DrinkGoal water = loaded.stream().filter(goal -> "Water".equals(goal.getBeverage().getName())).findFirst().orElseThrow(() -> new IllegalStateException("No water goal exists. Complete onboarding first."));
        int index = loaded.indexOf(water);
        //Decides which drink will be shown on the main page
        for (int i = 0; i < loaded.size(); i++) {
            if (loaded.get(i).getBeverage().getName().equals(name)) {
                index = i;
                break;
            }
        }
        //Gets the selected drink's total amount
        LocalDate today = LocalDate.now();
        int total = databaseManager.getDailyTotalMl(userId, today, loaded.get(index).getBeverage());
        return new Dashboard(loaded, index, total, databaseManager.getWaterStreak(userId, today, water.getTargetMl()));
    }

    private void showDashboard(Dashboard dashboard) {
        goals = dashboard.goals();
        selected = dashboard.selected();
        waterStreak = dashboard.streak();
        render(dashboard.total());
    }

    private void select(int offset) {
        int index = Math.floorMod(selected + offset, goals.size());
        Beverage beverage = goals.get(index).getBeverage();
        run(() -> databaseManager.getDailyTotalMl(userId, LocalDate.now(), beverage), total -> {
            selected = index;
            render(total);
        }, "");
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
        if (beverage.getImg().isBlank()) {
            icon = null;
        }else{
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
        streakLabel.setText("Water streak: " + waterStreak + " days");
    }

    private void addDrink() {
        Integer amount = askAmount("Liquid amount (mL)");
        if (amount == null) {
            return;
        }
        Beverage beverage = goals.get(selected).getBeverage();
        DrinkRecord record = new DrinkRecord(beverage, amount, LocalDateTime.now());
        run(() -> {
            dao.addDrinkRecord(userId, record);
            return amount;
        }, saved -> run(() -> loadDashboard(beverage.getName()), this::showDashboard,
                "Drink saved.", "Drink saved. Refresh to load the updated total."), "");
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
        run(() -> {
            dao.saveDrinkGoal(userId, goal);
            return goal;
        }, saved -> run(() -> loadDashboard(saved.getBeverage().getName()), this::showDashboard,
                "Limit saved.", "Limit saved. Refresh to load the updated limit."), "");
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
            // Show the same message for all invalid amounts.
        }
        status.setText("Enter a positive whole number.");
        return null;
    }

    private void updateButtons() {
        previous.setEnabled(!busy && goals.size() > 1);
        next.setEnabled(!busy && goals.size() > 1);
        add.setEnabled(!busy && !goals.isEmpty());
        addLimit.setEnabled(!busy && !goals.isEmpty());
        reload.setEnabled(!busy);
        calendar.setEnabled(!busy && !goals.isEmpty());
    }

    private <T> void run(java.util.concurrent.Callable<T> work, java.util.function.Consumer<T> onSuccess, String message) {
        run(work, onSuccess, message, "Database operation failed. Try refreshing.");
    }

    private <T> void run(java.util.concurrent.Callable<T> work, java.util.function.Consumer<T> onSuccess, String message, String errorMessage) {
        if (busy) {
            return;
        }
        busy = true;
        updateButtons();
        status.setText("Loading…");
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }
            @Override
            protected void done() {
                busy = false;
                try {
                    T result = get();
                    status.setText(message);
                    onSuccess.accept(result);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    status.setText("Operation interrupted.");
                } catch (ExecutionException exception) {
                    exception.getCause().printStackTrace();
                    status.setText(exception.getCause() instanceof IllegalStateException
                            ? exception.getCause().getMessage() : errorMessage);
                } finally {
                    updateButtons();
                }
            }
        }.execute();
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
                YearMonth month = YearMonth.now();
                int targetMl = goal.getTargetMl();

                run(
                        () -> dao.getCompletedWaterDays(userEmail, month.atDay(1), targetMl),
                        completedDays -> showCalendarPopup(month, completedDays),
                        "",
                        "Could not load the calendar."
                );
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Your water goal has not loaded yet.");
    }


}
