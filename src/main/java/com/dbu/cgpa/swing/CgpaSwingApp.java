package com.dbu.cgpa.swing;

import com.dbu.cgpa.model.AcademicStatus;
import com.dbu.cgpa.model.CgpaCalculator;
import com.dbu.cgpa.model.Course;
import com.dbu.cgpa.model.GradeScale;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * CgpaSwingApp provides a high-fidelity, standalone desktop GUI
 * implementing the exact UI Wireframe from Slide 6.
 *
 * <p>Reuses the exact same OOP Model classes:
 * (Course, CgpaCalculator, GradeScale, AcademicStatus).
 * Works out-of-the-box on any standard JDK with zero external setup.
 */
public class CgpaSwingApp extends JFrame {

    // Model
    private final CgpaCalculator calculator = new CgpaCalculator();

    // UI Fields
    private JTextField titleField;
    private JTextField codeField;
    private JTextField creditField;
    private JTextField scoreField;
    private JComboBox<String> letterGradeCombo;
    private JLabel gradePreviewLabel;
    private JButton addCourseButton;
    private int editingIndex = -1;

    // Table
    private JTable courseTable;
    private DefaultTableModel tableModel;

    // Summary Fields
    private JTextField totalCreditField;
    private JTextField totalGPField;
    private JTextField cgpaField;
    private JLabel statusBadgeLabel;
    private JLabel statusDescLabel;

