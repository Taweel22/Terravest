import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class TerraVestApp extends JFrame {
    private User currentUser;
    private EvaluationEngine evaluationEngine;
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private SearchPanel searchPanel;
    private EvaluationPanel evaluationPanel;
    private AdminPanel adminPanel;

    public TerraVestApp() {
        initializeSystem();
        initializeUI();
    }

    private void initializeSystem() {
        this.evaluationEngine = new EvaluationEngine();
        initializeSampleData();
    }

    private void initializeUI() {
        setTitle("TerraVest - Smart Land Investment System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(240, 245, 249));

        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        searchPanel = new SearchPanel(this);
        evaluationPanel = new EvaluationPanel(this);
        adminPanel = new AdminPanel(this);

        mainPanel.add(loginPanel, "LOGIN");
        mainPanel.add(registerPanel, "REGISTER");
        mainPanel.add(searchPanel, "SEARCH");
        mainPanel.add(evaluationPanel, "EVALUATION");
        mainPanel.add(adminPanel, "ADMIN");

        add(mainPanel);
        showLoginScreen();
    }

    private void initializeSampleData() {
        List<User> users = FileHandler.loadUsers();
        if (users.isEmpty()) {
            FileHandler.addUser(new Admin("1", "admin", "Admin123!", "admin@terravest.com"));
            FileHandler.addUser(new User("2", "user", "User123!", "user@terravest.com", "user"));
        }

        List<Land> lands = FileHandler.loadLands();
        if (lands.isEmpty()) {
            Land land1 = new Land("L1", "Residential Plot in Ramallah", 500, 150000, "SHEKEL", "Ramallah", "Ramallah City Center", "residential");
            land1.setLegalStatus("Approved");
            FileHandler.addLand(land1);

            Land land2 = new Land("L2", "Commercial Space in Hebron", 300, 250000, "DOLLAR", "Hebron", "Hebron Old City", "commercial");
            land2.setLegalStatus("Approved");
            FileHandler.addLand(land2);

            Land land3 = new Land("L3", "Agricultural Land in Jenin", 2000, 75000, "JORDANIAN_DINAR", "Jenin", "Jenin Countryside", "agricultural");
            FileHandler.addLand(land3);

            Land land4 = new Land("L4", "Industrial Zone in Nablus", 1000, 500000, "SHEKEL", "Nablus", "Nablus Industrial Area", "industrial");
            land4.setLegalStatus("Approved");
            FileHandler.addLand(land4);
        }
    }

    public void showLoginScreen() {
        cardLayout.show(mainPanel, "LOGIN");
        setCurrentUser(null);
    }

    public void showRegisterScreen() {
        registerPanel.refreshData();
        cardLayout.show(mainPanel, "REGISTER");
    }

    public void showSearchScreen() {
        searchPanel.refreshData();
        cardLayout.show(mainPanel, "SEARCH");
    }

    public void showEvaluationScreen() {
        evaluationPanel.refreshData();
        cardLayout.show(mainPanel, "EVALUATION");
    }

    public void showAdminScreen() {
        adminPanel.refreshData();
        cardLayout.show(mainPanel, "ADMIN");
    }

    public void logout() {
        setCurrentUser(null);
        showLoginScreen();
        JOptionPane.showMessageDialog(this, "You have been logged out successfully.", 
                                    "Logout", JOptionPane.INFORMATION_MESSAGE);
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }
    public EvaluationEngine getEvaluationEngine() { return evaluationEngine; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TerraVestApp().setVisible(true);
            }
        });
    }
}

class RegisterPanel extends JPanel {
    private TerraVestApp parent;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backButton;
    private JLabel passwordStrengthLabel;

    public RegisterPanel(TerraVestApp parent) {
        this.parent = parent;
        initializeComponents();
        setupLayout();
        setupEventListeners();
    }

