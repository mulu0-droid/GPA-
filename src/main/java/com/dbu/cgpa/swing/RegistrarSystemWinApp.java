package com.dbu.cgpa.swing;

import com.dbu.cgpa.AdminCredentials;
import com.dbu.cgpa.App;
import com.dbu.cgpa.model.GradeScale;
import com.dbu.cgpa.student.JdbcStudentRepository;
import com.dbu.cgpa.student.RegistrationException;
import com.dbu.cgpa.student.StudentDatabaseConfig;
import com.dbu.cgpa.student.StudentPhotoValidator;
import com.dbu.cgpa.student.StudentRegistrationService;
import com.dbu.cgpa.student.StudentRepository;
import com.dbu.cgpa.student.StudentRepositoryProvider;
import com.dbu.cgpa.student.StudentSummary;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.ExecutionException;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public final class RegistrarSystemWinApp extends JFrame {
    private static final String FACULTY = "faculty";
    private static final String DEPARTMENT = "department";
    private static final String FIELD_OF_STUDY = "field-of-study";
    private static final String PROGRAM = "program";
    private static final String STUDY_PROGRAM = "study-program";
    private static final String ADMISSION_PROGRAM = "admission-program";
    private static final String STUDENT = "student";
    private static final String EMPLOYEE = "employee";
    private static final String DEFAULT_DATABASE_URL =
            "jdbc:mysql://localhost:3306/dbu_registrar?connectTimeout=5000&socketTimeout=10000&serverTimezone=UTC";

    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color BLUE_HOVER = new Color(29, 78, 216);
    private static final Color PAGE_BACKGROUND = new Color(248, 250, 252);
    private static final Color MUTED = new Color(100, 116, 139);

    private static final DateTimeFormatter CLOCK_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy h:mm a");

    private final Preferences preferences = Preferences.userNodeForPackage(App.class);
    private final StudentAcademicService academicService = new StudentAcademicService();
    private volatile StudentRepository studentRepository;
    private StudentDatabaseConfig databaseConfig;
    private RegistrarStore store;
    private JPanel workspace;
    private String loggedInUsername;
    private JLabel clockLabel;
    private Timer clockTimer;
    private DefaultTableModel inlineTableModel;
    private String inlineTableType;

    private RegistrarSystemWinApp() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 720);
        setLocationRelativeTo(null);
        showInitialScreen();
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            new RegistrarSystemWinApp().setVisible(true);
        });
    }

    private void showInitialScreen() {
        showAuthenticationScreen(!AdminCredentials.isConfigured(preferences));
    }

    private void showAuthenticationScreen(boolean setupRequired) {
        setJMenuBar(null);
        setTitle(setupRequired
                ? "Registrar Information System - Admin Setup"
                : "Registrar Information System - Login");
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2, 24, 0));
        root.setBorder(new EmptyBorder(28, 32, 28, 32));
        root.setBackground(PAGE_BACKGROUND);

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(new Color(226, 232, 240));
        JLabel brandLabel = new JLabel("<html><div style='text-align:center'>DBU<br><br>"
                + "Registrar<br>Information System</div></html>", SwingConstants.CENTER);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brandLabel.setForeground(NAVY);
        brand.add(brandLabel);
        root.add(brand);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(22, 24, 22, 24)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);
        JLabel title = new JLabel(setupRequired ? "Set Up Administrator Login" : "Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(NAVY);
        card.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 10);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(usernameLabel, gbc);

        JTextField usernameField = new JTextField();
        styleInput(usernameField);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel(setupRequired ? "Choose password:" : "Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0;
        card.add(passwordLabel, gbc);

        JPasswordField passwordField = new JPasswordField();
        styleInput(passwordField);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(passwordField, gbc);

        JPasswordField confirmField = null;
        if (setupRequired) {
            JLabel confirmLabel = new JLabel("Confirm password:");
            confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            gbc.gridy++;
            gbc.gridx = 0;
            gbc.weightx = 0;
            card.add(confirmLabel, gbc);

            confirmField = new JPasswordField();
            styleInput(confirmField);
            gbc.gridx = 1;
            gbc.weightx = 1;
            card.add(confirmField, gbc);
        }

        JLabel feedback = new JLabel(" ");
        feedback.setForeground(new Color(185, 28, 28));
        feedback.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedback.setBorder(new EmptyBorder(8, 0, 4, 0));
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        card.add(feedback, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton cancelButton = createButton("Cancel", new Color(241, 245, 249), NAVY);
        cancelButton.addActionListener(event -> dispatchEvent(
                new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
        JButton submitButton = createButton(
                setupRequired ? "Save Admin Login" : "Login", BLUE, Color.WHITE);
        submitButton.setDefaultCapable(true);
        if (setupRequired) {
            JPasswordField finalConfirmField = confirmField;
            submitButton.addActionListener(event -> attemptSetup(
                    usernameField, passwordField, finalConfirmField, feedback));
        } else {
            submitButton.addActionListener(event -> attemptLogin(usernameField, passwordField, feedback));
        }
        buttons.add(submitButton);
        buttons.add(cancelButton);
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(buttons, gbc);
        root.add(card);

        setContentPane(root);
        getRootPane().setDefaultButton(submitButton);
        setSize(setupRequired ? 850 : 820, setupRequired ? 440 : 400);
        setLocationRelativeTo(null);
        usernameField.requestFocusInWindow();
        if (clockTimer != null) {
            clockTimer.stop();
        }
    }

    private void attemptSetup(
            JTextField usernameField,
            JPasswordField passwordField,
            JPasswordField confirmField,
            JLabel feedback) {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmation = confirmField.getPassword();
        passwordField.setText("");
        confirmField.setText("");
        try {
            if (username.isEmpty()) {
                feedback.setText("Enter an administrator username.");
                return;
            }
            if (password.length < 8) {
                feedback.setText("Use a password with at least 8 characters.");
                return;
            }
            if (!Arrays.equals(password, confirmation)) {
                feedback.setText("The passwords do not match.");
                return;
            }
            AdminCredentials.save(preferences, username, password);
            preferences.flush();
            showMainWindow(username);
        } catch (GeneralSecurityException | BackingStoreException e) {
            feedback.setText("Could not save the admin login: " + e.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void attemptLogin(JTextField usernameField, JPasswordField passwordField, JLabel feedback) {
        char[] password = passwordField.getPassword();
        passwordField.setText("");
        boolean valid;
        try {
            valid = AdminCredentials.matches(preferences, usernameField.getText().trim(), password);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            feedback.setText("Could not verify the administrator login: " + e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
        }
        if (!valid) {
            feedback.setText("Invalid username or password.");
            return;
        }

        showMainWindow(AdminCredentials.getUsername(preferences));
    }

    private void showMainWindow(String username) {
        try {
            if (databaseConfig == null) {
                try {
                    databaseConfig = StudentDatabaseConfig.fromEnvironment();
                } catch (IllegalStateException e) {
                    databaseConfig = promptForDatabaseConfig();
                }
            }
            if (databaseConfig == null) {
                showAuthenticationScreen(false);
                return;
            }
            try (Connection connection = databaseConfig.openConnection()) {
                if (!connection.isValid(2)) {
                    throw new SQLException("The MySQL server did not validate the connection.");
                }
            }
            if (store == null) {
                RegistrarStore loadedStore = new JdbcRegistrarStore(databaseConfig);
                seedProgramOptions(loadedStore);
                store = loadedStore;
            }
        } catch (SQLException | IllegalStateException e) {
            databaseConfig = null;
            studentRepository = null;
            JOptionPane.showMessageDialog(
                    this,
                    "Could not initialize the registrar database: " + e.getMessage(),
                    "Registrar Data Error",
                    JOptionPane.ERROR_MESSAGE);
            showAuthenticationScreen(false);
            return;
        }
        loggedInUsername = username;
        setTitle("Registrar Information System");
        setResizable(true);
        setJMenuBar(createMenuBar());

        JPanel shell = new JPanel(new BorderLayout());
        workspace = new JPanel(new BorderLayout());
        workspace.setBackground(Color.WHITE);
        workspace.add(createDashboardPage(), BorderLayout.CENTER);
        shell.add(workspace, BorderLayout.CENTER);
        shell.add(createStatusBar(), BorderLayout.SOUTH);
        setContentPane(shell);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        if (clockTimer != null) {
            clockTimer.stop();
        }
        clockTimer = new Timer(1000, event -> clockLabel.setText(LocalDateTime.now().format(CLOCK_FORMAT)));
        clockTimer.start();
    }

    private StudentDatabaseConfig promptForDatabaseConfig() {
        JTextField urlField = new JTextField(DEFAULT_DATABASE_URL);
        JTextField usernameField = new JTextField("root");
        JPasswordField passwordField = new JPasswordField();

        JPanel fields = new JPanel(new GridLayout(0, 2, 8, 6));
        fields.add(new JLabel("MySQL JDBC URL:"));
        fields.add(urlField);
        fields.add(new JLabel("MySQL username:"));
        fields.add(usernameField);
        fields.add(new JLabel("MySQL password:"));
        fields.add(passwordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "MySQL Database Connection",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        char[] password = passwordField.getPassword();
        passwordField.setText("");
        try {
            return new StudentDatabaseConfig(
                    urlField.getText().trim(),
                    usernameField.getText().trim(),
                    new String(password));
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Invalid Database Settings", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Color.WHITE);

        JMenu file = createMenu("File");
        addMenuItem(file, "Exit", () -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
        bar.add(file);

        JMenu organization = createMenu("Organization");
        addMenuItem(organization, "New Faculty", () -> showRecordForm(FACULTY));
        addMenuItem(organization, "New Department", () -> showRecordForm(DEPARTMENT));
        addMenuItem(organization, "New Field of Study", () -> showRecordForm(FIELD_OF_STUDY));
        addMenuItem(organization, "New Program", () -> showRecordForm(PROGRAM));
        organization.addSeparator();
        addMenuItem(organization, "Faculty List", () -> showRecordList(FACULTY));
        addMenuItem(organization, "Department List", () -> showRecordList(DEPARTMENT));
        addMenuItem(organization, "Field of Study List", () -> showRecordList(FIELD_OF_STUDY));
        addMenuItem(organization, "Program List", () -> showRecordList(PROGRAM));
        bar.add(organization);

        JMenu student = createMenu("Student");
        addMenuItem(student, "Register Student", () -> showRecordForm(STUDENT));
        addMenuItem(student, "Student List", () -> showRecordList(STUDENT));
        addMenuItem(student, "Record Student Grades", () -> showRecordList(STUDENT));
        student.addSeparator();
        addMenuItem(student, "CGPA Calculator", this::openCalculator);
        bar.add(student);
        JMenu employee = createMenu("Employee");
        addMenuItem(employee, "Register Employee", () -> showRecordForm(EMPLOYEE));
        addMenuItem(employee, "Employee List", () -> showRecordList(EMPLOYEE));
        bar.add(employee);
        addUnspecifiedMenu(bar, "Section", "Create Section", "Assign Student", "Assign Instructor", "Section List");
        addUnspecifiedMenu(bar, "Assessment",
                "Assessment Weight", "Assessment Entry", "Assessment Summary",
                "Assessment Submission", "Assessment Approval");
        addUnspecifiedMenu(bar, "Account", "Create Account", "Assign Role", "Manage Account", "Manage Role");
        JMenu setting = createMenu("Setting");
        addMenuItem(setting, "Academic Calendar", () -> showModulePage("Academic Calendar"));
        addMenuItem(setting, "Admission Type", () -> showRecordForm(ADMISSION_PROGRAM));
        addMenuItem(setting, "Program Type", () -> showRecordForm(STUDY_PROGRAM));
        bar.add(setting);
        addUnspecifiedMenu(bar, "Report",
                "Course List", "Registration Slip", "Grade Report",
                "Student Status", "Transcript", "Academic Stat");
        JMenu help = createMenu("Help");
        addMenuItem(help, "Content", () -> showModulePage("Help Content"));
        addMenuItem(help, "About", () -> showModulePage("About Registrar Information System"));
        bar.add(help);
        return bar;
    }

    private JMenu createMenu(String title) {
        JMenu menu = new JMenu(title);
        menu.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        menu.setForeground(NAVY);
        return menu;
    }

    private void addUnspecifiedMenu(JMenuBar bar, String menuTitle, String... items) {
        JMenu menu = createMenu(menuTitle);
        addUnspecifiedMenuItems(menu, items);
        bar.add(menu);
    }

    private void addUnspecifiedMenuItems(JMenu menu, String... items) {
        for (String item : items) {
            addMenuItem(menu, item, () -> showModulePage(item));
        }
    }

    private void addMenuItem(JMenu menu, String title, Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setBackground(Color.WHITE);
        item.setForeground(NAVY);
        item.setOpaque(true);
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                item.setBackground(new Color(219, 234, 254));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                item.setBackground(Color.WHITE);
            }
        });
        item.addActionListener(event -> action.run());
        menu.add(item);
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(16, 16));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(36, 44, 36, 44));
        JLabel title = new JLabel("Registrar Information System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(NAVY);
        JLabel subtitle = new JLabel("Welcome, " + loggedInUsername + ". Choose a module from the menu.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 8));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        page.add(heading, BorderLayout.NORTH);

        JPanel shortcuts = new JPanel(new GridLayout(2, 2, 14, 14));
        shortcuts.setOpaque(false);
        shortcuts.add(createShortcut("New Faculty", () -> showRecordForm(FACULTY)));
        shortcuts.add(createShortcut("Register Student", () -> showRecordForm(STUDENT)));
        shortcuts.add(createShortcut("Register Employee", () -> showRecordForm(EMPLOYEE)));
        shortcuts.add(createShortcut("Student List / Grades", () -> showRecordList(STUDENT)));
        page.add(shortcuts, BorderLayout.CENTER);
        return page;
    }

    private JButton createShortcut(String title, Runnable action) {
        JButton button = createButton(title, new Color(239, 246, 255), new Color(30, 64, 175));
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.addActionListener(event -> action.run());
        return button;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout(12, 0));
        statusBar.setBackground(new Color(241, 245, 249));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(203, 213, 225)),
                new EmptyBorder(6, 12, 6, 12)));
        JLabel userLabel = new JLabel("User  " + loggedInUsername);
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusBar.add(userLabel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        clockLabel = new JLabel(LocalDateTime.now().format(CLOCK_FORMAT));
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton logoutButton = createButton("Log Out", new Color(226, 232, 240), NAVY);
        logoutButton.addActionListener(event -> logout());
        right.add(clockLabel);
        right.add(logoutButton);
        statusBar.add(right, BorderLayout.EAST);
        return statusBar;
    }

    private void logout() {
        try {
            preferences.putBoolean("admin.login.remembered", false);
            preferences.flush();
            showAuthenticationScreen(false);
        } catch (BackingStoreException e) {
            JOptionPane.showMessageDialog(this, "Could not log out cleanly: " + e.getMessage(),
                    "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void seedProgramOptions(RegistrarStore target) throws SQLException {
        if (target.list(STUDY_PROGRAM).isEmpty()) {
            target.add(new RegistrarRecord(STUDY_PROGRAM, List.of("Diploma", "Diploma Degree")));
            target.add(new RegistrarRecord(STUDY_PROGRAM, List.of("Degree", "1st degree program")));
            target.add(new RegistrarRecord(STUDY_PROGRAM, List.of("Master", "2nd Degree Program")));
        }
        if (target.list(ADMISSION_PROGRAM).isEmpty()) {
            target.add(new RegistrarRecord(ADMISSION_PROGRAM, List.of("Regular", "Regular Class")));
            target.add(new RegistrarRecord(ADMISSION_PROGRAM, List.of("Extension", "Weekend and Night Class")));
            target.add(new RegistrarRecord(
                    ADMISSION_PROGRAM, List.of("Distance", "Continuous and Distance Program")));
        }
    }

    private void showRecordForm(String type) {
        if (STUDENT.equals(type)) {
            showStudentRegistrationForm();
            return;
        }
        inlineTableModel = null;
        inlineTableType = null;
        String title = typeTitle(type);
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(createPageHeader("New " + title, this::showDashboard), BorderLayout.NORTH);

        FormBuilder form = new FormBuilder();
        List<Integer> required = new ArrayList<>();
        switch (type) {
            case FACULTY -> {
                required.add(form.text("Name"));
                form.text("Phone");
                form.text("Fax");
            }
            case DEPARTMENT -> {
                form.combo("Faculty/College", FACULTY, 0, "- Select Faculty -");
                required.add(0);
                required.add(form.text("Department"));
                form.text("Phone");
                form.text("Fax");
            }
            case FIELD_OF_STUDY -> {
                JComboBox<String> faculty = form.combo("College/Faculty", FACULTY, 0, "- Select Faculty -");
                form.linkedCombo("Department", DEPARTMENT, 1, "- Select Department -", faculty, 0, null, -1);
                required.add(0);
                required.add(1);
                required.add(form.text("Field of Study"));
                form.area("Description");
            }
            case PROGRAM -> {
                JComboBox<String> faculty = form.combo("College/Faculty", FACULTY, 0, "- Select Faculty -");
                JComboBox<String> department = form.linkedCombo(
                        "Department", DEPARTMENT, 1, "- Select Department -", faculty, 0, null, -1);
                form.linkedCombo("Field of Study", FIELD_OF_STUDY, 2, "- Select Field of Study -",
                        faculty, 0, department, 1);
                form.combo("Study Program", STUDY_PROGRAM, 0, "- Select Program -");
                form.combo("Admission Program", ADMISSION_PROGRAM, 0, "- Select Admission Program -");
                required.addAll(List.of(0, 1, 2, 3, 4));
            }
            case STUDY_PROGRAM -> {
                required.add(form.text("Study Program"));
                form.area("Description");
            }
            case ADMISSION_PROGRAM -> {
                required.add(form.text("Admission Program"));
                form.area("Description");
            }
            case EMPLOYEE -> {
                required.add(form.text("Employee ID"));
                required.add(form.text("Full Name"));
                required.add(form.text("Role"));
                form.text("Phone (optional)");
            }
            default -> throw new IllegalArgumentException("Unknown registrar form: " + type);
        }

        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(14, 18, 14, 18)));
        formPanel.add(form.panel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        actions.setOpaque(false);
        JButton save = createButton("Save", BLUE, Color.WHITE);
        save.addActionListener(event -> saveRecord(type, form, required));
        JButton clear = createButton("Clear", new Color(241, 245, 249), NAVY);
        clear.addActionListener(event -> form.clear());
        JButton back = createButton("Back", new Color(226, 232, 240), NAVY);
        back.addActionListener(event -> showDashboard());
        actions.add(save);
        actions.add(clear);
        actions.add(back);
        formPanel.add(actions, BorderLayout.SOUTH);

        page.add(formPanel, BorderLayout.CENTER);
        if (PROGRAM.equals(type) || STUDY_PROGRAM.equals(type) || ADMISSION_PROGRAM.equals(type)) {
            inlineTableModel = tableModel(type);
            inlineTableType = type;
            JTable table = createTable(inlineTableModel);
            page.add(new JScrollPane(table), BorderLayout.SOUTH);
        }
        showPage(page);
    }

    private void showStudentRegistrationForm() {
        inlineTableModel = null;
        inlineTableType = null;
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(createPageHeader("Register Student", this::showDashboard), BorderLayout.NORTH);

        FormBuilder form = new FormBuilder();
        form.text("Student ID");
        form.text("Full Name");
        form.text("Email Address");
        form.text("Phone Number");
        form.combo("Department", DEPARTMENT, 1, "- Select Department -");
        JPasswordField password = new JPasswordField();
        styleInput(password);
        form.addInput("Password", password);
        JPasswordField confirmation = new JPasswordField();
        styleInput(confirmation);
        form.addInput("Confirm Password", confirmation);

        byte[][] selectedPhoto = {null};
        JLabel photoPreview = new JLabel("No photo selected", SwingConstants.CENTER);
        photoPreview.setPreferredSize(new Dimension(150, 130));
        photoPreview.setBorder(new LineBorder(new Color(203, 213, 225), 1, true));
        JLabel photoFileName = new JLabel("Photo is optional (PNG/JPEG, up to 5 MB).");
        JButton choosePhoto = createButton("Choose Photo", new Color(219, 234, 254), NAVY);
        choosePhoto.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Image files (PNG, JPEG)", "png", "jpg", "jpeg"));
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            try {
                byte[] photo = StudentPhotoValidator.read(chooser.getSelectedFile().toPath());
                BufferedImage image = StudentPhotoValidator.decode(photo);
                Image preview = image.getScaledInstance(140, 120, Image.SCALE_SMOOTH);
                selectedPhoto[0] = photo;
                photoPreview.setText("");
                photoPreview.setIcon(new ImageIcon(preview));
                photoFileName.setText(chooser.getSelectedFile().getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Choose a valid PNG or JPEG photo up to 5 MB.",
                        "Invalid Photo", JOptionPane.WARNING_MESSAGE);
            }
        });
        JPanel photoPanel = new JPanel(new BorderLayout(10, 4));
        photoPanel.setOpaque(false);
        photoPanel.add(photoPreview, BorderLayout.WEST);
        JPanel photoActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        photoActions.setOpaque(false);
        photoActions.add(choosePhoto);
        photoActions.add(photoFileName);
        photoPanel.add(photoActions, BorderLayout.CENTER);
        form.addInput("Student Photo (optional)", photoPanel);

        JLabel passwordHint = new JLabel(
                "Password: 8+ characters with uppercase, lowercase, a number, and a special character.");
        passwordHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        passwordHint.setForeground(MUTED);

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(12, 16, 12, 16)));
        formPanel.add(form.panel, BorderLayout.CENTER);
        formPanel.add(passwordHint, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton save = createButton("Register Student", BLUE, Color.WHITE);
        JButton clear = createButton("Clear Form", new Color(241, 245, 249), NAVY);
        JButton back = createButton("Back", new Color(226, 232, 240), NAVY);
        clear.addActionListener(event -> {
            form.clear();
            selectedPhoto[0] = null;
            photoPreview.setIcon(null);
            photoPreview.setText("No photo selected");
            photoFileName.setText("Photo is optional (PNG/JPEG, up to 5 MB).");
        });
        back.addActionListener(event -> showDashboard());
        actions.add(save);
        actions.add(clear);
        actions.add(back);

        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.setOpaque(false);
        body.add(formPanel, BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        save.addActionListener(event -> registerStudent(
                form, password, confirmation, selectedPhoto, photoPreview, photoFileName, save, body));
        page.add(body, BorderLayout.CENTER);
        showPage(page);
    }

    private void registerStudent(
            FormBuilder form,
            JPasswordField password,
            JPasswordField confirmation,
            byte[][] selectedPhoto,
            JLabel photoPreview,
            JLabel photoFileName,
            JButton saveButton,
            JPanel formPanel) {
        String studentId = ((JTextField) form.inputs.get(0)).getText();
        String fullName = ((JTextField) form.inputs.get(1)).getText();
        String email = ((JTextField) form.inputs.get(2)).getText();
        String phone = ((JTextField) form.inputs.get(3)).getText();
        JComboBox<?> departmentInput = (JComboBox<?>) form.inputs.get(4);
        Object selectedDepartment = departmentInput.getSelectedIndex() > 0
                ? departmentInput.getSelectedItem() : null;
        String department = selectedDepartment == null ? "" : selectedDepartment.toString();
        char[] passwordChars = password.getPassword();
        char[] confirmationChars = confirmation.getPassword();
        byte[] photo = selectedPhoto[0] == null ? null : selectedPhoto[0].clone();

        saveButton.setEnabled(false);
        setComponentsEnabled(formPanel, false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    StudentRepositoryProvider repositoryProvider =
                            RegistrarSystemWinApp.this::getStudentRepository;
                    new StudentRegistrationService(repositoryProvider).register(
                            studentId,
                            fullName,
                            email,
                            phone,
                            department,
                            passwordChars,
                            confirmationChars,
                            photo,
                            availableDepartmentNames());
                    return null;
                } finally {
                    Arrays.fill(passwordChars, '\0');
                    Arrays.fill(confirmationChars, '\0');
                    if (photo != null) {
                        Arrays.fill(photo, (byte) 0);
                    }
                }
            }

            @Override
            protected void done() {
                setComponentsEnabled(formPanel, true);
                saveButton.setEnabled(true);
                try {
                    get();
                    form.clear();
                    selectedPhoto[0] = null;
                    photoPreview.setIcon(null);
                    photoPreview.setText("No photo selected");
                    photoFileName.setText("Photo is optional (PNG/JPEG, up to 5 MB).");
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this, "Registration successful!",
                            "Student Registered", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                            "Registration was interrupted. Please try again.",
                            "Registration Error", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String message = cause instanceof RegistrationException registrationException
                            ? registrationException.getMessage()
                            : "Could not complete student registration. Please try again.";
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this, message,
                            "Registration Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private List<String> availableDepartmentNames() throws SQLException {
        TreeSet<String> departments = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (RegistrarRecord record : store.list(DEPARTMENT)) {
            if (record.fields().size() > 1 && !record.fields().get(1).isBlank()) {
                departments.add(record.fields().get(1).trim());
            }
        }
        return List.copyOf(departments);
    }

    private StudentRepository getStudentRepository() throws RegistrationException {
        StudentRepository current = studentRepository;
        if (current != null) {
            return current;
        }
        synchronized (this) {
            if (studentRepository == null) {
                if (databaseConfig == null) {
                    throw new RegistrationException(
                            RegistrationException.Code.DATABASE_CONFIGURATION,
                            new IllegalStateException("The MySQL database is not configured."));
                }
                studentRepository = new JdbcStudentRepository(databaseConfig);
            }
            return studentRepository;
        }
    }

    private static void setComponentsEnabled(Container container, boolean enabled) {
        for (Component component : container.getComponents()) {
            component.setEnabled(enabled);
            if (component instanceof Container child) {
                setComponentsEnabled(child, enabled);
            }
        }
    }

    private void saveRecord(String type, FormBuilder form, List<Integer> required) {
        List<String> values = form.values();
        for (int index : required) {
            if (values.get(index).isBlank()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Complete the required field: " + form.labels.get(index) + ".",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                form.inputs.get(index).requestFocusInWindow();
                return;
            }
        }

        try {
            if ((STUDENT.equals(type) || EMPLOYEE.equals(type))
                    && store.list(type).stream().anyMatch(record -> !record.fields().isEmpty()
                    && record.fields().get(0).equalsIgnoreCase(values.get(0)))) {
                JOptionPane.showMessageDialog(this, typeTitle(type) + " ID already exists.",
                        "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                form.inputs.get(0).requestFocusInWindow();
                return;
            }
            store.add(new RegistrarRecord(type, values));
            if (type.equals(inlineTableType) && inlineTableModel != null) {
                populateTable(inlineTableModel, type);
            }
            JOptionPane.showMessageDialog(this, typeTitle(type) + " saved successfully.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
            form.clear();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save the record in the database: " + e.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStudentList() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(createPageHeader("Student List and Academic Status", this::showDashboard), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Email", "Phone", "Department", "Photo",
                        "Credits", "CGPA", "Academic Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = createTable(model);
        JLabel loading = new JLabel("Loading students from MySQL...");
        loading.setBorder(new EmptyBorder(2, 4, 2, 4));
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(loading, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton register = createButton("Register Student", BLUE, Color.WHITE);
        register.addActionListener(event -> showRecordForm(STUDENT));
        JButton grades = createButton("Record Grades / View CGPA", new Color(219, 234, 254), NAVY);
        grades.addActionListener(event -> openSelectedStudentGrades(table));
        JButton viewPhoto = createButton("View Photo", new Color(219, 234, 254), NAVY);
        viewPhoto.addActionListener(event -> viewSelectedStudentPhoto(table));
        JButton remove = createButton("Remove Student", new Color(254, 226, 226),
                new Color(153, 27, 27));
        remove.addActionListener(event -> removeSelectedStudent(table));
        JButton back = createButton("Back", new Color(226, 232, 240), NAVY);
        back.addActionListener(event -> showDashboard());
        actions.add(register);
        actions.add(grades);
        actions.add(viewPhoto);
        actions.add(remove);
        actions.add(back);
        page.add(actions, BorderLayout.SOUTH);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    openSelectedStudentGrades(table);
                }
            }
        });
        showPage(page);

        new SwingWorker<List<StudentSummary>, Void>() {
            @Override
            protected List<StudentSummary> doInBackground() throws Exception {
                return getStudentRepository().findAll();
            }

            @Override
            protected void done() {
                try {
                    List<StudentSummary> students = get();
                    model.setRowCount(0);
                    for (StudentSummary student : students) {
                        StudentAcademicService.AcademicSummary summary =
                                academicService.summaryFor(store, student.studentId());
                        model.addRow(new Object[]{
                                student.studentId(),
                                student.fullName(),
                                student.email(),
                                student.phoneNumber(),
                                student.department(),
                                student.hasPhoto() ? "Available" : "None",
                                summary.totalCredits(),
                                summary.courseCount() == 0 ? "--" : String.format("%.2f", summary.cgpa()),
                                summary.status() == null ? "Awaiting grades" : summary.status().getDisplayName()
                        });
                    }
                    loading.setText(students.isEmpty() ? "No students registered yet." : " ");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    loading.setText("Loading was interrupted. Open Student List to try again.");
                } catch (ExecutionException e) {
                    loading.setText(databaseErrorMessage(e.getCause()));
                } catch (SQLException e) {
                    loading.setText(databaseErrorMessage(e));
                } catch (IllegalStateException e) {
                    loading.setText("Could not calculate student academic status.");
                }
            }
        }.execute();
    }

    private void openSelectedStudentGrades(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.",
                    "No Student Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        showStudentAcademicPage(
                table.getValueAt(selectedRow, 0).toString(),
                table.getValueAt(selectedRow, 1).toString());
    }

    private void showStudentAcademicPage(String studentId, String studentName) {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(createPageHeader("Grades and CGPA — " + studentName, () -> showStudentList()),
                BorderLayout.NORTH);

        FormBuilder form = new FormBuilder();
        form.text("Course Code");
        form.text("Course Title");
        form.text("Credits");
        form.text("Score (0-100)");
        JTextField scoreField = (JTextField) form.inputs.get(3);
        JLabel preview = new JLabel("Enter a score to preview the letter grade.");
        preview.setForeground(MUTED);
        scoreField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                updateStudentGradePreview(scoreField, preview);
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                updateStudentGradePreview(scoreField, preview);
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                updateStudentGradePreview(scoreField, preview);
            }
        });

        JPanel formPanel = new JPanel(new BorderLayout(8, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        formPanel.add(form.panel, BorderLayout.CENTER);
        formPanel.add(preview, BorderLayout.SOUTH);

        DefaultTableModel gradesModel = new DefaultTableModel(
                new String[]{"Course Code", "Course Title", "Credits", "Score", "Grade", "Grade Point", "Weighted GP"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable gradesTable = createTable(gradesModel);
        JLabel summary = new JLabel();
        summary.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summary.setBorder(new EmptyBorder(8, 2, 8, 2));

        Runnable refresh = () -> {
            try {
                gradesModel.setRowCount(0);
                for (StudentAcademicService.CourseGrade grade : academicService.gradesFor(store, studentId)) {
                    gradesModel.addRow(new Object[]{
                            grade.code(), grade.title(), grade.credits(), grade.score(), grade.letterGrade(),
                            String.format("%.2f", grade.gradePoint()),
                            String.format("%.2f", grade.weightedGradePoints())
                    });
                }
                StudentAcademicService.AcademicSummary result = academicService.summaryFor(store, studentId);
                if (result.courseCount() == 0) {
                    summary.setText("Total credits: 0    |    CGPA: --    |    Status: Awaiting grades");
                    summary.setForeground(MUTED);
                } else {
                    summary.setText(String.format("Total credits: %d    |    CGPA: %.2f    |    Status: %s",
                            result.totalCredits(), result.cgpa(), result.status().getDisplayName()));
                    summary.setForeground(new Color(15, 23, 42));
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, databaseErrorMessage(e),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        };

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(formPanel, BorderLayout.NORTH);
        JPanel gradeList = new JPanel(new BorderLayout(0, 4));
        gradeList.setOpaque(false);
        gradeList.add(summary, BorderLayout.NORTH);
        gradeList.add(new JScrollPane(gradesTable), BorderLayout.CENTER);
        center.add(gradeList, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton add = createButton("Add Grade", BLUE, Color.WHITE);
        add.addActionListener(event -> {
            try {
                int credits = Integer.parseInt(((JTextField) form.inputs.get(2)).getText().trim());
                double score = Double.parseDouble(scoreField.getText().trim());
                StudentAcademicService.CourseGrade added = academicService.addGrade(
                        store, studentId,
                        ((JTextField) form.inputs.get(0)).getText(),
                        ((JTextField) form.inputs.get(1)).getText(),
                        credits, score);
                form.clear();
                refresh.run();
                JOptionPane.showMessageDialog(this,
                        "Grade saved: " + added.letterGrade() + " (" + added.gradePoint() + " GP).",
                        "Grade Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter whole-number credits and a score from 0 to 100.",
                        "Invalid Grade", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Grade", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Could not save the grade: " + databaseErrorMessage(e),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton delete = createButton("Delete Selected Grade", new Color(254, 226, 226),
                new Color(153, 27, 27));
        delete.addActionListener(event -> {
            int row = gradesTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a course grade first.",
                        "No Grade Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int answer = JOptionPane.showConfirmDialog(this, "Delete the selected course grade?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                try {
                    academicService.removeGrade(store, studentId, gradesTable.getValueAt(row, 0).toString());
                    refresh.run();
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(this, "Could not delete the grade: " + databaseErrorMessage(e),
                            "Delete Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JButton calculate = createButton("Calculate CGPA", new Color(219, 234, 254), NAVY);
        calculate.addActionListener(event -> {
            refresh.run();
            if (gradesModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Add at least one course grade first.",
                        "No Grades", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        JButton back = createButton("Back to Students", new Color(226, 232, 240), NAVY);
        back.addActionListener(event -> showStudentList());
        actions.add(add);
        actions.add(delete);
        actions.add(calculate);
        actions.add(back);
        page.add(actions, BorderLayout.SOUTH);
        refresh.run();
        showPage(page);
    }

    private void updateStudentGradePreview(JTextField scoreField, JLabel preview) {
        String text = scoreField.getText().trim();
        if (text.isEmpty()) {
            preview.setText("Enter a score to preview the letter grade.");
            preview.setForeground(MUTED);
            return;
        }
        try {
            double score = Double.parseDouble(text);
            if (!Double.isFinite(score) || score < 0 || score > 100) {
                throw new NumberFormatException();
            }
            String grade = GradeScale.scoreToLetterGrade(score);
            preview.setText(String.format("Grade preview: %s — %.2f grade points",
                    grade, GradeScale.letterGradeToGradePoint(grade)));
            preview.setForeground(new Color(3, 105, 161));
        } catch (NumberFormatException e) {
            preview.setText("Score must be from 0 to 100.");
            preview.setForeground(new Color(185, 28, 28));
        }
    }

    private void removeSelectedStudent(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.",
                    "No Student Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String studentId = table.getValueAt(row, 0).toString();
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove student " + studentId + " and all of their saved course grades?",
                "Confirm Student Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<StudentRemovalResult, Void>() {
            @Override
            protected StudentRemovalResult doInBackground() throws Exception {
                boolean removed = getStudentRepository().deleteById(studentId);
                if (!removed) {
                    return new StudentRemovalResult(false, true);
                }
                try {
                    store.removeIf(record -> record.type().equals(StudentAcademicService.COURSE_GRADE)
                            && !record.fields().isEmpty()
                            && record.fields().get(0).equalsIgnoreCase(studentId));
                    return new StudentRemovalResult(true, true);
                } catch (SQLException e) {
                    return new StudentRemovalResult(true, false);
                }
            }

            @Override
            protected void done() {
                try {
                    StudentRemovalResult result = get();
                    if (result.removed() && !result.gradesDeleted()) {
                        JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                                "The student was removed from MySQL, but their saved course grades could not be removed.",
                                "Partial Removal", JOptionPane.WARNING_MESSAGE);
                    } else if (!result.removed()) {
                        JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                                "The student no longer exists in the database.",
                                "Student Not Found", JOptionPane.INFORMATION_MESSAGE);
                    }
                    showStudentList();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                            "Student removal was interrupted. Refresh the list before trying again.",
                            "Removal Interrupted", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this, databaseErrorMessage(e.getCause()),
                            "Delete Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void viewSelectedStudentPhoto(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student first.",
                    "No Student Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String studentId = table.getValueAt(row, 0).toString();
        new SwingWorker<byte[], Void>() {
            @Override
            protected byte[] doInBackground() throws Exception {
                return getStudentRepository().findPhoto(studentId);
            }

            @Override
            protected void done() {
                try {
                    byte[] photo = get();
                    if (photo == null) {
                        JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                                "This student has no photo.", "No Photo", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    BufferedImage image = StudentPhotoValidator.decode(photo);
                    Image preview = image.getScaledInstance(400, 400, Image.SCALE_SMOOTH);
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                            new JLabel(new ImageIcon(preview)), "Student Photo", JOptionPane.PLAIN_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this,
                            "Photo loading was interrupted. Please try again.",
                            "Photo Error", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException | IOException e) {
                    Throwable cause = e instanceof ExecutionException ? e.getCause() : e;
                    JOptionPane.showMessageDialog(RegistrarSystemWinApp.this, databaseErrorMessage(cause),
                            "Photo Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private String databaseErrorMessage(Throwable cause) {
        if (cause instanceof RegistrationException registrationException) {
            return registrationException.getMessage();
        }
        if (cause instanceof java.sql.SQLException sqlException) {
            String state = sqlException.getSQLState();
            if (state != null && (state.startsWith("08") || state.startsWith("28"))) {
                return "Unable to connect to the database. Please check the local DBU_DB_* settings and try again.";
            }
        }
        return "Could not complete the database operation. Please try again.";
    }

    private void removeSelectedEmployee(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an employee first.",
                    "No Employee Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String employeeId = model.getValueAt(row, 1).toString();
        int answer = JOptionPane.showConfirmDialog(this, "Remove employee " + employeeId + "?",
                "Confirm Employee Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            store.removeIf(record -> record.type().equals(EMPLOYEE)
                    && !record.fields().isEmpty()
                    && record.fields().get(0).equalsIgnoreCase(employeeId));
            showRecordList(EMPLOYEE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not remove the employee: " + databaseErrorMessage(e),
                    "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRecordList(String type) {
        if (STUDENT.equals(type)) {
            showStudentList();
            return;
        }
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.add(createPageHeader(typeTitle(type) + " List", this::showDashboard), BorderLayout.NORTH);

        DefaultTableModel model = tableModel(type);
        try {
            populateTable(model, type);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, databaseErrorMessage(e),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JTable table = createTable(model);
        page.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actions.setOpaque(false);
        JButton newButton = createButton("New " + typeTitle(type), BLUE, Color.WHITE);
        newButton.addActionListener(event -> showRecordForm(type));
        if (EMPLOYEE.equals(type)) {
            JButton removeButton = createButton("Remove Selected", new Color(254, 226, 226),
                    new Color(153, 27, 27));
            removeButton.addActionListener(event -> removeSelectedEmployee(table, model));
            actions.add(removeButton);
        }
        JButton backButton = createButton("Back", new Color(226, 232, 240), NAVY);
        backButton.addActionListener(event -> showDashboard());
        actions.add(newButton);
        actions.add(backButton);
        page.add(actions, BorderLayout.SOUTH);
        showPage(page);
    }

    private DefaultTableModel tableModel(String type) {
        String[] fieldLabels = listFieldLabels(type);
        String[] columns = new String[fieldLabels.length + 1];
        columns[0] = "No.";
        System.arraycopy(fieldLabels, 0, columns, 1, fieldLabels.length);
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void populateTable(DefaultTableModel model, String type) throws SQLException {
        model.setRowCount(0);
        List<RegistrarRecord> records = store.list(type);
        for (int i = 0; i < records.size(); i++) {
            List<String> fields = records.get(i).fields();
            Object[] row = new Object[model.getColumnCount()];
            row[0] = i + 1;
            for (int j = 0; j < fields.size() && j + 1 < row.length; j++) {
                row[j + 1] = fields.get(j);
            }
            model.addRow(row);
        }
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(226, 232, 240));
        return table;
    }

    private String[] listFieldLabels(String type) {
        return switch (type) {
            case FACULTY -> new String[]{"Faculty", "Phone", "Fax"};
            case DEPARTMENT -> new String[]{"Faculty/College", "Department", "Phone", "Fax"};
            case FIELD_OF_STUDY -> new String[]{"Faculty/College", "Department", "Field of Study", "Description"};
            case PROGRAM -> new String[]{
                    "Faculty/College", "Department", "Field of Study", "Study Program", "Admission Program"};
            case STUDY_PROGRAM -> new String[]{"Study Program", "Description"};
            case ADMISSION_PROGRAM -> new String[]{"Admission Program", "Description"};
            case STUDENT -> new String[]{"Student ID", "Full Name", "Program"};
            case EMPLOYEE -> new String[]{"Employee ID", "Full Name", "Role", "Phone"};
            default -> throw new IllegalArgumentException("Unknown registrar list: " + type);
        };
    }

    private String typeTitle(String type) {
        return switch (type) {
            case FACULTY -> "Faculty";
            case DEPARTMENT -> "Department";
            case FIELD_OF_STUDY -> "Field of Study";
            case PROGRAM -> "Program";
            case STUDY_PROGRAM -> "Study Program";
            case ADMISSION_PROGRAM -> "Admission Program";
            case STUDENT -> "Student";
            case EMPLOYEE -> "Employee";
            default -> throw new IllegalArgumentException("Unknown registrar type: " + type);
        };
    }

    private void showModulePage(String moduleTitle) {
        JPanel page = new JPanel(new BorderLayout(12, 16));
        page.setBackground(Color.WHITE);
        page.setBorder(new EmptyBorder(24, 28, 24, 28));
        page.add(createPageHeader(moduleTitle, this::showDashboard), BorderLayout.NORTH);

        JPanel message = new JPanel(new GridBagLayout());
        message.setOpaque(false);
        JLabel note = new JLabel("<html><div style='text-align:center'>"
                + "This menu entry is included in the registrar navigation.<br>"
                + "The supplied PDF does not include a detailed screen mockup for this module."
                + "</div></html>", SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        note.setForeground(MUTED);
        message.add(note);
        page.add(message, BorderLayout.CENTER);
        JButton back = createButton("Back to Home", new Color(226, 232, 240), NAVY);
        back.addActionListener(event -> showDashboard());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(back);
        page.add(actions, BorderLayout.SOUTH);
        showPage(page);
    }

    private JPanel createPageHeader(String title, Runnable backAction) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(NAVY);
        header.add(heading, BorderLayout.WEST);
        JButton back = createButton("Back", new Color(226, 232, 240), NAVY);
        back.addActionListener(event -> backAction.run());
        header.add(back, BorderLayout.EAST);
        return header;
    }

    private void showPage(JPanel page) {
        workspace.removeAll();
        workspace.add(page, BorderLayout.CENTER);
        workspace.revalidate();
        workspace.repaint();
    }

    private void showDashboard() {
        inlineTableModel = null;
        inlineTableType = null;
        showPage(createDashboardPage());
    }

    private void openCalculator() {
        CgpaSwingApp calculator = new CgpaSwingApp();
        calculator.setLocationRelativeTo(this);
        calculator.setVisible(true);
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(background.darker(), 1, true),
                new EmptyBorder(8, 14, 8, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            private Color previousBackground;

            @Override
            public void mouseEntered(MouseEvent event) {
                previousBackground = button.getBackground();
                button.setBackground(background.equals(BLUE) ? BLUE_HOVER : background.darker());
            }

            @Override
            public void mouseExited(MouseEvent event) {
                if (previousBackground != null) {
                    button.setBackground(previousBackground);
                }
            }
        });
        return button;
    }

    private void styleInput(JTextField input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        input.setPreferredSize(new Dimension(230, 34));
    }

    private final class FormBuilder {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final List<JComponent> inputs = new ArrayList<>();
        private final List<String> labels = new ArrayList<>();
        private int row;

        private FormBuilder() {
            panel.setOpaque(false);
        }

        private int text(String label) {
            JTextField input = new JTextField();
            styleInput(input);
            addInput(label, input);
            return inputs.size() - 1;
        }

        private void area(String label) {
            JTextArea input = new JTextArea(3, 24);
            input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            input.setLineWrap(true);
            input.setWrapStyleWord(true);
            addInput(label, new JScrollPane(input), input);
        }

        private JComboBox<String> combo(String label, String type, int fieldIndex, String prompt) {
            JComboBox<String> input = new JComboBox<>();
            fillCombo(input, type, fieldIndex, prompt);
            addInput(label, input);
            return input;
        }

        private JComboBox<String> linkedCombo(
                String label,
                String type,
                int fieldIndex,
                String prompt,
                JComboBox<String> parent,
                int parentFieldIndex,
                JComboBox<String> secondParent,
                int secondParentFieldIndex) {
            JComboBox<String> input = new JComboBox<>();
            input.addItem(prompt);
            Runnable refresh = () -> fillLinkedCombo(
                    input, type, fieldIndex, prompt, parent, parentFieldIndex, secondParent, secondParentFieldIndex);
            parent.addActionListener(event -> refresh.run());
            if (secondParent != null) {
                secondParent.addActionListener(event -> refresh.run());
            }
            refresh.run();
            addInput(label, input);
            return input;
        }

        private void addInput(String label, JComponent component) {
            addInput(label, component, component);
        }

        private void addInput(String label, JComponent displayed, JComponent input) {
            GridBagConstraints labelConstraints = new GridBagConstraints();
            labelConstraints.gridx = 0;
            labelConstraints.gridy = row;
            labelConstraints.weightx = 0;
            labelConstraints.anchor = GridBagConstraints.NORTHWEST;
            labelConstraints.insets = new Insets(6, 6, 6, 12);
            JLabel fieldLabel = new JLabel(label);
            fieldLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            panel.add(fieldLabel, labelConstraints);

            GridBagConstraints inputConstraints = new GridBagConstraints();
            inputConstraints.gridx = 1;
            inputConstraints.gridy = row++;
            inputConstraints.weightx = 1;
            inputConstraints.fill = GridBagConstraints.HORIZONTAL;
            inputConstraints.anchor = GridBagConstraints.NORTHWEST;
            inputConstraints.insets = new Insets(6, 0, 6, 6);
            panel.add(displayed, inputConstraints);
            inputs.add(input);
            labels.add(label);
        }

        private List<String> values() {
            List<String> result = new ArrayList<>(inputs.size());
            for (JComponent input : inputs) {
                if (input instanceof JComboBox<?> combo) {
                    Object selected = combo.getSelectedItem();
                    result.add(combo.getSelectedIndex() <= 0 || selected == null ? "" : selected.toString());
                } else if (input instanceof JTextField field) {
                    result.add(field.getText().trim());
                } else if (input instanceof JTextArea area) {
                    result.add(area.getText().trim());
                } else {
                    throw new IllegalStateException("Unsupported registrar form input.");
                }
            }
            return result;
        }

        private void clear() {
            for (JComponent input : inputs) {
                if (input instanceof JComboBox<?> combo) {
                    combo.setSelectedIndex(0);
                } else if (input instanceof JTextField field) {
                    field.setText("");
                } else if (input instanceof JTextArea area) {
                    area.setText("");
                }
            }
        }
    }

    private void fillCombo(JComboBox<String> combo, String type, int fieldIndex, String prompt) {
        TreeSet<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try {
            for (RegistrarRecord record : store.list(type)) {
                if (record.fields().size() > fieldIndex && !record.fields().get(fieldIndex).isBlank()) {
                    values.add(record.fields().get(fieldIndex));
                }
            }
        } catch (SQLException e) {
            showDatabaseError(e);
            combo.removeAllItems();
            combo.addItem(prompt);
            combo.setEnabled(false);
            return;
        }
        combo.removeAllItems();
        combo.addItem(prompt);
        for (String value : values) {
            combo.addItem(value);
        }
    }

    private void fillLinkedCombo(
            JComboBox<String> combo,
            String type,
            int fieldIndex,
            String prompt,
            JComboBox<String> parent,
            int parentFieldIndex,
            JComboBox<String> secondParent,
            int secondParentFieldIndex) {
        Object parentValue = parent.getSelectedIndex() <= 0 ? null : parent.getSelectedItem();
        Object secondParentValue = secondParent == null || secondParent.getSelectedIndex() <= 0
                ? null : secondParent.getSelectedItem();
        TreeSet<String> values = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (parentValue != null && (secondParent == null || secondParentValue != null)) {
            try {
                for (RegistrarRecord record : store.list(type)) {
                    List<String> fields = record.fields();
                    boolean matchesParent = fields.size() > parentFieldIndex
                            && fields.get(parentFieldIndex).equals(parentValue.toString());
                    boolean matchesSecondParent = secondParent == null
                            || (fields.size() > secondParentFieldIndex
                            && fields.get(secondParentFieldIndex).equals(secondParentValue.toString()));
                    if (matchesParent && matchesSecondParent && fields.size() > fieldIndex
                            && !fields.get(fieldIndex).isBlank()) {
                        values.add(fields.get(fieldIndex));
                    }
                }
            } catch (SQLException e) {
                showDatabaseError(e);
                combo.removeAllItems();
                combo.addItem(prompt);
                combo.setEnabled(false);
                return;
            }
        }
        combo.removeAllItems();
        combo.addItem(prompt);
        for (String value : values) {
            combo.addItem(value);
        }
    }

    private void showDatabaseError(SQLException exception) {
        JOptionPane.showMessageDialog(this, databaseErrorMessage(exception),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private record StudentRemovalResult(boolean removed, boolean gradesDeleted) {
    }

    public static void main(String[] args) {
        RegistrarSystemWinApp.launch();
    }
}