    public CgpaSwingApp() {
        setTitle("CGPA Calculator - DBU Academic Standing System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(880, 750);
        setMinimumSize(new Dimension(800, 650));
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel contentPane = new JPanel(new BorderLayout(14, 14));
        contentPane.setBackground(new Color(248, 250, 252));
        contentPane.setBorder(new EmptyBorder(16, 20, 16, 20));
        setContentPane(contentPane);

        // Header
        contentPane.add(createHeaderPanel(), BorderLayout.NORTH);

        // Center: Form + Table
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(createFormPanel(), BorderLayout.NORTH);
        centerPanel.add(createTablePanel(), BorderLayout.CENTER);
        contentPane.add(centerPanel, BorderLayout.CENTER);

        // South: Summary & Buttons
        contentPane.add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 2, 2));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JLabel titleLabel = new JLabel("CGPA Calculator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(15, 23, 42));

        JLabel subtitleLabel = new JLabel("Debre Berhan University — Academic Standing & Grade Point Average System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 116, 139));

        panel.add(titleLabel);
        panel.add(subtitleLabel);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel card = createCardPanel("Course Information Entry");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Course Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.1;
        card.add(new JLabel("Course Title:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.9; gbc.gridwidth = 3;
        titleField = new JTextField();
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(titleField, gbc);

        // Row 1: Code and Credit
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.1;
        card.add(new JLabel("Code:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.4;
        codeField = new JTextField();
        codeField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(codeField, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0.1;
        card.add(new JLabel("Credit:"), gbc);

        gbc.gridx = 3; gbc.gridy = 1; gbc.weightx = 0.4;
        creditField = new JTextField();
        creditField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(creditField, gbc);

        // Row 2: Score (0-100) and Letter Grade (Dropdown)
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.1;
        card.add(new JLabel("Score (0-100):"), gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0.4;
        scoreField = new JTextField();
        scoreField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(scoreField, gbc);

        gbc.gridx = 2; gbc.gridy = 2; gbc.weightx = 0.1;
        card.add(new JLabel("Letter Grade:"), gbc);

        gbc.gridx = 3; gbc.gridy = 2; gbc.weightx = 0.4;
        DefaultComboBoxModel<String> gradeModel = new DefaultComboBoxModel<>();
        gradeModel.addElement("--select Letter Grade--");
        for (String g : GradeScale.getAvailableLetterGrades()) {
            gradeModel.addElement(g);
        }
        letterGradeCombo = new JComboBox<>(gradeModel);
        letterGradeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(letterGradeCombo, gbc);

        // Auto-select letter grade when score is typed
        scoreField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateGrade(); }
            public void removeUpdate(DocumentEvent e) { updateGrade(); }
            public void changedUpdate(DocumentEvent e) { updateGrade(); }
            private void updateGrade() {
                String text = scoreField.getText().trim();
                if (text.isEmpty()) {
                    updateGradePreview();
                    return;
                }
                try {
                    double sc = Double.parseDouble(text);
                    if (Double.isFinite(sc) && sc >= 0 && sc <= 100) {
                        String lg = GradeScale.scoreToLetterGrade(sc);
                        letterGradeCombo.setSelectedItem(lg);
                    }
                } catch (NumberFormatException ignored) {}
                updateGradePreview();
            }
        });

        // Row 3: Live grade preview
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        gradePreviewLabel = new JLabel("Choose a score or letter grade.");
        gradePreviewLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gradePreviewLabel.setForeground(new Color(71, 85, 105));
        card.add(gradePreviewLabel, gbc);

        // Row 4: Buttons Row (Add, Clear, Sample Data)
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        buttonRow.setOpaque(false);

        addCourseButton = createStyledButton("Add Course", new Color(37, 99, 235), Color.WHITE);
        addCourseButton.addActionListener(e -> onAddCourse());

        JButton clearFormBtn = createStyledButton("Clear Fields", new Color(241, 245, 249), new Color(51, 65, 85));
        clearFormBtn.addActionListener(e -> onClearForm());

        JButton sampleDataBtn = createStyledButton("Load Sample Data", new Color(224, 242, 254), new Color(3, 105, 161));
        sampleDataBtn.addActionListener(e -> onLoadSampleData());

        buttonRow.add(addCourseButton);
        buttonRow.add(clearFormBtn);
        buttonRow.add(sampleDataBtn);
        card.add(buttonRow, gbc);

        letterGradeCombo.addActionListener(e -> updateGradePreview());

        return card;
    }

    private JPanel createTablePanel() {
        JPanel card = createCardPanel("Enrolled Courses");
        card.setLayout(new BorderLayout(8, 8));

        // Table Model matching Slide 6 columns: #, Title, Code, Credit, LG, GP
        String[] columnNames = {"#", "Title", "Code", "Credit", "LG", "GP"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(tableModel);
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseTable.setRowHeight(28);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        courseTable.getTableHeader().setBackground(new Color(241, 245, 249));
        courseTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && courseTable.getSelectedRow() >= 0) {
                    loadCourseForEditing(courseTable.getSelectedRow());
                    titleField.requestFocus();
                }
            }
        });

        // Set column widths
        courseTable.getColumnModel().getColumn(0).setPreferredWidth(45);  // #
        courseTable.getColumnModel().getColumn(1).setPreferredWidth(320); // Title
        courseTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Code
        courseTable.getColumnModel().getColumn(3).setPreferredWidth(70);  // Credit
        courseTable.getColumnModel().getColumn(4).setPreferredWidth(60);  // LG
        courseTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // GP

        // Center alignment for #, Code, Credit, LG, GP
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        courseTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        courseTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        courseTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        courseTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        courseTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        card.add(scrollPane, BorderLayout.CENTER);

        // Course actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        actionPanel.setOpaque(false);
        JLabel editHint = new JLabel("Double-click a course to edit");
        editHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        editHint.setForeground(new Color(100, 116, 139));
        actionPanel.add(editHint);
        actionPanel.add(Box.createHorizontalStrut(12));
        JButton editBtn = createStyledButton("Edit Selected", new Color(224, 242, 254), new Color(3, 105, 161));
        editBtn.addActionListener(e -> {
            int selectedRow = courseTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select a course in the table to edit.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            loadCourseForEditing(selectedRow);
            titleField.requestFocus();
        });
        JButton deleteBtn = createStyledButton("Delete Selected", new Color(254, 226, 226), new Color(185, 28, 28));
        deleteBtn.addActionListener(e -> onDeleteCourse());
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        card.add(actionPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createBottomPanel() {
        JPanel bottomContainer = new JPanel(new BorderLayout(12, 12));
        bottomContainer.setOpaque(false);

        // Card with summary details (Totals & Status)
        JPanel summaryCard = createCardPanel("Calculation Summary & Academic Standing");
        summaryCard.setLayout(new BorderLayout(16, 8));

        // Left: Academic Status Badge
        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        statusPanel.setOpaque(false);

        statusBadgeLabel = new JLabel("Status: Not Calculated", JLabel.CENTER);
        statusBadgeLabel.setOpaque(true);
        statusBadgeLabel.setBackground(new Color(226, 232, 240));
        statusBadgeLabel.setForeground(new Color(71, 85, 105));
        statusBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusBadgeLabel.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        statusDescLabel = new JLabel("Add courses and click Calculate.", JLabel.LEFT);
        statusDescLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusDescLabel.setForeground(new Color(100, 116, 139));

        statusPanel.add(statusBadgeLabel);
        statusPanel.add(statusDescLabel);
        summaryCard.add(statusPanel, BorderLayout.WEST);

        // Right: Totals Grid matching wireframe
        JPanel totalsGrid = new JPanel(new GridBagLayout());
        totalsGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        totalCreditField = createReadOnlyField();
        totalGPField = createReadOnlyField();
        cgpaField = createReadOnlyField();
        cgpaField.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cgpaField.setForeground(new Color(29, 78, 216));

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        totalsGrid.add(new JLabel("Total Credit:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        totalsGrid.add(totalCreditField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        totalsGrid.add(new JLabel("Total Grade Point:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        totalsGrid.add(totalGPField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        JLabel cgpaLabel = new JLabel("CGPA:");
        cgpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        totalsGrid.add(cgpaLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        totalsGrid.add(cgpaField, gbc);

        summaryCard.add(totalsGrid, BorderLayout.EAST);
        bottomContainer.add(summaryCard, BorderLayout.CENTER);

        // South: Action Buttons (Calculate, Cancel)
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        actionRow.setOpaque(false);

        JButton calcBtn = createStyledButton("Calculate", new Color(5, 150, 105), Color.WHITE);
        calcBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        calcBtn.addActionListener(e -> onCalculate());

        JButton resetBtn = createStyledButton("Reset All", new Color(100, 116, 139), Color.WHITE);
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.addActionListener(e -> {
            if (calculator.getCourseCount() == 0) {
                onResetAll();
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Remove all courses and reset the calculator?",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                onResetAll();
            }
        });

        JButton backBtn = createStyledButton("Back to Registrar", new Color(226, 232, 240), new Color(51, 65, 85));
        backBtn.addActionListener(e -> dispose());

        actionRow.add(backBtn);
        actionRow.add(calcBtn);
        actionRow.add(resetBtn);
        bottomContainer.add(actionRow, BorderLayout.SOUTH);

        return bottomContainer;
    }

    private void onAddCourse() {
        String title = titleField.getText().trim();
        String code = codeField.getText().trim();
        String creditText = creditField.getText().trim();
        String scoreText = scoreField.getText().trim();
        String letterGrade = (String) letterGradeCombo.getSelectedItem();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Course Title.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            titleField.requestFocus();
            return;
        }
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Course Code.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            codeField.requestFocus();
            return;
        }

        int creditHours;
        try {
            creditHours = Integer.parseInt(creditText);
            if (creditHours <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Credit hours must be a positive integer greater than 0.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            creditField.requestFocus();
            return;
        }

        Double score = null;
        if (!scoreText.isEmpty()) {
            try {
                score = Double.parseDouble(scoreText);
                if (!Double.isFinite(score) || score < 0 || score > 100) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Score must be a number between 0 and 100.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                scoreField.requestFocus();
                return;
            }
        }

        if (score != null) {
            letterGrade = GradeScale.scoreToLetterGrade(score);
        } else if (letterGrade == null || letterGrade.startsWith("--")) {
            JOptionPane.showMessageDialog(this, "Please select a Letter Grade or enter a Score.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            letterGradeCombo.requestFocus();
            return;
        }

        if (editingIndex >= 0) {
            Course course = calculator.getCourses().get(editingIndex);
            course.setCode(code);
            course.setTitle(title);
            course.setCreditHours(creditHours);
            course.setScore(score);
            course.setLetterGrade(letterGrade);
        } else {
            calculator.addCourse(new Course(code, title, creditHours, score, letterGrade));
        }

        refreshTable();
        onClearForm();
        updateCalculations();
    }

    private void loadCourseForEditing(int index) {
        if (index < 0 || index >= calculator.getCourseCount()) {
            return;
        }
        Course course = calculator.getCourses().get(index);
        editingIndex = index;
        titleField.setText(course.getTitle());
        codeField.setText(course.getCode());
        creditField.setText(String.valueOf(course.getCreditHours()));
        if (course.getScore() != null) {
            scoreField.setText(String.valueOf(course.getScore()));
        } else {
            scoreField.setText("");
        }
        letterGradeCombo.setSelectedItem(course.getLetterGrade());
        addCourseButton.setText("Update Course");
        addCourseButton.setBackground(new Color(3, 105, 161));
    }

    private void onDeleteCourse() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a course in the table to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        calculator.removeCourse(selectedRow);
        onClearForm();
        refreshTable();
        updateCalculations();
    }

    private void onCalculate() {
        if (calculator.getCourseCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please add at least one course before calculating CGPA.", "No Courses", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        updateCalculations();
    }

    private void onResetAll() {
        calculator.clear();
        refreshTable();
        onClearForm();
        resetSummary();
    }

    private void onClearForm() {
        editingIndex = -1;
        courseTable.clearSelection();
        titleField.setText("");
        codeField.setText("");
        creditField.setText("");
        scoreField.setText("");
        letterGradeCombo.setSelectedIndex(0);
        updateGradePreview();
        addCourseButton.setText("Add Course");
        addCourseButton.setBackground(new Color(37, 99, 235));
        titleField.requestFocus();
    }

    private void updateGradePreview() {
        String scoreText = scoreField.getText().trim();
        if (!scoreText.isEmpty()) {
            try {
                double score = Double.parseDouble(scoreText);
                if (!Double.isFinite(score) || score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
                String grade = GradeScale.scoreToLetterGrade(score);
                double points = GradeScale.letterGradeToGradePoint(grade);
                gradePreviewLabel.setText(String.format("Preview: %s — %.2f grade points", grade, points));
                gradePreviewLabel.setForeground(new Color(3, 105, 161));
                return;
            } catch (NumberFormatException e) {
                gradePreviewLabel.setText("Enter a score from 0 to 100.");
                gradePreviewLabel.setForeground(new Color(185, 28, 28));
                return;
            }
        }

        String grade = (String) letterGradeCombo.getSelectedItem();
        if (grade == null || grade.startsWith("--")) {
            gradePreviewLabel.setText("Choose a score or letter grade.");
            gradePreviewLabel.setForeground(new Color(71, 85, 105));
            return;
        }
        double points = GradeScale.letterGradeToGradePoint(grade);
        gradePreviewLabel.setText(String.format("Selected grade: %s — %.2f grade points", grade, points));
        gradePreviewLabel.setForeground(new Color(3, 105, 161));
    }

    private void onLoadSampleData() {
        if (calculator.getCourseCount() > 0) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Replace the current course list with sample courses?",
                    "Load Sample Data", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        calculator.clear();
        onClearForm();

        // Sample data from Slide 2 and 6
        calculator.addCourse(new Course("CoSc2022", "Object Oriented Programming", 5, 87.0, "A"));
        calculator.addCourse(new Course("CoSc2011", "Data Structures & Algorithms", 4, 85.0, "A"));
        calculator.addCourse(new Course("Math2012", "Discrete Mathematics", 5, 55.0, "C"));
        calculator.addCourse(new Course("CoSc2031", "Computer Organization & Architecture", 5, 72.0, "B"));

        refreshTable();
        updateCalculations();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Course c : calculator.getCourses()) {
            tableModel.addRow(new Object[]{
                    c.getRowNumber(),
                    c.getTitle(),
                    c.getCode(),
                    c.getCreditHours(),
                    c.getLetterGrade(),
                    c.getFormattedWeightedGradePoint()
            });
        }
    }

    private void updateCalculations() {
        int totalCredits = calculator.getTotalCreditHours();
        double totalGP = calculator.getTotalGradePoints();
        double cgpa = calculator.calculateCgpa();
        AcademicStatus status = calculator.getAcademicStatus();

        totalCreditField.setText(String.valueOf(totalCredits));
        if (totalGP == Math.floor(totalGP)) {
            totalGPField.setText(String.format("%.0f", totalGP));
        } else {
            totalGPField.setText(String.format("%.2f", totalGP));
        }
        cgpaField.setText(String.format("%.2f", cgpa));

        applyStatusBadge(status, cgpa);
    }

    private void applyStatusBadge(AcademicStatus status, double cgpa) {
        statusBadgeLabel.setText("Status: " + status.getDisplayName());
        switch (status) {
            case PASS:
                statusBadgeLabel.setBackground(new Color(209, 250, 229));
                statusBadgeLabel.setForeground(new Color(6, 95, 70));
                statusDescLabel.setText(String.format("Good Academic Standing (CGPA: %.2f >= 2.00)", cgpa));
                break;
            case WARNING:
                statusBadgeLabel.setBackground(new Color(254, 243, 199));
                statusBadgeLabel.setForeground(new Color(146, 64, 14));
                statusDescLabel.setText(String.format("Academic Warning (1.75 <= %.2f < 2.00)", cgpa));
                break;
            case READMISSION:
                statusBadgeLabel.setBackground(new Color(255, 237, 213));
                statusBadgeLabel.setForeground(new Color(154, 52, 18));
                statusDescLabel.setText(String.format("Academic Readmission (1.50 <= %.2f < 1.75)", cgpa));
                break;
            case DISMISSAL:
                statusBadgeLabel.setBackground(new Color(254, 226, 226));
                statusBadgeLabel.setForeground(new Color(153, 27, 27));
                statusDescLabel.setText(String.format("Academic Dismissal (%.2f < 1.50)", cgpa));
                break;
        }
    }

    private void resetSummary() {
        totalCreditField.setText("");
        totalGPField.setText("");
        cgpaField.setText("");
        statusBadgeLabel.setText("Status: Not Calculated");
        statusBadgeLabel.setBackground(new Color(226, 232, 240));
        statusBadgeLabel.setForeground(new Color(71, 85, 105));
        statusDescLabel.setText("Add courses and click Calculate.");
    }

    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(6, 10, 6, 10),
                        title,
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13),
                        new Color(30, 41, 59)
                )
        ));
        return card;
    }

    private JTextField createReadOnlyField() {
        JTextField field = new JTextField(8);
        field.setEditable(false);
        field.setBackground(new Color(248, 250, 252));
        field.setHorizontalAlignment(JTextField.RIGHT);
        field.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return field;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            private Color previousBackground;

            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                previousBackground = btn.getBackground();
                btn.setBackground(bg.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                if (previousBackground != null) {
                    btn.setBackground(previousBackground);
                }
            }
        });
        return btn;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        RegistrarSystemWinApp.launch();
    }
}