    private void initializeComponents() {
        usernameField = new JTextField(25);
        passwordField = new JPasswordField(25);
        confirmPasswordField = new JPasswordField(25);
        emailField = new JTextField(25);
        String[] roles = {"User", "Admin"};
        roleComboBox = new JComboBox<>(roles);
        registerButton = new JButton("Register");
        backButton = new JButton("Back to Login");
        passwordStrengthLabel = new JLabel("Password must contain: 8+ chars, uppercase, lowercase, number");
        passwordStrengthLabel.setForeground(new Color(102, 102, 102));
        passwordStrengthLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        
        registerButton.setBackground(new Color(76, 175, 80));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setPreferredSize(new Dimension(150, 40));
        
        backButton.setBackground(new Color(33, 150, 243));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setPreferredSize(new Dimension(150, 40));
        
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        confirmPasswordField.setFont(new Font("Arial", Font.PLAIN, 14));
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 245, 249));
        
        JLabel titleLabel = new JLabel("Create Your TerraVest Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 30, 0));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 245, 249));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(confirmPasswordField, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        formPanel.add(passwordStrengthLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleComboBox, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 245, 249));
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);
        
        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
    }

    private void setupEventListeners() {
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.showLoginScreen();
            }
        });
    }

    private void register() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String email = emailField.getText().trim();
        String role = roleComboBox.getSelectedItem().toString().toLowerCase();
        
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.", 
                                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username must be at least 3 characters long.", 
                                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (must contain @ and have text before and after it).", 
                                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!isStrongPassword(password)) {
            JOptionPane.showMessageDialog(this, 
                "Password must be at least 8 characters long and contain:\n" +
                "- At least one uppercase letter\n" +
                "- At least one lowercase letter\n" +
                "- At least one number",
                "Weak Password", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", 
                                        "Registration Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String newId = String.valueOf(System.currentTimeMillis());
        User newUser;
        if ("admin".equals(role)) {
            newUser = new Admin(newId, username, password, email);
        } else {
            newUser = new User(newId, username, password, email, role);
        }
        
        if (FileHandler.register(newUser)) {
            JOptionPane.showMessageDialog(this, "Registration successful! Please login.", 
                                        "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
            parent.showLoginScreen();
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists.", 
                                        "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        int atIndex = email.indexOf('@');
        return atIndex > 0 && atIndex < email.length() - 1;
    }

    private boolean isStrongPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        
        return hasUpper && hasLower && hasDigit;
    }

    public void refreshData() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        emailField.setText("");
        roleComboBox.setSelectedIndex(0);
    }
}

class LoginPanel extends JPanel {
    private TerraVestApp parent;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton exitButton;

    public LoginPanel(TerraVestApp parent) {
        this.parent = parent;
        initializeComponents();
        setupLayout();
        setupEventListeners();
    }

