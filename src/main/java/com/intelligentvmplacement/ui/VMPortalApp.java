package com.intelligentvmplacement.ui;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.UserAccount;
import com.intelligentvmplacement.models.VMRequest;
import com.intelligentvmplacement.models.VirtualMachine;
import com.intelligentvmplacement.service.RequestManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VMPortalApp {

    // Modern Tech Slate & Indigo Design Palette
    private static final Color PRIMARY_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ACCENT_PRIMARY = new Color(79, 70, 229);
    private static final Color ACCENT_HOVER = new Color(67, 56, 202);
    private static final Color ACCENT_LIGHT = new Color(238, 242, 255);
    private static final Color DARK_HEADER_START = new Color(15, 23, 42);
    private static final Color DARK_HEADER_END = new Color(30, 41, 59);

    private final RequestManager requestManager = new RequestManager();

    private JFrame frame;
    private final CardLayout cards = new CardLayout();
    private JPanel cardPanel;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField signupUsernameField;
    private JPasswordField signupPasswordField;
    private JPasswordField signupConfirmPasswordField;
    private JTextField signupFullNameField;

    private UserAccount currentUser;

    private JTable userRequestTable;
    private DefaultTableModel userRequestModel;
    private JTextField titleField;
    private JTextField cpuField;
    private JTextField ramField;
    private JTextField storageField;
    private JTextField cacheField;
    private JLabel userWelcomeLabel;
    private JLabel userStatsLabel;

    private JTable pendingTable;
    private DefaultTableModel pendingModel;
    private JTable allUserTable;
    private DefaultTableModel allUserModel;
    private JLabel adminStatsLabel;

    public void start() {
        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            buildFrame();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private void buildFrame() {
        frame = new JFrame("Intelligent VM Placement Portal");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 680));
        frame.setContentPane(createRoot());
        Dimension screenSize = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds().getSize();
        frame.setSize(Math.min(1240, screenSize.width), Math.min(800, screenSize.height));
    }

    private JPanel createRoot() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PRIMARY_BG);

        root.add(createHeader(), BorderLayout.NORTH);

        cardPanel = new JPanel(cards);
        cardPanel.setOpaque(false);
        cardPanel.add(createLandingPanel(), "landing");
        cardPanel.add(createUserPanel(), "user");
        cardPanel.add(createAdminPanel(), "admin");
        root.add(cardPanel, BorderLayout.CENTER);

        cards.show(cardPanel, "landing");
        return root;
    }

    private JComponent createHeader() {
        GradientPanel header = new GradientPanel(DARK_HEADER_START, DARK_HEADER_END);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(16, 32, 16, 32));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));

        // Brand Icon Badge
        RoundedPanel iconBadge = new RoundedPanel(10, ACCENT_PRIMARY);
        iconBadge.setPreferredSize(new Dimension(38, 38));
        iconBadge.setLayout(new GridBagLayout());
        JLabel iconLabel = new JLabel("VM");
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconBadge.add(iconLabel);

        JPanel textStack = new JPanel();
        textStack.setOpaque(false);
        textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Intelligent VM Placement Portal");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel subtitle = new JLabel("Autonomous Workload Management & Real-Time Resource Optimization");
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        textStack.add(title);
        textStack.add(Box.createVerticalStrut(2));
        textStack.add(subtitle);

        titleBlock.add(iconBadge);
        titleBlock.add(textStack);

        header.add(titleBlock, BorderLayout.WEST);
        return header;
    }

    private JPanel createLandingPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(PRIMARY_BG);
        container.setBorder(new EmptyBorder(32, 32, 32, 32));

        JComponent loginCard = createLoginCard();
        loginCard.setPreferredSize(new Dimension(480, 460));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        container.add(loginCard, gbc);
        return container;
    }

    private JComponent createLoginCard() {
        RoundedPanel mainCard = new RoundedPanel(16, CARD_BG, BORDER_COLOR);
        mainCard.setLayout(new BorderLayout());
        mainCard.setBorder(new EmptyBorder(24, 28, 24, 28));

        CardLayout authCards = new CardLayout();
        JPanel authPanel = new JPanel(authCards);
        authPanel.setOpaque(false);

        // Header Switch Buttons
        JPanel switchPanel = new RoundedPanel(10, PRIMARY_BG);
        switchPanel.setLayout(new GridLayout(1, 2, 4, 4));
        switchPanel.setBorder(new EmptyBorder(4, 4, 4, 4));

        JButton loginTabBtn = new JButton("Sign In");
        JButton signupTabBtn = new JButton("Register");

        styleSegmentButton(loginTabBtn, true);
        styleSegmentButton(signupTabBtn, false);

        loginTabBtn.addActionListener(e -> {
            authCards.show(authPanel, "login");
            styleSegmentButton(loginTabBtn, true);
            styleSegmentButton(signupTabBtn, false);
        });

        signupTabBtn.addActionListener(e -> {
            authCards.show(authPanel, "signup");
            styleSegmentButton(loginTabBtn, false);
            styleSegmentButton(signupTabBtn, true);
        });

        switchPanel.add(loginTabBtn);
        switchPanel.add(signupTabBtn);

        authPanel.add(createLoginTab(), "login");
        authPanel.add(createSignupTab(), "signup");

        mainCard.add(switchPanel, BorderLayout.NORTH);
        mainCard.add(authPanel, BorderLayout.CENTER);

        return mainCard;
    }

    private void styleSegmentButton(JButton button, boolean active) {
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        button.setOpaque(true);
        if (active) {
            button.setBackground(CARD_BG);
            button.setForeground(ACCENT_PRIMARY);
        } else {
            button.setBackground(PRIMARY_BG);
            button.setForeground(TEXT_MUTED);
        }
    }

    private JComponent createLoginTab() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel heading = new JLabel("Welcome Back");
        heading.setForeground(TEXT_DARK);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        card.add(heading, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Enter your portal credentials to proceed.");
        sub.setForeground(TEXT_MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(sub, gbc);

        gbc.gridy++;
        card.add(Box.createVerticalStrut(10), gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        card.add(label("Username"), gbc);
        gbc.gridx = 1;
        usernameField = textField();
        card.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Password"), gbc);
        gbc.gridx = 1;
        passwordField = passwordField();
        card.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        card.add(Box.createVerticalStrut(10), gbc);

        gbc.gridy++;
        JButton loginButton = primaryButton("Sign In to Portal");
        loginButton.addActionListener(this::handleLogin);
        card.add(loginButton, gbc);

        return card;
    }

    private JComponent createSignupTab() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel heading = new JLabel("Create Account");
        heading.setForeground(TEXT_DARK);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        card.add(heading, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Register to submit and track VM requests.");
        sub.setForeground(TEXT_MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(sub, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        card.add(label("Full Name"), gbc);
        gbc.gridx = 1;
        signupFullNameField = textField();
        card.add(signupFullNameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Username"), gbc);
        gbc.gridx = 1;
        signupUsernameField = textField();
        card.add(signupUsernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Password"), gbc);
        gbc.gridx = 1;
        signupPasswordField = passwordField();
        card.add(signupPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Confirm Pass"), gbc);
        gbc.gridx = 1;
        signupConfirmPasswordField = passwordField();
        card.add(signupConfirmPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JButton signupButton = primaryButton("Create Account");
        signupButton.addActionListener(this::handleSignup);
        card.add(signupButton, gbc);

        return card;
    }

    private JComponent createUserPanel() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(PRIMARY_BG);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Top Banner Panel
        RoundedPanel top = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        top.setLayout(new BorderLayout());
        top.setBorder(new EmptyBorder(16, 20, 16, 20));

        userWelcomeLabel = new JLabel("Welcome back");
        userWelcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        userWelcomeLabel.setForeground(TEXT_DARK);

        userStatsLabel = new JLabel("Requests: 0 · Approved: 0 · Pending: 0");
        userStatsLabel.setForeground(TEXT_MUTED);
        userStatsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel topText = new JPanel();
        topText.setOpaque(false);
        topText.setLayout(new BoxLayout(topText, BoxLayout.Y_AXIS));
        topText.add(userWelcomeLabel);
        topText.add(Box.createVerticalStrut(4));
        topText.add(userStatsLabel);

        JButton logout = secondaryButton("Logout");
        logout.addActionListener(e -> showLanding());

        top.add(topText, BorderLayout.WEST);
        top.add(logout, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setOpaque(false);

        content.add(createUserFormCard(), BorderLayout.WEST);
        content.add(createUserTableCard(), BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        return root;
    }

    private JComponent createUserFormCard() {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(360, 0));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel title = new JLabel("Request a New VM");
        title.setForeground(TEXT_DARK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        card.add(title, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("Specify workload resource requirements.");
        sub.setForeground(TEXT_MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        card.add(sub, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        card.add(label("Request Title"), gbc);
        gbc.gridx = 1;
        titleField = textField();
        card.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("CPU Cores"), gbc);
        gbc.gridx = 1;
        cpuField = textField();
        card.add(cpuField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("RAM (GB)"), gbc);
        gbc.gridx = 1;
        ramField = textField();
        card.add(ramField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Storage (GB)"), gbc);
        gbc.gridx = 1;
        storageField = textField();
        card.add(storageField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(label("Cache (MB)"), gbc);
        gbc.gridx = 1;
        cacheField = textField();
        card.add(cacheField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        card.add(Box.createVerticalStrut(10), gbc);

        gbc.gridy++;
        JButton submit = primaryButton("Submit VM Request");
        submit.addActionListener(this::submitRequest);
        card.add(submit, gbc);

        return card;
    }

    private JComponent createUserTableCard() {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        card.setLayout(new BorderLayout(14, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("My VM Requests");
        title.setForeground(TEXT_DARK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton refresh = secondaryButton("↻ Refresh");
        refresh.addActionListener(e -> refreshUserDashboard());
        header.add(title, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);

        userRequestModel = new DefaultTableModel(new Object[]{"ID", "Title", "CPU", "RAM", "Storage", "Cache", "Status", "Host", "VM"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userRequestTable = createTable(userRequestModel, 6);
        card.add(new JScrollPane(userRequestTable), BorderLayout.CENTER);

        return card;
    }

    private JComponent createAdminPanel() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(PRIMARY_BG);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedPanel top = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        top.setLayout(new BorderLayout(16, 0));
        top.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Administrator Console");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);

        adminStatsLabel = new JLabel("Pending: 0 · Approved: 0 · Total Users: 0");
        adminStatsLabel.setForeground(TEXT_MUTED);
        adminStatsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel topText = new JPanel();
        topText.setOpaque(false);
        topText.setLayout(new BoxLayout(topText, BoxLayout.Y_AXIS));
        topText.add(title);
        topText.add(Box.createVerticalStrut(4));
        topText.add(adminStatsLabel);

        JButton dashboard = primaryButton("Placement Dashboard");
        dashboard.addActionListener(this::showPlacementDashboard);
        JButton logout = secondaryButton("Logout");
        logout.addActionListener(e -> showLanding());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(dashboard);
        actions.add(logout);

        top.add(topText, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Pending Requests", createPendingPanel());
        tabs.addTab("All User Requests", createUserDetailsPanel());
        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JComponent createPendingPanel() {
        RoundedPanel panel = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        panel.setLayout(new BorderLayout(14, 14));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Pending Requests Awaiting Approval");
        title.setForeground(TEXT_DARK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton approve = primaryButton("✓ Approve Selected");
        approve.addActionListener(this::approveSelectedRequest);
        JButton refresh = secondaryButton("↻ Refresh");
        refresh.addActionListener(e -> refreshAdminDashboard());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(refresh);
        actions.add(approve);

        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        pendingModel = new DefaultTableModel(new Object[]{"ID", "User", "Title", "CPU", "RAM", "Storage", "Cache", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        pendingTable = createTable(pendingModel, 7);
        panel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);
        return panel;
    }

    private JComponent createUserDetailsPanel() {
        RoundedPanel panel = new RoundedPanel(14, CARD_BG, BORDER_COLOR);
        panel.setLayout(new BorderLayout(14, 14));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("All User VM Allocations & History");
        title.setForeground(TEXT_DARK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton refresh = secondaryButton("↻ Refresh");
        refresh.addActionListener(e -> refreshAdminDashboard());
        JButton terminate = secondaryButton("⛔ Terminate VM");
        terminate.addActionListener(this::terminateSelectedRequest);
        JButton delete = secondaryButton("🗑 Delete Request");
        delete.addActionListener(this::deleteSelectedRequest);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(refresh);
        actions.add(terminate);
        actions.add(delete);

        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        allUserModel = new DefaultTableModel(new Object[]{"User", "Request ID", "Title", "Status", "Host", "VM"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        allUserTable = createTable(allUserModel, 3);

        panel.add(new JScrollPane(allUserTable), BorderLayout.CENTER);
        return panel;
    }

    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        UserAccount user = requestManager.authenticate(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(frame, "Invalid username or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentUser = user;
        if ("USER".equalsIgnoreCase(user.getRole())) {
            refreshUserDashboard();
            cards.show(cardPanel, "user");
        } else {
            refreshAdminDashboard();
            cards.show(cardPanel, "admin");
        }
    }

    private void handleSignup(ActionEvent event) {
        String fullName = signupFullNameField.getText().trim();
        String username = signupUsernameField.getText().trim();
        String password = new String(signupPasswordField.getPassword()).trim();
        String confirmPassword = new String(signupConfirmPasswordField.getPassword()).trim();

        if (fullName.isBlank()) {
            JOptionPane.showMessageDialog(frame, "Full name is required.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (username.isBlank()) {
            JOptionPane.showMessageDialog(frame, "Username is required.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(frame, "Username must be at least 3 characters long.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.isBlank()) {
            JOptionPane.showMessageDialog(frame, "Password is required.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 3) {
            JOptionPane.showMessageDialog(frame, "Password must be at least 3 characters long.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(frame, "Passwords do not match.", "Validation error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            UserAccount newUser = requestManager.createNewUser(username, password, fullName);
            if (newUser == null) {
                JOptionPane.showMessageDialog(frame, "Username already exists. Please choose a different one.", "Sign up failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            currentUser = newUser;
            clearSignupForm();
            JOptionPane.showMessageDialog(frame, "Account created successfully! Welcome, " + fullName + ".", "Success", JOptionPane.INFORMATION_MESSAGE);

            if ("USER".equalsIgnoreCase(newUser.getRole())) {
                refreshUserDashboard();
                cards.show(cardPanel, "user");
            } else {
                refreshAdminDashboard();
                cards.show(cardPanel, "admin");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error creating account: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearSignupForm() {
        signupFullNameField.setText("");
        signupUsernameField.setText("");
        signupPasswordField.setText("");
        signupConfirmPasswordField.setText("");
    }

    private void submitRequest(ActionEvent event) {
        if (currentUser == null) {
            return;
        }

        try {
            String title = titleField.getText().trim();
            double cpu = Double.parseDouble(cpuField.getText().trim());
            double ram = Double.parseDouble(ramField.getText().trim());
            double storage = Double.parseDouble(storageField.getText().trim());
            double cache = Double.parseDouble(cacheField.getText().trim());

            if (title.isBlank()) {
                throw new IllegalArgumentException("Request title is required.");
            }

            requestManager.createRequest(currentUser.getId(), currentUser.getUsername(), title, cpu, ram, storage, cache);
            titleField.setText("");
            cpuField.setText("");
            ramField.setText("");
            storageField.setText("");
            cacheField.setText("");

            refreshUserDashboard();
            JOptionPane.showMessageDialog(frame, "Request submitted successfully.", "Submitted", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter valid numeric values for CPU, RAM, Storage, and Cache.", "Invalid input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Missing data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void approveSelectedRequest(ActionEvent event) {
        int row = pendingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Select a pending request first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int requestId = Integer.parseInt(pendingModel.getValueAt(row, 0).toString());
        String note = JOptionPane.showInputDialog(frame, "Approval note:", "Approve Request", JOptionPane.QUESTION_MESSAGE);
        if (note == null) {
            return;
        }

        VMRequest approved = requestManager.approveRequest(requestId, note);
        if (approved == null) {
            JOptionPane.showMessageDialog(frame, "Request could not be approved.", "Approval failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        refreshAdminDashboard();
        JOptionPane.showMessageDialog(frame,
                "Approved. Host: " + (approved.getAssignedHost() != null ? approved.getAssignedHost().getName() : "Not assigned") +
                        " | VM: " + (approved.getAssignedVm() != null ? approved.getAssignedVm().getName() : "Not allocated"),
                "Approved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void terminateSelectedRequest(ActionEvent event) {
        int requestId = getSelectedRequestId();
        if (requestId < 0) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                frame,
                "Terminate the VM for request #" + requestId + "? Its host resources will be released.",
                "Confirm VM termination",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (!requestManager.terminateRequest(requestId)) {
                JOptionPane.showMessageDialog(frame, "Only an approved request can be terminated.", "Termination unavailable", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshAdminDashboard();
            JOptionPane.showMessageDialog(frame, "VM terminated and host resources released.", "VM terminated", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Termination failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedRequest(ActionEvent event) {
        int requestId = getSelectedRequestId();
        if (requestId < 0) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                frame,
                "Permanently delete request #" + requestId + "? This cannot be undone.",
                "Confirm request deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (!requestManager.deleteRequest(requestId)) {
                JOptionPane.showMessageDialog(frame, "The request no longer exists. Refresh the table and try again.", "Delete unavailable", JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshAdminDashboard();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(frame, ex.getMessage(), "Delete failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getSelectedRequestId() {
        int row = allUserTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(frame, "Select a request in the All User Requests table first.", "No selection", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        int modelRow = allUserTable.convertRowIndexToModel(row);
        return Integer.parseInt(allUserModel.getValueAt(modelRow, 1).toString());
    }

    private void showPlacementDashboard(ActionEvent event) {
        List<VirtualMachine> allocatedVms = new ArrayList<>();
        Map<VirtualMachine, HostMachine> placement = new LinkedHashMap<>();

        for (VMRequest request : requestManager.getRequests()) {
            if (!"APPROVED".equalsIgnoreCase(request.getStatus()) || request.getAssignedVm() == null) {
                continue;
            }
            VirtualMachine vm = request.getAssignedVm();
            allocatedVms.add(vm);
            placement.put(vm, request.getAssignedHost());
        }

        AllocationDashboard dashboard = new AllocationDashboard(
                allocatedVms, requestManager.getHosts(), placement);
        dashboard.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dashboard.showDashboard();
    }

    private void refreshUserDashboard() {
        if (currentUser == null || userRequestModel == null) {
            return;
        }

        List<VMRequest> requests = requestManager.getRequestsForUser(currentUser.getId());
        userRequestModel.setRowCount(0);

        int approved = 0;
        int pending = 0;
        for (VMRequest request : requests) {
            if ("APPROVED".equalsIgnoreCase(request.getStatus())) {
                approved++;
            } else if ("PENDING".equalsIgnoreCase(request.getStatus())) {
                pending++;
            }
            userRequestModel.addRow(new Object[]{
                    request.getRequestId(),
                    request.getRequestTitle(),
                    request.getCpuCores(),
                    request.getRamGb(),
                    request.getStorageGb(),
                    request.getCacheMb(),
                    request.getStatus(),
                    request.getAssignedHost() != null ? request.getAssignedHost().getName() : "Not assigned",
                    request.getAssignedVm() != null ? request.getAssignedVm().getName() : "Not allocated"
            });
        }

        userWelcomeLabel.setText("Welcome back, " + currentUser.getFullName());
        userStatsLabel.setText("Requests: " + requests.size() + " · Approved: " + approved + " · Pending: " + pending);
    }

    private void refreshAdminDashboard() {
        if (pendingModel == null || allUserModel == null) {
            return;
        }

        List<VMRequest> all = requestManager.getRequests();
        List<VMRequest> pending = requestManager.getPendingRequests();

        pendingModel.setRowCount(0);
        allUserModel.setRowCount(0);
        int approved = 0;
        for (VMRequest request : all) {
            if ("APPROVED".equalsIgnoreCase(request.getStatus())) {
                approved++;
            }

            allUserModel.addRow(new Object[]{
                    request.getUsername(),
                    request.getRequestId(),
                    request.getRequestTitle(),
                    request.getStatus(),
                    request.getAssignedHost() != null ? request.getAssignedHost().getName() : "Not assigned",
                    request.getAssignedVm() != null ? request.getAssignedVm().getName() : "Not allocated"
            });
        }

        for (VMRequest request : pending) {
            pendingModel.addRow(new Object[]{
                    request.getRequestId(),
                    request.getUsername(),
                    request.getRequestTitle(),
                    request.getCpuCores(),
                    request.getRamGb(),
                    request.getStorageGb(),
                    request.getCacheMb(),
                    request.getStatus()
            });
        }

        adminStatsLabel.setText("Pending: " + pending.size() + " · Approved: " + approved + " · Total Users: " + requestManager.getUsers().stream().filter(u -> "USER".equalsIgnoreCase(u.getRole())).count());
    }

    private void showLanding() {
        currentUser = null;
        cards.show(cardPanel, "landing");
        usernameField.setText("");
        passwordField.setText("");
        clearSignupForm();
    }

    private JTable createTable(DefaultTableModel model, int statusColumnIndex) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_DARK);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(TEXT_DARK);
        header.setBackground(new Color(248, 250, 252));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();
        defaultRenderer.setBorder(new EmptyBorder(0, 12, 0, 12));
        defaultRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == statusColumnIndex) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusBadgeRenderer());
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(defaultRenderer);
            }
        }
        return table;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_DARK);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private JTextField textField() {
        JTextField field = new JTextField(16);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private JPasswordField passwordField() {
        JPasswordField field = new JPasswordField(16);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 10, 8, 10)));
        return field;
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT_PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_PRIMARY);
            }
        });
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_BG);
        button.setForeground(TEXT_DARK);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 14, 8, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(226, 232, 240));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_BG);
            }
        });
        return button;
    }

    private void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    // Custom Rounded Glass/Card Panel Component
    private static class RoundedPanel extends JPanel {
        private final int cornerRadius;
        private final Color backgroundColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bg) {
            this(radius, bg, null);
        }

        public RoundedPanel(int radius, Color bg, Color border) {
            this.cornerRadius = radius;
            this.backgroundColor = bg;
            this.borderColor = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (backgroundColor != null) {
                g2.setColor(backgroundColor);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Custom Gradient Panel Component
    private static class GradientPanel extends JPanel {
        private final Color colorStart;
        private final Color colorEnd;
        private final int cornerRadius;

        public GradientPanel(Color start, Color end) {
            this(start, end, 0);
        }

        public GradientPanel(Color start, Color end, int radius) {
            this.colorStart = start;
            this.colorEnd = end;
            this.cornerRadius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, colorStart, getWidth(), getHeight(), colorEnd);
            g2.setPaint(gp);
            if (cornerRadius > 0) {
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
            } else {
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Custom Table Cell Renderer for Pill Badges (Status column)
    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));

            String status = value != null ? value.toString().toUpperCase() : "";
            if ("APPROVED".equals(status)) {
                label.setBackground(new Color(209, 250, 229)); // Soft Emerald
                label.setForeground(new Color(6, 95, 70));     // Dark Emerald
            } else if ("PENDING".equals(status)) {
                label.setBackground(new Color(254, 243, 199)); // Soft Amber
                label.setForeground(new Color(146, 64, 14));    // Dark Amber
            } else if ("TERMINATED".equals(status) || "REJECTED".equals(status)) {
                label.setBackground(new Color(254, 226, 226)); // Soft Red
                label.setForeground(new Color(153, 27, 27));    // Dark Red
            } else {
                label.setBackground(new Color(241, 245, 249));
                label.setForeground(new Color(71, 85, 105));
            }
            label.setOpaque(true);
            label.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            return label;
        }
    }
}
