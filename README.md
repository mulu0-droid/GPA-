# Debre Berhan University (DBU) — CGPA Calculator Project
### Object-Oriented Programming (OOP) & Modern GUI Review (Lab Exercise - 01)

A complete, high-fidelity Java desktop application implementing the **CGPA Calculator** according to the exact specifications, UI wireframe, and academic evaluation criteria of **Debre Berhan University (DBU)**.

---

## 🚀 Key Features

* **Strict OOP Architecture**: Follows Model-View-Controller (MVC) design pattern with clean separation of concerns, high cohesion, encapsulation, and type safety.
* **Pixel-Perfect UI Wireframe Match**: Designed precisely after the Lab Wireframe:
  * Course Title, Code, Credit Hours, Raw Score (0–100), and Letter Grade dropdown (`--select Letter Grade--`).
  * TableView with columns: `#`, `Title`, `Code`, `Credit`, `LG`, `GP`.
  * Summary section with Total Credits, Total Grade Points, and CGPA.
  * Color-coded Academic Status badge (Pass, Warning, Readmission, Dismissal).
  * Action buttons: `Add Course`, `Delete Selected`, `Load Sample Data`, `Calculate`, `Cancel/Reset`.
* **Live Grade Preview**: Entering a score shows its DBU letter grade and grade points immediately; invalid scores are flagged before submission.
* **Simple Course Editing**: Double-click a course or select it and choose **Edit Selected**; the form switches to **Update Course**. **Reset All** asks for confirmation before removing courses.
* **Course File Storage**: Save the current course list to `course.txt` as UTF-8 tab-delimited data and load it back with the **Save** and **Load** buttons. Loaded courses refresh totals and CGPA.
* **Desktop Applications**:
  1. **JavaFX CGPA App** (`com.dbu.cgpa.App`): Responsive UI with CSS styling and FXML.
  2. **Swing Registrar System** (`com.dbu.cgpa.swing.CgpaSwingApp`): Admin setup/login on every launch; MySQL student registration with validation and optional photo; employee registration; per-student grades, CGPA, and academic status.
  3. **Swing Text Editor** (`com.dbu.cgpa.swing.TextEditorApp`): Opens and saves UTF-8 `.txt` files with Open, Save, Save As, and `.txt` file filtering.
* **Comprehensive Test Suite**:
  * JUnit 5 parameter tests covering all 6 lab criteria.
  * Standalone test runner (`StandaloneTestRunner`) runnable directly from command line.

---

## 📊 DBU Grading Scale & Academic Regulations

### 1. Grading Scale (Slide 2 & 4)

| Raw Mark Range (%) | Letter Grade | Grade Point (GP) | Description / Status |
| :---: | :---: | :---: | :--- |
| **90 – 100** | **A+** | **4.00** | Outstanding |
| **85 – 89.9** | **A** | **4.00** | Excellent |
| **80 – 84.9** | **A-** | **3.75** | Very Good |
| **75 – 79.9** | **B+** | **3.50** | Good / Very Good |
| **70 – 74.9** | **B** | **3.00** | Good |
| **65 – 69.9** | **B-** | **2.75** | Above Average |
| **60 – 64.9** | **C+** | **2.50** | Satisfactory |
| **50 – 59.9** | **C** | **2.00** | Satisfactory / Pass |
| **45 – 49.9** | **C-** | **1.50** | Unsatisfactory |
| **40 – 44.9** | **D** | **1.00** | Marginal Pass |
| **< 40.0** | **F** | **0.00** | Fail |

### 2. Academic Standing Criteria (Slide 2 & 5)

| CGPA Range | Academic Status | Action / Meaning | Badge Color |
| :--- | :--- | :--- | :---: |
| **CGPA $\ge$ 2.00** | **Pass** | Good academic standing; eligible for graduation | 🟢 Green |
| **1.75 $\le$ CGPA < 2.00** | **Warning** | Academic warning; student needs performance improvement | 🟡 Amber |
| **1.50 $\le$ CGPA < 1.75** | **Readmission** | Academic readmission required | 🟠 Orange |
| **CGPA < 1.50** | **Academic Dismissal** | Complete academic dismissal | 🔴 Red |

### 3. Mathematical Formulas

$$\text{Weighted Grade Point (GP)} = \text{Credit Hours} \times \text{Course Grade Point}$$

$$\text{Total Credit Hours} = \sum_{i=1}^n \text{Credit Hours}_i$$