    private void initializeComponents() {
        usernameField = new JTextField(25);  // Much wider field
        passwordField = new JPasswordField(25);  // Much wider field
        loginButton = new JButton("Login");
        registerButton = new JButton("Sign Up");
        exitButton = new JButton("Exit");
        
        // Set much larger font for input fields
        Font fieldFont = new Font("Arial", Font.PLAIN, 18);  // Increased from 14 to 18
        usernameField.setFont(fieldFont);
        passwordField.setFont(fieldFont);
        
        // Set larger font for buttons too
        Font buttonFont = new Font("Arial", Font.BOLD, 18);  // Increased from 12 to 14
        loginButton.setFont(buttonFont);
        registerButton.setFont(buttonFont);
        exitButton.setFont(buttonFont);
        
        // Set larger font for labels
        Font labelFont = new Font("Arial", Font.BOLD, 18);  // Larger label font
        
        // Set colors
        loginButton.setBackground(new Color(33, 150, 243));
        loginButton.setForeground(Color.WHITE);
        registerButton.setBackground(new Color(76, 175, 80));
        registerButton.setForeground(Color.WHITE);
        exitButton.setBackground(new Color(158, 158, 158));
        exitButton.setForeground(Color.WHITE);
        
        // Set larger preferred sizes for buttons
        Dimension buttonSize = new Dimension(130, 45);  // Increased from 80x30 to 100x40
        loginButton.setPreferredSize(buttonSize);
        registerButton.setPreferredSize(buttonSize);
        exitButton.setPreferredSize(buttonSize);
        
        // Set larger preferred sizes for input fields
        Dimension fieldSize = new Dimension(350, 35);  // Larger input fields
        usernameField.setPreferredSize(fieldSize);
        passwordField.setPreferredSize(fieldSize);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 245, 249));
        
        JLabel titleLabel = new JLabel("TerraVest - Smart Land Investment", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));  // Larger title
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 40, 0));  // More padding
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(240, 245, 249));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)  // More padding
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);  // Larger spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Username row
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.BOLD, 18));  // Larger label
        formPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);
        
        // Password row
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.BOLD, 18));  // Larger label
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(240, 245, 249));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(buttonPanel, gbc);
        
        add(titleLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
    }

    private void setupEventListeners() {
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.showRegisterScreen();
            }
        });
        
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(LoginPanel.this, 
                    "Are you sure you want to exit TerraVest?", 
                    "Exit Application", 
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        
        passwordField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", 
                                        "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        User user = FileHandler.authenticate(username, password);
        if (user != null) {
            parent.setCurrentUser(user);
            JOptionPane.showMessageDialog(this, "Welcome, " + user.getUsername() + "!", 
                                        "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            
            if ("admin".equals(user.getRole())) {
                parent.showAdminScreen();
            } else {
                parent.showSearchScreen();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", 
                                        "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}

class SearchPanel extends JPanel {
    private TerraVestApp parent;
    
    private JComboBox<String> regionComboBox;
    private JComboBox<String> purposeComboBox;
    private JComboBox<String> currencyComboBox;
    private JTextField minPriceField;
    private JTextField maxPriceField;
    private JTextField minAreaField;
    private JTextField maxAreaField;
    private JTextField locationField;
    private JButton searchButton;
    private JButton clearButton;
    private JButton evaluateButton;
    private JButton adminButton;
    private JButton logoutButton;
    private JTable resultsTable;
    private DefaultTableModel tableModel;

    public SearchPanel(TerraVestApp parent) {
        this.parent = parent;
        initializeComponents();
        setupLayout();
        setupEventListeners();
    }

    private void initializeComponents() {
        String[] regions = {"All", "Ramallah", "Hebron", "Jenin", "Nablus", "Jerusalem", "Gaza", "Jericho", "Bethlehem"};
        regionComboBox = new JComboBox<>(regions);
        
        String[] purposes = {"All", "residential", "commercial", "industrial", "agricultural"};
        purposeComboBox = new JComboBox<>(purposes);
        
        String[] currencies = {"Any", "SHEKEL", "DOLLAR", "JORDANIAN_DINAR"};
        currencyComboBox = new JComboBox<>(currencies);
        
        minPriceField = new JTextField(10);
        maxPriceField = new JTextField(10);
        minAreaField = new JTextField(10);
        maxAreaField = new JTextField(10);
        locationField = new JTextField(15);
        
        searchButton = new JButton("Search Lands");
        clearButton = new JButton("Clear Filters");
        evaluateButton = new JButton("Evaluate");
        adminButton = new JButton("Admin Panel");
        logoutButton = new JButton("Logout");
        
        searchButton.setBackground(new Color(33, 150, 243));
        searchButton.setForeground(Color.WHITE);
        clearButton.setBackground(new Color(158, 158, 158));
        clearButton.setForeground(Color.WHITE);
        evaluateButton.setBackground(new Color(76, 175, 80));
        evaluateButton.setForeground(Color.WHITE);
        adminButton.setBackground(new Color(255, 152, 0));
        adminButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        
        String[] columnNames = {"ID", "Title", "Area", "Price", "Currency", "Region", "Location", "Purpose", "Owner Name", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(tableModel);
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setGridColor(new Color(200, 200, 200));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 245, 249));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 245, 249));
        JLabel titleLabel = new JLabel("Land Search - TerraVest", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(240, 245, 249));
        JLabel userInfoLabel = new JLabel("Welcome: Not logged in");
        userInfoLabel.setForeground(new Color(44, 62, 80));
        userPanel.add(userInfoLabel);
        userPanel.add(adminButton);
        userPanel.add(logoutButton);
        topPanel.add(userPanel, BorderLayout.SOUTH);
        
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Search Filters"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        filterPanel.add(new JLabel("Region:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(regionComboBox, gbc);
        
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Purpose:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(purposeComboBox, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        filterPanel.add(new JLabel("Currency:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(currencyComboBox, gbc);
        
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(locationField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        filterPanel.add(new JLabel("Min Price:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(minPriceField, gbc);
        
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Max Price:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(maxPriceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        filterPanel.add(new JLabel("Min Area (sqm):"), gbc);
        gbc.gridx = 1;
        filterPanel.add(minAreaField, gbc);
        
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Max Area (sqm):"), gbc);
        gbc.gridx = 3;
        filterPanel.add(maxAreaField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(searchButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(evaluateButton);
        filterPanel.add(buttonPanel, gbc);
        
        JScrollPane tableScrollPane = new JScrollPane(resultsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Search Results"));
        
        add(topPanel, BorderLayout.NORTH);
        add(filterPanel, BorderLayout.CENTER);
        add(tableScrollPane, BorderLayout.SOUTH);
        
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                User currentUser = parent.getCurrentUser();
                if (currentUser != null) {
                    userInfoLabel.setText("Welcome: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
                    adminButton.setVisible("admin".equals(currentUser.getRole()));
                }
            }
        });
        timer.start();
    }

    private void setupEventListeners() {
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFilters();
            }
        });
        
        evaluateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Directly go to evaluation screen with current filter values
                parent.showEvaluationScreen();
            }
        });
        
        adminButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.showAdminScreen();
            }
        });
        
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.setCurrentUser(null);
                parent.showLoginScreen();
            }
        });
    }

    // Presentation layer
    private void performSearch() {
    SearchCriteria criteria = new SearchCriteria();
    
    String region = (String) regionComboBox.getSelectedItem();
    if (!"All".equals(region)) criteria.setRegion(region);
    
    String purpose = (String) purposeComboBox.getSelectedItem();
    if (!"All".equals(purpose)) criteria.setPurpose(purpose);
    
    String currency = (String) currencyComboBox.getSelectedItem();
    criteria.setCurrency(currency);
    
    try {
        Double minPrice = null;
        Double maxPrice = null;
        
        if (!minPriceField.getText().trim().isEmpty()) {
            minPrice = Double.parseDouble(minPriceField.getText().trim());
            if (minPrice <= 0) {
                JOptionPane.showMessageDialog(this, "Minimum price must be greater than 0", 
                                            "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria.setMinPrice(minPrice);
        }
        if (!maxPriceField.getText().trim().isEmpty()) {
            maxPrice = Double.parseDouble(maxPriceField.getText().trim());
            if (maxPrice <= 0) {
                JOptionPane.showMessageDialog(this, "Maximum price must be greater than 0", 
                                            "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria.setMaxPrice(maxPrice);
        }
        
        // Validate min price <= max price
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            JOptionPane.showMessageDialog(this, "Minimum price cannot be greater than maximum price", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers for price fields.", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    try {
        Double minArea = null;
        Double maxArea = null;
        
        if (!minAreaField.getText().trim().isEmpty()) {
            minArea = Double.parseDouble(minAreaField.getText().trim());
            if (minArea <= 0 || minArea > 100000) {
                JOptionPane.showMessageDialog(this, "Minimum area must be between 0 and 100,000 sqm", 
                                            "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria.setMinArea(minArea);
        }
        if (!maxAreaField.getText().trim().isEmpty()) {
            maxArea = Double.parseDouble(maxAreaField.getText().trim());
            if (maxArea <= 0 || maxArea > 100000) {
                JOptionPane.showMessageDialog(this, "Maximum area must be between 0 and 100,000 sqm", 
                                            "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            criteria.setMaxArea(maxArea);
        }
        
        // Validate min area <= max area
        if (minArea != null && maxArea != null && minArea > maxArea) {
            JOptionPane.showMessageDialog(this, "Minimum area cannot be greater than maximum area", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers for area fields.", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    if (!locationField.getText().trim().isEmpty()) {
        criteria.setLocation(locationField.getText().trim());
    }
    
    List<Land> results = FileHandler.searchLands(criteria);
    displayResults(results, criteria.getCurrency());
}

    private void displayResults(List<Land> lands, String currency) {
        tableModel.setRowCount(0);
        
        for (Land land : lands) {
            double priceInPreferredCurrency = land.getPriceInCurrency(currency);
            String currencySymbol = getCurrencySymbol(currency.equals("Any") ? land.getCurrency() : currency);
            Object[] row = {
                land.getId(),
                land.getTitle(),
                land.getArea() + " sqm",
                String.format("%.2f %s", priceInPreferredCurrency, currencySymbol),
                land.getCurrency(),
                land.getRegion(),
                land.getLocation(),
                land.getPurpose(),
                land.getOwnerName(),
                land.getLegalStatus()
            };
            tableModel.addRow(row);
        }
        
        JOptionPane.showMessageDialog(this, 
            String.format("Found %d land(s) matching your criteria.", lands.size()),
            "Search Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearFilters() {
        regionComboBox.setSelectedIndex(0);
        purposeComboBox.setSelectedIndex(0);
        currencyComboBox.setSelectedIndex(0);
        minPriceField.setText("");
        maxPriceField.setText("");
        minAreaField.setText("");
        maxAreaField.setText("");
        locationField.setText("");
        tableModel.setRowCount(0);
    }

    private String getCurrencySymbol(String currency) {
        switch (currency) {
            case "DOLLAR": return "$";
            case "JORDANIAN_DINAR": return "JD";
            case "SHEKEL": return "₪";
            default: return "";
        }
    }

    public void refreshData() {
        clearFilters();
    }
}

class EvaluationPanel extends JPanel {
    private TerraVestApp parent;
    private EvaluationEngine evaluationEngine;
    
    private JComboBox<String> regionComboBox;
    private JComboBox<String> purposeComboBox;
    private JComboBox<String> currencyComboBox;
    private JTextField areaField;
    private JTextField priceField;
    private JTextField locationField;
    private JButton evaluateButton;
    private JButton backButton;
    private JButton logoutButton;
    private JTextArea resultArea;

    public EvaluationPanel(TerraVestApp parent) {
        this.parent = parent;
        this.evaluationEngine = parent.getEvaluationEngine();
        initializeComponents();
        setupLayout();
        setupEventListeners();
    }

    private void initializeComponents() {
        String[] regions = {"Ramallah", "Hebron", "Jenin", "Nablus", "Jerusalem", "Gaza", "Jericho", "Bethlehem"};
        regionComboBox = new JComboBox<>(regions);
        
        String[] purposes = {"residential", "commercial", "industrial", "agricultural"};
        purposeComboBox = new JComboBox<>(purposes);
        
        String[] currencies = {"Any", "SHEKEL", "DOLLAR", "JORDANIAN_DINAR"};
        currencyComboBox = new JComboBox<>(currencies);
        
        areaField = new JTextField(12);
        priceField = new JTextField(12);
        locationField = new JTextField(18);
        
        evaluateButton = new JButton("Evaluate Land");
        backButton = new JButton("Back to Search");
        logoutButton = new JButton("Logout");
        
        evaluateButton.setBackground(new Color(76, 175, 80));
        evaluateButton.setForeground(Color.WHITE);
        evaluateButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        backButton.setBackground(new Color(33, 150, 243));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        resultArea = new JTextArea(20, 60);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBackground(new Color(250, 250, 250));
        resultArea.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 245, 249));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 245, 249));
        
        JLabel titleLabel = new JLabel("Land Evaluation - TerraVest", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setBackground(new Color(240, 245, 249));
        logoutPanel.add(logoutButton);
        topPanel.add(logoutPanel, BorderLayout.SOUTH);
        
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Land Details"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Region:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(regionComboBox, gbc);
        
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Purpose:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(purposeComboBox, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Currency:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(currencyComboBox, gbc);
        
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(locationField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Area (sqm):"), gbc);
        gbc.gridx = 1;
        inputPanel.add(areaField, gbc);
        
        gbc.gridx = 2;
        inputPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(priceField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(evaluateButton);
        buttonPanel.add(backButton);
        inputPanel.add(buttonPanel, gbc);
        
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        resultScrollPane.setBorder(BorderFactory.createTitledBorder("Evaluation Results"));
        resultScrollPane.setPreferredSize(new Dimension(800, 350));
        
        add(topPanel, BorderLayout.NORTH);
        add(inputPanel, BorderLayout.CENTER);
        add(resultScrollPane, BorderLayout.SOUTH);
    }

    private void setupEventListeners() {
        evaluateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                evaluateLand();
            }
        });
        
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.showSearchScreen();
            }
        });
        
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                parent.logout();
            }
        });
    }

    private void evaluateLand() {
    if (areaField.getText().trim().isEmpty() || priceField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter both area and price.", 
                                    "Input Required", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    double area, price;
    try {
        area = Double.parseDouble(areaField.getText().trim());
        price = Double.parseDouble(priceField.getText().trim());
        
        if (area <= 0 || area > 100000) {
            JOptionPane.showMessageDialog(this, "Area must be between 0 and 100,000 sqm", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "Price must be greater than 0", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers for area and price.", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    String landId = "TEMP_" + System.currentTimeMillis();
    String region = (String) regionComboBox.getSelectedItem();
    String purpose = (String) purposeComboBox.getSelectedItem();
    String currency = (String) currencyComboBox.getSelectedItem();
    String location = locationField.getText().trim();
    
    Land landToEvaluate = new Land(landId, "Custom Land Evaluation", area, price, currency, region, location, purpose);
    
    SearchCriteria criteria = new SearchCriteria();
    criteria.setPurpose(purpose);
    criteria.setRegion(region);
    criteria.setCurrency(currency);
    
    EvaluationEngine.EvaluationResult result = evaluationEngine.evaluateLand(landToEvaluate, criteria);
    displayEvaluationResult(result);
    
    List<Land> allLands = FileHandler.searchLands(new SearchCriteria());
    List<Recommendation> suggestions = evaluationEngine.getAlternativeSuggestions(landToEvaluate, criteria, allLands);
    
    if (!suggestions.isEmpty()) {
        displayAlternativeSuggestions(suggestions);
    }
}

    private void displayEvaluationResult(EvaluationEngine.EvaluationResult result) {
    StringBuilder sb = new StringBuilder();
    sb.append("=== LAND EVALUATION REPORT ===\n\n");
    
    sb.append("LAND DETAILS:\n");
    sb.append("-------------\n");
    sb.append("Region: ").append(result.getLand().getRegion()).append("\n");
    sb.append("Location: ").append(result.getLand().getLocation()).append("\n");
    sb.append("Purpose: ").append(result.getLand().getPurpose()).append("\n");
    sb.append("Area: ").append(result.getLand().getArea()).append(" sqm\n");
    sb.append("Price: ").append(result.getLand().getPrice()).append(" ")
      .append(getCurrencySymbol(result.getLand().getCurrency())).append("\n\n");
    
    sb.append("EVALUATION RESULTS:\n");
    sb.append("------------------\n");
    sb.append("Suitability Score: ").append(String.format("%.1f/100", result.getScore())).append("\n");
    sb.append("Overall Verdict: ").append(result.isSuitable() ? "SUITABLE" : "NOT SUITABLE").append("\n\n");
    
    if (!result.getIssues().isEmpty()) {
        sb.append("ISSUES IDENTIFIED:\n");
        sb.append("-----------------\n");
        for (String issue : result.getIssues()) {
            sb.append("• ").append(issue).append("\n");
        }
        sb.append("\n");
    }
    
    if (result.isSuitable()) {
        sb.append("RECOMMENDATION:\n");
        sb.append("--------------\n");
        sb.append("This land appears to be a good match for your requirements.\n");
        sb.append("Consider proceeding with due diligence and legal verification.\n");
    } else {
        sb.append("RECOMMENDATION:\n");
        sb.append("--------------\n");
        sb.append("This land does not meet your requirements satisfactorily.\n");
        sb.append("Consider the alternative suggestions below or adjust your search criteria.\n");
    }
    
    resultArea.setText(sb.toString());
}

    private void displayAlternativeSuggestions(List<Recommendation> suggestions) {
        StringBuilder sb = new StringBuilder(resultArea.getText());
        sb.append("\n\nALTERNATIVE SUGGESTIONS:\n");
        sb.append("-----------------------\n");
        
        for (int i = 0; i < suggestions.size(); i++) {
            Recommendation rec = suggestions.get(i);
            Land land = rec.getSuggestedLand();
            sb.append("\n").append(i + 1).append(". ").append(land.getTitle()).append("\n");
            sb.append("   ID: ").append(land.getId()).append("\n");
            sb.append("   Owner Name: ").append(land.getOwnerName()).append("\n");
            sb.append("   Location: ").append(land.getLocation()).append(" (Region ").append(land.getRegion()).append(")\n");
            sb.append("   Area: ").append(land.getArea()).append(" sqm | Purpose: ").append(land.getPurpose()).append("\n");
            sb.append("   Price: ").append(land.getPrice()).append(" ").append(getCurrencySymbol(land.getCurrency())).append("\n");
            sb.append("   Match Score: ").append(String.format("%.1f%%", rec.getSimilarityScore() * 100)).append("\n");
            sb.append("   Reason: ").append(rec.getReason()).append("\n");
        }
        
        resultArea.setText(sb.toString());
    }

    private String getCurrencySymbol(String currency) {
        switch (currency) {
            case "DOLLAR": return "$";
            case "JORDANIAN_DINAR": return "JD";
            case "SHEKEL": return "₪";
            default: return "";
        }
    }

    public void refreshData() {
        areaField.setText("");
        priceField.setText("");
        locationField.setText("");
        resultArea.setText("");
        regionComboBox.setSelectedIndex(0);
        purposeComboBox.setSelectedIndex(0);
        currencyComboBox.setSelectedIndex(0);
    }
}

class AdminPanel extends JPanel {
    private TerraVestApp parent;
    
    private JTextField idField;
    private JTextField titleField;
    private JTextField areaField;
    private JTextField priceField;
    private JComboBox<String> currencyComboBox;
    private JComboBox<String> regionComboBox;
    private JTextField locationField;
    private JComboBox<String> purposeComboBox;
    private JComboBox<String> legalStatusComboBox;
    private JTextField ownerNameField;
    private JButton addLandButton;
    private JButton updateLandButton;
    private JButton clearButton;
    private JButton backButton;
    private JButton logoutButton;
    private JButton deleteLandButton;
    private JTable landsTable;
    private DefaultTableModel tableModel;

    public AdminPanel(TerraVestApp parent) {
        this.parent = parent;
        initializeComponents();
        setupLayout();
        setupEventListeners();
        loadLandsData();
    }

    private void initializeComponents() {
        idField = new JTextField(12);
        titleField = new JTextField(25);
        areaField = new JTextField(12);
        priceField = new JTextField(12);
        
        String[] currencies = {"SHEKEL", "DOLLAR", "JORDANIAN_DINAR"};
        currencyComboBox = new JComboBox<>(currencies);
        
        String[] regions = {"Ramallah", "Hebron", "Jenin", "Nablus", "Jerusalem", "Gaza", "Jericho", "Bethlehem"};
        regionComboBox = new JComboBox<>(regions);
        
        locationField = new JTextField(18);
        
        String[] purposes = {"residential", "commercial", "industrial", "agricultural"};
        purposeComboBox = new JComboBox<>(purposes);
        
        String[] legalStatuses = {"Approved", "Rejected"};
        legalStatusComboBox = new JComboBox<>(legalStatuses);
        
        ownerNameField = new JTextField(18);
        
        addLandButton = new JButton("Add Land");
        updateLandButton = new JButton("Update Land");
        clearButton = new JButton("Clear Form");
        backButton = new JButton("Back to Search");
        logoutButton = new JButton("Logout");
        deleteLandButton = new JButton("Delete Selected Lands");
        
        addLandButton.setBackground(new Color(76, 175, 80));
        addLandButton.setForeground(Color.WHITE);
        addLandButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        updateLandButton.setBackground(new Color(255, 152, 0));
        updateLandButton.setForeground(Color.WHITE);
        updateLandButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        clearButton.setBackground(new Color(158, 158, 158));
        clearButton.setForeground(Color.WHITE);
        clearButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        backButton.setBackground(new Color(33, 150, 243));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        logoutButton.setBackground(new Color(244, 67, 54));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        deleteLandButton.setBackground(new Color(244, 67, 54));
        deleteLandButton.setForeground(Color.WHITE);
        deleteLandButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        String[] columnNames = {"ID", "Title", "Area", "Price", "Currency", "Region", "Location", "Purpose", "Owner Name", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        landsTable = new JTable(tableModel);
        landsTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        landsTable.setGridColor(new Color(200, 200, 200));
        landsTable.setFont(new Font("Arial", Font.PLAIN, 12));
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 245, 249));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 245, 249));
        
        JLabel titleLabel = new JLabel("Admin Panel - Land Management", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setBackground(new Color(240, 245, 249));
        logoutPanel.add(logoutButton);
        topPanel.add(logoutPanel, BorderLayout.SOUTH);
        
        JPanel formPanel = createFormPanel();
        
        JScrollPane tableScrollPane = new JScrollPane(landsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Existing Lands"));
        tableScrollPane.setPreferredSize(new Dimension(800, 300));
        
        add(topPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(tableScrollPane, BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Land Management"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        addFormRow(formPanel, gbc, 0, "ID:", idField, "Title:", titleField);
        
        addFormRow(formPanel, gbc, 1, "Area (sqm):", areaField, "Price:", priceField);
        
        addFormRow(formPanel, gbc, 2, "Currency:", currencyComboBox, "Region:", regionComboBox);
        
        addFormRow(formPanel, gbc, 3, "Location:", locationField, "Purpose:", purposeComboBox);
        
        addFormRow(formPanel, gbc, 4, "Owner Name:", ownerNameField, "Legal Status:", legalStatusComboBox);
        
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = createButtonPanel();
        formPanel.add(buttonPanel, gbc);
        
        return formPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label1, Component comp1, String label2, Component comp2) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(label1), gbc);
        gbc.gridx = 1;
        panel.add(comp1, gbc);
        gbc.gridx = 2;
        panel.add(new JLabel(label2), gbc);
        gbc.gridx = 3;
        panel.add(comp2, gbc);
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(addLandButton);
        buttonPanel.add(updateLandButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(backButton);
        buttonPanel.add(deleteLandButton);
        return buttonPanel;
    }

    private void setupEventListeners() {
        addLandButton.addActionListener(e -> addLand());
        updateLandButton.addActionListener(e -> updateLand());
        clearButton.addActionListener(e -> clearForm());
        backButton.addActionListener(e -> parent.showSearchScreen());
        logoutButton.addActionListener(e -> parent.logout());
        deleteLandButton.addActionListener(e -> deleteSelectedLands());
        
        landsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedLandData();
            }
        });
    }

    private void loadSelectedLandData() {
        int selectedRow = landsTable.getSelectedRow();
        if (selectedRow != -1) {
            String landId = (String) tableModel.getValueAt(selectedRow, 0);
            Land land = FileHandler.getLandById(landId);
            if (land != null) {
                idField.setText(land.getId());
                titleField.setText(land.getTitle());
                areaField.setText(String.valueOf(land.getArea()));
                priceField.setText(String.valueOf(land.getPrice()));
                currencyComboBox.setSelectedItem(land.getCurrency());
                regionComboBox.setSelectedItem(land.getRegion());
                locationField.setText(land.getLocation());
                purposeComboBox.setSelectedItem(land.getPurpose());
                legalStatusComboBox.setSelectedItem(land.getLegalStatus());
                ownerNameField.setText(land.getOwnerName());
            }
        }
    }

    private void deleteSelectedLands() {
        int[] selectedRows = landsTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select at least one land to delete.", 
                                        "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        StringBuilder landsToDelete = new StringBuilder();
        for (int row : selectedRows) {
            String landId = (String) tableModel.getValueAt(row, 0);
            String landTitle = (String) tableModel.getValueAt(row, 1);
            landsToDelete.append("\n• ").append(landTitle).append(" (ID: ").append(landId).append(")");
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete the following lands?" + landsToDelete.toString(),
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int successCount = 0;
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                int row = selectedRows[i];
                String landId = (String) tableModel.getValueAt(row, 0);
                if (FileHandler.deleteLand(landId)) {
                    successCount++;
                }
            }
            
            JOptionPane.showMessageDialog(this, 
                String.format("Successfully deleted %d out of %d selected lands.", successCount, selectedRows.length),
                "Deletion Complete", JOptionPane.INFORMATION_MESSAGE);
            loadLandsData();
            clearForm();
        }
    }

    private void addLand() {
    if (!validateForm()) return;
    
    String landId = idField.getText().trim();
    String title = titleField.getText().trim();
    double area = Double.parseDouble(areaField.getText().trim());
    double price = Double.parseDouble(priceField.getText().trim());
    String currency = (String) currencyComboBox.getSelectedItem();
    String region = (String) regionComboBox.getSelectedItem();
    String location = locationField.getText().trim();
    String purpose = (String) purposeComboBox.getSelectedItem();
    String legalStatus = (String) legalStatusComboBox.getSelectedItem();
    String ownerName = ownerNameField.getText().trim();
    
    // Additional validation
    if (area <= 0 || area > 100000) {
        JOptionPane.showMessageDialog(this, "Area must be between 0 and 100,000 sqm", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (price <= 0) {
        JOptionPane.showMessageDialog(this, "Price must be greater than 0", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    Land newLand = new Land(landId, title, area, price, currency, region, location, purpose);
    newLand.setLegalStatus(legalStatus);
    newLand.setOwnerName(ownerName);
    
    FileHandler.addLand(newLand);
    JOptionPane.showMessageDialog(this, "Land added successfully!", 
                                "Success", JOptionPane.INFORMATION_MESSAGE);
    
    clearForm();
    loadLandsData();
}

    private void updateLand() {
    if (!validateForm()) return;
    
    String landId = idField.getText().trim();
    String title = titleField.getText().trim();
    double area = Double.parseDouble(areaField.getText().trim());
    double price = Double.parseDouble(priceField.getText().trim());
    String currency = (String) currencyComboBox.getSelectedItem();
    String region = (String) regionComboBox.getSelectedItem();
    String location = locationField.getText().trim();
    String purpose = (String) purposeComboBox.getSelectedItem();
    String legalStatus = (String) legalStatusComboBox.getSelectedItem();
    String ownerName = ownerNameField.getText().trim();
    
    if (area <= 0 || area > 100000) {
        JOptionPane.showMessageDialog(this, "Area must be between 0 and 100,000 sqm", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    if (price <= 0) {
        JOptionPane.showMessageDialog(this, "Price must be greater than 0", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    Land updatedLand = new Land(landId, title, area, price, currency, region, location, purpose);
    updatedLand.setLegalStatus(legalStatus);
    updatedLand.setOwnerName(ownerName);
    
    if (FileHandler.updateLand(updatedLand)) {
        JOptionPane.showMessageDialog(this, "Land updated successfully!", 
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        loadLandsData();
    } else {
        JOptionPane.showMessageDialog(this, "Land not found. Please check the ID.", 
                                    "Update Error", JOptionPane.ERROR_MESSAGE);
    }
}

    private boolean validateForm() {
    if (idField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty() || 
        areaField.getText().trim().isEmpty() || priceField.getText().trim().isEmpty() || 
        locationField.getText().trim().isEmpty() || ownerNameField.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all required fields.", 
                                    "Input Required", JOptionPane.WARNING_MESSAGE);
        return false;
    }
    
    try {
        double area = Double.parseDouble(areaField.getText().trim());
        double price = Double.parseDouble(priceField.getText().trim());
        
        if (area <= 0 || area > 100000) {
            JOptionPane.showMessageDialog(this, "Area must be between 0 and 100,000 sqm", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "Price must be greater than 0", 
                                        "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers for area and price.", 
                                    "Input Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }
    
    return true;
}

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        areaField.setText("");
        priceField.setText("");
        currencyComboBox.setSelectedIndex(0);
        regionComboBox.setSelectedIndex(0);
        locationField.setText("");
        purposeComboBox.setSelectedIndex(0);
        legalStatusComboBox.setSelectedIndex(0);
        ownerNameField.setText("");
    }

    private void loadLandsData() {
        tableModel.setRowCount(0);
        List<Land> lands = FileHandler.loadLands();
        
        for (Land land : lands) {
            Object[] row = {
                land.getId(),
                land.getTitle(),
                land.getArea() + " sqm",
                land.getPrice() + " " + getCurrencySymbol(land.getCurrency()),
                land.getCurrency(),
                land.getRegion(),
                land.getLocation(),
                land.getPurpose(),
                land.getOwnerName(),
                land.getLegalStatus()
            };
            tableModel.addRow(row);
        }
    }

    private String getCurrencySymbol(String currency) {
        switch (currency) {
            case "DOLLAR": return "$";
            case "JORDANIAN_DINAR": return "JD";
            case "SHEKEL": return "₪";
            default: return "";
        }
    }

    public void refreshData() {
        clearForm();
        loadLandsData();
    }
}