package ui;

import java.awt.*;
import javax.swing.*;

import database.UserDAO;
import model.Test;
import model.User;

public class TestPanel extends JPanel{
    
    private final MainFrame mainFrame;
    private final UserDAO userDAO = new UserDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel allPagesPanel = new JPanel(cardLayout);
    private Test testresults;
    private int recommendedWater;

    private JPanel introPanel;
    private JPanel testAgePanel;
    private JPanel testHeightWeightPanel;
    private JPanel testActivityPanel;
    private JPanel testRecommendPanel;

    private JTextField heightField;
    private JTextField weightField;
    private JLabel recommendedLabel;
    private JTextField customField;

    private Image background;
    private ImageIcon introIcon;
    private ImageIcon testAgeIcon;
    private ImageIcon testHeightWeightIcon;
    private ImageIcon testActivityIcon;
    private ImageIcon testRecommendIcon;
    
    private JButton nextButton;
    private String[] pages = {"intro","age", "hweight", "activity", "recommend"};
    private int currentStep = 0;

    private int age;
    private double height;
    private double weight;
    private int activityLevel;


    public TestPanel(MainFrame mainFrame){
        this.mainFrame = mainFrame;
        //assign images
        introIcon = new ImageIcon("src/ui/images/test_intro.png");
        testAgeIcon = new ImageIcon("src/ui/images/test_age.png");
        testHeightWeightIcon = new ImageIcon("src/ui/images/test_heightweight.png");
        testActivityIcon = new ImageIcon("src/ui/images/test_activity.png");
        testRecommendIcon = new ImageIcon("src/ui/images/test_recommend.png");

        background = introIcon.getImage();

        this.setLayout(null);
        this.setPreferredSize(new Dimension(introIcon.getIconWidth(), introIcon.getIconHeight()));

        //creating multiple panels and using cardlayout so itll be easier to change between them
        //card panel
        allPagesPanel.setLayout(cardLayout);
        allPagesPanel.setOpaque(false);
        allPagesPanel.setBounds(0,0,introIcon.getIconWidth(), introIcon.getIconHeight());
        
        introPanel = new JPanel(null);
        introPanel.setOpaque(false);
        
        testAgePanel = new JPanel(null);
        testAgePanel.setOpaque(false);
        
        testHeightWeightPanel = new JPanel(null);
        testHeightWeightPanel.setOpaque(false);
       
        testActivityPanel = new JPanel(null);
        testActivityPanel.setOpaque(false);
        
        testRecommendPanel = new JPanel(null);
        testRecommendPanel.setOpaque(false);

        allPagesPanel.add(introPanel, "intro");
        allPagesPanel.add(testAgePanel, "age");
        allPagesPanel.add(testHeightWeightPanel, "hweight");
        allPagesPanel.add(testActivityPanel, "activity");
        allPagesPanel.add(testRecommendPanel, "recommend");

        
        //creating next button, we will use the same next button for every transiiton
        nextButton = new JButton("Next >");
        nextButton.setFont(new Font("Baloo Bhai",Font.BOLD, 30));
        nextButton.setOpaque(true);
        nextButton.setContentAreaFilled(true);
        nextButton.setBorderPainted(false);
        nextButton.setBackground(new Color(246, 242, 233));
        nextButton.setForeground(new Color(36,131,255));
        nextButton.setBounds(1300,5,200,100);//should i adapt it to every case.???
        nextButton.addActionListener(e -> handleNextPage());

        //creta buttons and fields first so we dont have to create them from scracth everytime page changes.
        createAgeButtons();
        createHeightWeightFields();
        createActivityButtons();
        createRecommend();

        positionNextButton();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                positionNextButton();
                allPagesPanel.setBounds(0, 0, getWidth(), getHeight());
                allPagesPanel.revalidate();
                repaint();
            }
        });

        this.add(nextButton);
        this.add(allPagesPanel);
        this.setComponentZOrder(nextButton, 0);//so that next button always stay above the panels.
        

    }
    private void positionNextButton() {
        int w = getWidth() > 0 ? getWidth() : getPreferredSize().width;
        int btnW = 160;
        int btnH = 56;
        int margin = 20;

        nextButton.setBounds(w - btnW - margin, margin, btnW, btnH);
    }
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    }

    private void handleNextPage() {
        if (currentStep < pages.length - 1) {
            if (pages[currentStep].equals("hweight")) {
                try {
                    if (!heightField.getText().trim().isEmpty()) {
                        height = Double.parseDouble(heightField.getText().trim());
                    }
                    if (!weightField.getText().trim().isEmpty()) {
                        weight = Double.parseDouble(weightField.getText().trim());
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter valid numbers for height and weight!");
                    return;
                }
            }

            currentStep++;
            updatePage(pages[currentStep]);
            cardLayout.show(allPagesPanel, pages[currentStep]);

            if (currentStep == pages.length - 1) {
                nextButton.setText("Finish");
            }
            repaint();
        } else {
            int finalGoal = recommendedWater;
            String input = customField.getText().trim();
            if (!input.isEmpty()) {
                try {
                    finalGoal = Integer.parseInt(input);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid integer");
                    return;
                }
            }
            saveResultsToDatabase(finalGoal);
        }
    }

        //update the backgroundimage
        private void updatePage(String page){
            if(page.equals("intro")){
                background = introIcon.getImage();
            }else if(page.equals("age")){
                background = testAgeIcon.getImage();
              
            }else if(page.equals("hweight")){
                background = testHeightWeightIcon.getImage();
            }else if(page.equals("activity")){
                background = testActivityIcon.getImage();
            }else if(page.equals("recommend")){
                background = testRecommendIcon.getImage();

                testresults = new Test(age, height, weight, activityLevel);
                recommendedWater = testresults.calculateRecommendedGoal();
                recommendedLabel.setText(recommendedWater + " ml");
            }
        }

        //to shorter the code
        private void detailedButton(JButton button, Color bg, Color fg, int b1, int b2, int b3, int b4, Font myFont, JPanel mypanel){
            button.setFont(myFont);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBorderPainted(false);
            button.setBackground(bg);
            button.setForeground(fg);
            button.setBounds(b1,b2,b3,b4);
            mypanel.add(button);

        }

        //to shorther the code
        private void createAgeButtons(){
            JButton under18 = new JButton("under 18");
                JButton option1 = new JButton("18-24");
                JButton option2 = new JButton("25-34");
                JButton option3 = new JButton("35-44");
                JButton option4 = new JButton("45-54");
                JButton option5 = new JButton("55-64");
                JButton option6 = new JButton("65+");
                detailedButton(under18, Color.white, Color.black, 780,150,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option1, Color.white, Color.black, 780,250,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option2, Color.white, Color.black, 780,350,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option3, Color.white, Color.black, 780,450,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option4, Color.white, Color.black, 780,550,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option5, Color.white, Color.black, 780,650,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);
                detailedButton(option6, Color.white, Color.black, 780,750,500,90, new Font("Baloo Bhai",Font.BOLD, 30), testAgePanel);

                under18.addActionListener(e-> age=15);
                option1.addActionListener(e-> age=21);
                option2.addActionListener(e-> age=30);
                option3.addActionListener(e-> age=40);
                option4.addActionListener(e-> age=50);
                option5.addActionListener(e-> age=60);
                option6.addActionListener(e-> age=68);
        }

        //text fields for height weight panel
        private void createHeightWeightFields(){
            heightField = new JTextField();
            heightField.setFont(new Font("Baloo Bhai",Font.BOLD, 30));
            heightField.setBounds(200,270,700,70);

            weightField = new JTextField();
            weightField.setFont(new Font("Baloo Bhai",Font.BOLD, 30));
            weightField.setBounds(200,580,700,70);

            testHeightWeightPanel.add(heightField);
            testHeightWeightPanel.add(weightField);
        }

        //buttons for activity panel
        private void createActivityButtons(){
            JButton never = new JButton("<html><center>Mostly Sitting<br><small>I spend most of my day sitting...</small></center></html>");
            JButton light = new JButton("<html><center>Lightly Active<br><small>I walk around a little throughout the day.</small></center></html>");
            JButton fairly = new JButton("<html><center>Fairly Active<br><small>I move around regularly and spend some time standing.</small></center></html>");
            JButton very = new JButton("<html><center>Very Active<br><small>Im on my feet for most of the day or do physical activites.</small></center></html>");

            detailedButton(never, Color.white, Color.black, 200, 410, 250, 420,new Font("Baloo Bhai",Font.BOLD, 30) , testActivityPanel);
            detailedButton(light, Color.white, Color.black, 470, 410, 250, 420,new Font("Baloo Bhai",Font.BOLD, 30) , testActivityPanel);
            detailedButton(fairly, Color.white, Color.black, 740, 410, 250, 420,new Font("Baloo Bhai",Font.BOLD, 30) , testActivityPanel);
            detailedButton(very, Color.white, Color.black, 1011, 410, 250, 420,new Font("Baloo Bhai",Font.BOLD, 30) , testActivityPanel);

            never.addActionListener(e-> activityLevel = 1);
            light.addActionListener(e-> activityLevel = 2);
            fairly.addActionListener(e-> activityLevel = 3);
            very.addActionListener(e-> activityLevel = 4);
        }

        //components for recommended panel
        private void createRecommend(){
            recommendedLabel = new JLabel(""+ recommendedWater + "ml");
            recommendedLabel.setFont(new Font("Baloo Bhai",Font.BOLD, 60));
            recommendedLabel.setForeground(Color.BLACK);
            recommendedLabel.setBounds(1000, 300, 300, 50);

            customField = new JTextField();
            customField.setFont(new Font("Baloo Bhai",Font.BOLD, 30));
            customField.setBounds(860, 470, 400, 55);

            testRecommendPanel.add(recommendedLabel);
            testRecommendPanel.add(customField);

        }

        private void saveResultsToDatabase(int finalGoal) {
            User currentUser = mainFrame.getCurrentUser();
            if (currentUser == null) {
                JOptionPane.showMessageDialog(this, "No active user found!");
                return;
            }

            String activityStr = "Mostly sitting";
            if (activityLevel == 2) {
                activityStr = "Lightly Active";
            } else if (activityLevel == 3) {
                activityStr = "Fairly Active";
            } else if (activityLevel == 4) {
                activityStr = "Very Active";
            }

            boolean saved = userDAO.saveTestResults(
                currentUser.getEmail(),
                age,
                height,
                weight,
                activityStr,
                finalGoal
            );

            if (saved) {
                mainFrame.loadUserScreens();
                mainFrame.showScreen(MainFrame.DASHBOARD);
                resetTest();
            } else {
                JOptionPane.showMessageDialog(this, "Could not save test results. Please try again.");
            }
        }
        
    private void resetTest() {
        currentStep = 0;
        nextButton.setText("Next >");
        heightField.setText("");
        weightField.setText("");
        customField.setText("");
        updatePage(pages[0]);
        cardLayout.show(allPagesPanel, pages[0]);
    }
}
