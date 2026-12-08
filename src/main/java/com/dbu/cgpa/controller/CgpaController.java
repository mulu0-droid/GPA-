package com.dbu.cgpa.controller;

import com.dbu.cgpa.model.AcademicStatus;
import com.dbu.cgpa.model.CgpaCalculator;
import com.dbu.cgpa.model.Course;
import com.dbu.cgpa.model.GradeScale;
import com.dbu.cgpa.io.CourseFileStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ResourceBundle;

/**
 * CgpaController connects the JavaFX view to the OOP business model.
 */
public class CgpaController implements Initializable {

    // Input form components
    @FXML private TextField titleField;
    @FXML private TextField codeField;
    @FXML private TextField creditField;
    @FXML private TextField scoreField;
    @FXML private ComboBox<String> letterGradeCombo;
    @FXML private Button addButton;
    @FXML private Button clearFormButton;
    @FXML private Button sampleDataButton;
    @FXML private Button saveCoursesButton;
    @FXML private Button loadCoursesButton;

    // Table components
    @FXML private TableView<Course> courseTable;
    @FXML private TableColumn<Course, Integer> colNumber;
    @FXML private TableColumn<Course, String> colTitle;
    @FXML private TableColumn<Course, String> colCode;
    @FXML private TableColumn<Course, Integer> colCredit;
    @FXML private TableColumn<Course, String> colLG;
    @FXML private TableColumn<Course, String> colGP;
    @FXML private Button deleteCourseButton;

    // Summary components
    @FXML private TextField totalCreditField;
    @FXML private TextField totalGPField;
    @FXML private TextField cgpaField;
    @FXML private Label statusBadge;
    @FXML private Label statusDescLabel;