$$\text{Total Grade Points} = \sum_{i=1}^n \text{Weighted Grade Point}_i$$

$$\text{CGPA} = \frac{\text{Total Grade Points}}{\text{Total Credit Hours}} \quad (\text{rounded to 2 decimal places})$$

---

## 🗂️ Project Structure

```text
cgpa-calculator/
├── pom.xml                                  <- Maven Project Object Model (JavaFX, JUnit 5)
├── run-gui.bat                              <- 1-Click launcher for desktop GUI
├── run-tests.bat                            <- 1-Click test runner verifying all 6 criteria
├── build.bat                                <- Compiles all source classes into bin/
├── database/
│   └── schema.sql                           <- MySQL student and registrar schema
├── README.md                                <- Complete documentation
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/dbu/cgpa/
    │   │       ├── App.java                 <- JavaFX Application main launcher
    │   │       ├── Main.java                <- Safe jar launcher
    │   │       ├── StandaloneTestRunner.java<- Automated verification suite
    │   │       ├── controller/
    │   │       │   └── CgpaController.java  <- JavaFX UI Controller & validation
    │   │       ├── model/
    │   │       │   ├── AcademicStatus.java  <- Enum: Pass, Warning, Readmission, Dismissal
    │   │       │   ├── Course.java          <- Course domain model (Code, Title, Cr, LG, GP)
    │   │       │   ├── GradeScale.java      <- DBU scale conversions & mappings
    │   │       │   └── CgpaCalculator.java  <- Pure OOP calculation & business logic
    │   │       ├── student/
    │   │       │   ├── JdbcStudentRepository.java
    │   │       │   ├── StudentRegistrationService.java
    │   │       │   └── PasswordHasher.java
    │   │       └── swing/
    │   │           ├── CgpaSwingApp.java    <- CGPA calculator window
    │   │           ├── RegistrarSystemWinApp.java <- Login-protected registrar application
    │   │           ├── RegistrarStore.java <- Registrar data store contract
    │   │           ├── JdbcRegistrarStore.java <- MySQL registrar data store
    │   │           └── StudentAcademicService.java <- Student course grades, CGPA, and status
    │   └── resources/
    │       └── com/dbu/cgpa/
    │           ├── view/
    │           │   └── CgpaView.fxml        <- FXML layout matching Slide 6 Wireframe
    │           └── css/
    │               └── style.css            <- Modern responsive desktop theme
    └── test/
        └── java/
            └── com/dbu/cgpa/model/
                ├── CgpaCalculatorTest.java  <- JUnit 5 unit tests for calculations & statuses
                └── GradingScaleTest.java    <- JUnit 5 unit tests for DBU grade scale
```

---

## 🧪 Verification Against Lab Exercise 01

The sample data from **Slide 2** and **Slide 6** can be loaded instantly with the **"Load Sample Data"** button:

| # | Course Title | Code | Credit | LG | Weighted GP | Calculation |
| -: | :--- | :--- | :-: | :-: | :-: | :--- |
| **1** | Object Oriented Programming | `CoSc2022` | 5 | A | **20** | $5 \times 4.0 = 20$ |
| **2** | Data Structures & Algorithms | `CoSc2011` | 4 | A | **16** | $4 \times 4.0 = 16$ |
| **3** | Discrete Mathematics | `Math2012` | 5 | C | **10** | $5 \times 2.0 = 10$ |
| **4** | Computer Organization | `CoSc2031` | 5 | B | **15** | $5 \times 3.0 = 15$ |

* **Total Credits**: $5 + 4 + 5 + 5 = \mathbf{19}$
* **Total Grade Points**: $20 + 16 + 10 + 15 = \mathbf{61}$
* **CGPA**: $\frac{61}{19} = \mathbf{3.21}$
* **Academic Status**: **Pass** (Good Academic Standing)

---

## ⚡ How to Run

### Method 1: Launch the Registrar System (Recommended)
From the project directory, run `run-gui.bat`. It prompts for the MySQL username and
password, then launches the database-backed Registrar System. The password is not saved by
the script. MySQL must be running, and `database/schema.sql` must have been executed first.
You can also launch from PowerShell:
```powershell
.\run-registrar.ps1
```
Ensure Java 21 and Maven are installed.

