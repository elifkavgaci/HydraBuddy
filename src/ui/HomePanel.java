package ui;

import database.DatabaseManagerHome;
import java.awt.*;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.*;
import model.Beverage;
import model.Coffee;
import model.DrinkGoal;
import model.DrinkRecord;
import model.Other;
import model.Tea;

public class HomePanel extends JPanel {
    private final String username;
    private final DatabaseManagerHome databaseManagerHome;
    private final ImageIcon backgroundImage = loadIcon("/ui/images/background.jpg");
    private final JLabel image = new JLabel("", SwingConstants.CENTER);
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
    private boolean busy;
    private final JPanel character = new JPanel(new BorderLayout());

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
        refresh();
    }

    //The panel for the progress bar on top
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
        bar.setOpaque(true);
        progress.setPreferredSize(new Dimension(350, 30));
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

    //Draws background 
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }

    //The panel for the arrows and th character
    private JPanel createCharacterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints position = new GridBagConstraints();
        position.insets = new Insets(0, 8, 0, 8); //Leaves 8 pixels from left and right
        previous.setText("❮");
        next.setText("❯");
        // Setting the features of the arrows and adding them to the panel
        previous.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 46));
        next.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 46));
        previous.setContentAreaFilled(false);
        next.setContentAreaFilled(false);
        previous.setBorderPainted(false);
        next.setBorderPainted(false);
        panel.add(previous, position);
        //The panel for the character
        character.setOpaque(false);
        character.add(avatar, BorderLayout.CENTER);
        panel.add(character, position);
        panel.add(next, position);
        return panel;
    }

    //Panel for the action buttons
    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 30));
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

    //Finds the image 
    private static ImageIcon loadIcon(String path) {
        URL resource = HomePanel.class.getResource(path);
        if (resource == null) {
            return null;
        } else {
            return new ImageIcon(resource);
        }
    }

    //Shrinks the icon to fit within maxSize × maxSize pixels
    private static ImageIcon scaleIcon(ImageIcon icon, int maxSize) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return null;
        }
        double scale = Math.min(1.0, (double) maxSize / Math.max(icon.getIconWidth(), icon.getIconHeight()));
        int width = Math.max(1, (int) (icon.getIconWidth() * scale));
        int height = Math.max(1, (int) (icon.getIconHeight() * scale));
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    //Draws the action buttons according to if they are round (bubble) or not
    private static class RoundedButton extends JButton {
        private final boolean round;
        private final ImageIcon bubbleImage = loadIcon("/ui/images/bubble.png");
        //constructor
        RoundedButton(String text, boolean round) {
            super(text);
            this.round = round;
            setContentAreaFilled(false);
            setBorderPainted(false);
            //Decides it's features accordingt to if it is round (bubble) or not
            if (round) {
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 35));
                setForeground(Color.WHITE);
                setPreferredSize(new Dimension(150, 150));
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
                paint.setColor(Color.WHITE);
                paint.fillRoundRect(0, 0, width, height, height, height);
            }
            paint.dispose();
            //Writes the texts on the buttons
            super.paintComponent(graphics);
        }
    }

    //Reloads the dashboard for the selected beverage
    public void refresh() {
        String name = "Water";
        if (!goals.isEmpty()) {
            name = goals.get(selected).getBeverage().getName();
        }
        loadDashboard(name, null, null);
    }

    //Cycles through beverages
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

    //Keeps new entries and refreshes the dashboard
    private void loadDashboard(String name, DrinkRecord record, DrinkGoal newLimit) {
        try {
            //Save the new drink record or beverage limit
            if (record != null) {
                databaseManagerHome.addDrinkRecord(username, record);
            } else if (newLimit != null) {
                databaseManagerHome.saveDrinkGoal(username, newLimit);
            }
            //Reload the goals and find the water and requested beverage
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
            LocalDate today = LocalDate.now();
            Beverage beverage = loadedGoals.get(selectedIndex).getBeverage();
            //Load today's total and update the dashboard
            int total = databaseManagerHome.getDailyTotalMl(username, today, beverage);
            goals = loadedGoals;
            selected = selectedIndex;
            render(total);
        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }

    //Updates the dashboard for the selected beverage
    private void render(int total) {
        DrinkGoal goal = goals.get(selected);
        //Set the title and bar color according to if it is a goal or a limit.
        if (goal.getIsLimit()) {
            title.setText("YOUR LIMIT (" + goal.getBeverage().getName() + ")");
            progress.setForeground(new Color(104, 42, 12));
        } else {
            title.setText("YOUR WATER GOAL");
            progress.setForeground(new Color(38, 166, 224));
        }
        //Show the percentage while capping the bar's fill at 100%
        reached.setText(Math.round(total * 100.0 / goal.getTargetMl()) + "% reached");
        progress.setMaximum(goal.getTargetMl());
        progress.setValue(Math.min(total, goal.getTargetMl()));
        //Display today's total and the target amount on the bar
        String progressText = total + " / " + goal.getTargetMl() + " mL";
        if (goal.getIsLimit()) {
            progressText += " limit";
        }
        progress.setString(progressText);
    }

    private void addDrink() {
        //Prompts the user to enter amount
        Integer amount = askAmount("Liquid amount (mL)");
        if (amount == null) {
            return;
        }
        Beverage beverage = goals.get(selected).getBeverage();
        DrinkRecord record = new DrinkRecord(beverage, amount, LocalDateTime.now());
        //Save the drink record and refresh the dashboard
        loadDashboard(beverage.getName(), record, null);
    }

    private void createLimit() {
        // Prompt the user which beverage to set a limit for
        String option = (String) JOptionPane.showInputDialog(this, "Choose a beverage", "Daily limit", 
        JOptionPane.PLAIN_MESSAGE, null, new String[]{"Coffee", "Tea", "Other"}, "Coffee");
        if (option == null) {
            return;
        }
        Beverage beverage;
        if ("Coffee".equals(option)) {
            beverage = new Coffee();
        } else if ("Tea".equals(option)) {
            beverage = new Tea();
        } else {
            //Ask for a custom name
            String name = JOptionPane.showInputDialog(this, "Beverage name");
            if (name == null) {
                return;
            }
            name = name.trim();
            //The custom name should be at most 30 characters
            if (name.isEmpty() || name.length() > 30 || name.equalsIgnoreCase("Water") || name.equalsIgnoreCase("Coffee") || name.equalsIgnoreCase("Tea")) {
                status.setText("Enter a distinct beverage name of 1-30 characters.");
                return;
            }
            beverage = new Other(name, "");
        }
        //Ask for the daily
        Integer amount = askAmount("Daily limit (mL)");
        if (amount == null) {
            return;
        }
        //Mark the goal as a limit, save it, and refresh the dashboard
        DrinkGoal goal = new DrinkGoal(beverage, amount, true);
        loadDashboard(beverage.getName(), null, goal);
    }

    private Integer askAmount(String prompt) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, prompt);
            if (input == null) {
                return null;
            }
            try {
                //Trim spaces and accept only positive integers
                int amount = Integer.parseInt(input.trim());
                if (amount > 0) {
                    return amount;
                }
            } catch (NumberFormatException ignored) {
                //Use the same error message for invalid numbers and values
                }
            JOptionPane.showMessageDialog(this, "Enter a positive whole number in mL.", "Invalid amount", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCalendarPopup(YearMonth month, Set<LocalDate> completedDays, String streakText) {
        //Creates a dialog with the title "Water Calendar"
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Water Calendar", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        //Set the pop up window
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(new Color(126, 192, 226));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        //Show the streak title on the left and the count on the right
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel streakTitle = new JLabel("YOUR STREAK COUNT 💧");
        streakTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        JLabel streakCount = new JLabel(streakText, SwingConstants.CENTER);
        streakCount.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        streakCount.setOpaque(true);
        streakCount.setBackground(Color.WHITE);
        streakCount.setPreferredSize(new Dimension(60, 40));

        header.add(streakTitle, BorderLayout.WEST);
        header.add(streakCount, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);
        //Create the calendar panel and show the month and year
        JPanel calendarPanel = new JPanel(new BorderLayout(0, 8));
        calendarPanel.setBackground(Color.WHITE);
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
        JLabel monthTitle = new JLabel(month.format(formatter).toUpperCase(Locale.ENGLISH));
        monthTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        calendarPanel.add(monthTitle, BorderLayout.NORTH);
        //Add the weekday headings 
        JPanel weekdays = new JPanel(new GridLayout(1, 7));
        String[] names = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
        for (String name : names) {
            weekdays.add(new JLabel(name, SwingConstants.CENTER));
        }
        //Map Sunday from 7 to 0 so it appears in the first column
        int firstColumn = month.atDay(1).getDayOfWeek().getValue() % 7;
        int daysInMonth = month.lengthOfMonth();
        //Round up to fit the starting blanks and all days of the month
        int weeks = (firstColumn + daysInMonth + 6) / 7;

        JPanel days = new JPanel(new GridLayout(weeks, 7));
        days.setPreferredSize(new Dimension(490, weeks * 52));

        for (int i = 0; i < weeks * 7; i++) {
            JPanel cell = new JPanel(new BorderLayout());
            cell.setBackground(Color.WHITE);
            cell.setBorder(BorderFactory.createLineBorder(new Color(195, 195, 195)));
            //Convert the cell index to a day number and leave extra cells blank
            int day = i - firstColumn + 1;
            if (day >= 1 && day <= daysInMonth) {
                JLabel number = new JLabel(String.valueOf(day));
                number.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 0));
                cell.add(number, BorderLayout.NORTH);
                //Mark days when the user reaches the water goal
                if (completedDays.contains(month.atDay(day))) {
                    JLabel drop = new JLabel("💧", SwingConstants.CENTER);
                    drop.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
                    cell.add(drop, BorderLayout.CENTER);
                }
            }

            days.add(cell);
        }
        //Place the weekday headings above the grid
        JPanel grid = new JPanel(new BorderLayout());
        grid.add(weekdays, BorderLayout.NORTH);
        grid.add(days, BorderLayout.CENTER);
        calendarPanel.add(grid, BorderLayout.CENTER);
        content.add(calendarPanel, BorderLayout.CENTER);
        //Size the dialog to fit its content, center it over HomePanel, and show it
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    //Opens the water calendar for the current month
    private void openCalendar() {
        LocalDate today = LocalDate.now();
        YearMonth month = YearMonth.from(today);
        try {
            //Find the user's water goal
            for (DrinkGoal goal : databaseManagerHome.getDrinkGoals(username)) {
                if ("Water".equals(goal.getBeverage().getName())) {
                    int targetMl = goal.getTargetMl();
                    //Load the days the user met their goal and the current streak count
                    Set<LocalDate> completedDays = databaseManagerHome.getCompletedWaterDays(username, month.atDay(1), targetMl);
                    int streak = databaseManagerHome.getWaterStreak(username, today, targetMl);
                    showCalendarPopup(month, completedDays, String.valueOf(streak));
                    return;
                }
            }
            showCalendarPopup(month, Set.of(), "—");
        } catch (SQLException exception) {
            exception.printStackTrace();
            JOptionPane.showMessageDialog(this, "Could not load the calendar.",
                    "Calendar error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //updates the character panel with the avatar from the shop panel
    public void updateAvatarFromShop(ShopPanel shopPanel) {
    character.removeAll();
    character.add(shopPanel.getCharacterCanvas(), BorderLayout.CENTER);
    character.revalidate();
    character.repaint();
}
}