    // Model
    private final CgpaCalculator calculator = new CgpaCalculator();
    private final ObservableList<Course> tableData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupGradeDropdown();
        setupScoreListener();
        courseTable.setItems(tableData);
        resetSummary();
    }

    private void setupTableColumns() {
        colNumber.setCellValueFactory(new PropertyValueFactory<>("rowNumber"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colCredit.setCellValueFactory(new PropertyValueFactory<>("creditHours"));
        colLG.setCellValueFactory(new PropertyValueFactory<>("letterGrade"));
        colGP.setCellValueFactory(new PropertyValueFactory<>("formattedWeightedGradePoint"));
    }

    private void setupGradeDropdown() {
        letterGradeCombo.getItems().clear();
        letterGradeCombo.getItems().addAll(GradeScale.getAvailableLetterGrades());
    }

    private void setupScoreListener() {
        scoreField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                return;
            }
            try {
                double score = Double.parseDouble(newVal.trim());
                if (score >= 0.0 && score <= 100.0) {
                    String letter = GradeScale.scoreToLetterGrade(score);
                    letterGradeCombo.setValue(letter);
                }
            } catch (NumberFormatException ignored) {
                // Ignore while typing
            }
        });
    }

    @FXML
    public void handleAddCourse() {
        String title = titleField.getText();
        String code = codeField.getText();
        String creditText = creditField.getText();
        String scoreText = scoreField.getText();
        String letterGrade = letterGradeCombo.getValue();

        // Validate title
        if (title == null || title.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a Course Title.");
            titleField.requestFocus();
            return;
        }

        // Validate code
        if (code == null || code.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a Course Code.");
            codeField.requestFocus();
            return;
        }

        // Validate credit hours
        int creditHours;
        try {
            creditHours = Integer.parseInt(creditText.trim());
            if (creditHours <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Credit hours must be a positive integer greater than 0.");
                creditField.requestFocus();
                return;
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a valid numeric value for Credit Hours.");
            creditField.requestFocus();
            return;
        }

        // Validate letter grade / score
        Double score = null;
        if (scoreText != null && !scoreText.trim().isEmpty()) {
            try {
                score = Double.parseDouble(scoreText.trim());
                if (score < 0.0 || score > 100.0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error", "Score must be between 0 and 100.");
                    scoreField.requestFocus();
                    return;
                }
                if (letterGrade == null || letterGrade.isEmpty()) {
                    letterGrade = GradeScale.scoreToLetterGrade(score);
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Score must be a valid number between 0 and 100.");
                scoreField.requestFocus();
                return;
            }
        }

        if (letterGrade == null || !GradeScale.isValidLetterGrade(letterGrade)) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select a Letter Grade or enter a valid Score (0-100).");
            letterGradeCombo.requestFocus();
            return;
        }

        // Create Course and add to model
        Course course = new Course(code, title, creditHours, score, letterGrade);
        calculator.addCourse(course);
        refreshTable();
        handleClearForm();

        // Auto-update calculations
        updateCalculations();
    }

    @FXML
    public void handleDeleteSelected() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "No Selection", "Please select a course in the table to delete.");
            return;
        }
        calculator.removeCourse(selected);
        refreshTable();
        updateCalculations();
    }

    @FXML
    public void handleCalculate() {
        if (calculator.getCourseCount() == 0) {
            showAlert(Alert.AlertType.INFORMATION, "No Courses", "Please add at least one course before calculating CGPA.");
            return;
        }
        updateCalculations();
    }

    @FXML
    public void handleCancel() {
        calculator.clear();
        refreshTable();
        handleClearForm();
        resetSummary();
    }

    @FXML
    public void handleClearForm() {
        titleField.clear();
        codeField.clear();
        creditField.clear();
        scoreField.clear();
        letterGradeCombo.setValue(null);
        titleField.requestFocus();
    }

    @FXML
    public void handleLoadSampleData() {
        calculator.clear();

        // Exact sample data from Lecture Slides 2, 4, 6:
        // Course 1: 5 credits, A  -> GP = 20
        // Course 2: 4 credits, A  -> GP = 16
        // Course 3: 5 credits, C  -> GP = 10
        // Course 4: 5 credits, B  -> GP = 15
        // Sum of credits = 19, Sum of GP = 61, CGPA = 3.21
        calculator.addCourse(new Course("CoSc2022", "Object Oriented Programming", 5, 87.0, "A"));
        calculator.addCourse(new Course("CoSc2011", "Data Structures & Algorithms", 4, 85.0, "A"));
        calculator.addCourse(new Course("Math2012", "Discrete Mathematics", 5, 55.0, "C"));
        calculator.addCourse(new Course("CoSc2031", "Computer Organization & Architecture", 5, 72.0, "B"));

        refreshTable();
        updateCalculations();
    }

    @FXML
    public void handleSaveCourses() {
        try {
            CourseFileStore.save(Path.of("course.txt"), calculator.getCourses());
            showAlert(Alert.AlertType.INFORMATION, "Courses Saved",
                    "Course information was saved to " + Path.of("course.txt").toAbsolutePath() + ".");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Save Failed", "Could not save courses: " + e.getMessage());
        }
    }

    @FXML
    public void handleLoadCourses() {
        try {
            var loadedCourses = CourseFileStore.load(Path.of("course.txt"));
            calculator.clear();
            loadedCourses.forEach(calculator::addCourse);
            refreshTable();
            handleClearForm();
            if (calculator.getCourseCount() == 0) {
                resetSummary();
            } else {
                updateCalculations();
            }
            showAlert(Alert.AlertType.INFORMATION, "Courses Loaded",
                    "Loaded " + calculator.getCourseCount() + " course(s) from "
                            + Path.of("course.txt").toAbsolutePath() + ".");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Load Failed", "Could not load courses: " + e.getMessage());
        }
    }

    private void refreshTable() {
        tableData.clear();
        tableData.addAll(calculator.getCourses());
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
        statusBadge.getStyleClass().removeAll(
                "status-badge-neutral", "status-badge-pass",
                "status-badge-warning", "status-badge-readmission", "status-badge-dismissal"
        );

        switch (status) {
            case PASS:
                statusBadge.getStyleClass().add("status-badge-pass");
                statusBadge.setText("Status: " + status.getDisplayName());
                statusDescLabel.setText(String.format("Good Academic Standing (CGPA: %.2f >= 2.00)", cgpa));
                break;
            case WARNING:
                statusBadge.getStyleClass().add("status-badge-warning");
                statusBadge.setText("Status: " + status.getDisplayName());
                statusDescLabel.setText(String.format("Academic Warning (1.75 <= %.2f < 2.00)", cgpa));
                break;
            case READMISSION:
                statusBadge.getStyleClass().add("status-badge-readmission");
                statusBadge.setText("Status: " + status.getDisplayName());
                statusDescLabel.setText(String.format("Readmission Required (1.50 <= %.2f < 1.75)", cgpa));
                break;
            case DISMISSAL:
                statusBadge.getStyleClass().add("status-badge-dismissal");
                statusBadge.setText("Status: " + status.getDisplayName());
                statusDescLabel.setText(String.format("Academic Dismissal (%.2f < 1.50)", cgpa));
                break;
        }
    }

    private void resetSummary() {
        totalCreditField.clear();
        totalGPField.clear();
        cgpaField.clear();
        statusBadge.getStyleClass().removeAll(
                "status-badge-pass", "status-badge-warning", "status-badge-readmission", "status-badge-dismissal"
        );
        statusBadge.getStyleClass().add("status-badge-neutral");
        statusBadge.setText("Status: Not Calculated");
        statusDescLabel.setText("Add courses and click Calculate.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