### Method 2: Run Automated Verification Suite
Double-click `run-tests.bat` (or execute from terminal):
```cmd
run-tests.bat
```
Runs all unit tests verifying the 6 lab criteria and displays the test report.

### JavaFX CGPA Calculator (optional)
Run this separately if you want the JavaFX-only calculator:
```bash
mvn javafx:run
```

### Standalone Swing CGPA Calculator (optional)
Run this separately from the Registrar System:
```powershell
mvn exec:java "-Dexec.mainClass=com.dbu.cgpa.swing.CgpaSwingApp"
```

Run tests with Maven:
```bash
mvn test
```
Or open in **IntelliJ IDEA** / **Eclipse** / **VS Code**:
* Open the `pom.xml` as a project.
* Run `com.dbu.cgpa.App` for the JavaFX calculator, `com.dbu.cgpa.swing.CgpaSwingApp` for the standalone Swing calculator, or `com.dbu.cgpa.swing.RegistrarSystemWinApp` for the MySQL-backed Registrar System.

### Administrator Login
On the first launch, create your own admin username and password in the setup window. The
password must contain at least 8 characters and is stored as a salted PBKDF2 hash in the
current Windows user's Java Preferences; the plaintext password is not saved. Both apps use
the same app credentials and require login on each subsequent launch. These are separate from
the MySQL credentials entered by the launcher.

### Registrar System
The Swing app includes Faculty, Department, Field of Study, Program, Study Program, and
Admission Program forms and lists. Student registration requires an ID, full name, email,
phone number, a department selected from existing departments, and a strong password.
An optional PNG/JPEG photo (up to 5 MB) is saved in MySQL. Student ID and email uniqueness
are enforced by the database. Passwords are stored as salted PBKDF2 hashes. The Student List
does not query or display password hashes. Select a student and choose **Record Grades / View
CGPA** to enter course code, title, credits, and score. Letter grade, grade points, weighted
points, total credits, CGPA, and DBU academic status are calculated. Employee registration
and removal remain available. Organization records, employee records, program options, and
student course grades are stored in MySQL alongside student records. Existing records from
the former `.dbu-registrar/records.properties` file are not imported automatically.
Buttons have hover feedback and pages include Back navigation. The old Curriculum menu was
removed; student email is now required as part of the registration form.

### MySQL Setup
The registrar and student features use MySQL through the `DBU_DB_URL`, `DBU_DB_USER`, and
`DBU_DB_PASSWORD` environment variables. The application does not modify schemas
automatically. Review the existing database/table first, then execute `database/schema.sql`
to create the student and registrar tables. Existing tables are not altered by the script;
check that the `students` table has the expected columns before using this schema with an
existing database.

Execute `database/schema.sql` in MySQL Workbench or with the MySQL command-line client. Run
`mvn exec:java` from the project directory; if `DBU_DB_URL`, `DBU_DB_USER`, and
`DBU_DB_PASSWORD` are not set, the app prompts for the JDBC URL, username, and password.
The password is held only in memory for the running process. All registrar forms, lists, and
course-grade operations require a working MySQL connection and the schema tables to exist.
Create a Department from **Organization > New Department** before registering a student so
the department picker has an available choice.

To verify a registration, use `SELECT * FROM students;`. That query includes the salted
`password_hash`; it never contains the original password, but do not share its output. For
routine verification use:

```sql
SELECT student_id, full_name, email, phone_number, department, created_at FROM students;
```
The Study Program and Admission Program pickers are initialized with the mockup's sample
options and can be extended from **Setting > Program Type/Admission Type**.
Other menu entries shown in the mockup open clearly labeled pages; the PDF does not
provide their detailed screens or workflows.

### Saving and Loading Courses
The JavaFX **Save** button writes course code, title, credits, optional raw score, and letter
grade to `course.txt` in the application's current working directory. Fields are tab-delimited;
embedded tabs and line breaks in course text are escaped. **Load** reads and validates the whole
file before replacing the current course list. Save or load errors are shown in the application.

### Running the Text Editor
Run `com.dbu.cgpa.swing.TextEditorApp` from the IDE, or use:

```bash
mvn exec:java -Dexec.mainClass="com.dbu.cgpa.swing.TextEditorApp"
```

Its File menu supports Open (`Ctrl+O`), Save (`Ctrl+S`), Save As (`Ctrl+A`), and Exit (`Ctrl+E`).
The file chooser filters for `.txt` files and the editor reads and writes UTF-8 text.
