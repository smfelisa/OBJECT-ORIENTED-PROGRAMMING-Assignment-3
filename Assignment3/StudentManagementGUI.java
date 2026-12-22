import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StudentManagementGUI extends JFrame {

    // Stores all student objects. The list can hold Student objects
    // and objects from both Student subclasses.
    private ArrayList<Student> students = new ArrayList<>();

    private JTabbedPane tabs;

    // Home tab
    private JLabel totalLabel;
    private JLabel registeredLabel;
    private DefaultTableModel recentModel;

    // Student form
    private JTextField idField, nameField, ageField;
    private JTextField courseField, semesterField, cgpaField;
    private JComboBox<String> typeBox;
    private JCheckBox scholarshipBox;
    private JTextField discountField, researchTopicField, researchLevyField;
    private JPanel scholarshipPanel, researchPanel;

    // Student list and edit mode
    private DefaultTableModel studentModel;
    private JTable studentTable;
    private JButton editButton;
    private String editingId = null;

    // Tuition tab
    private JTextField feeIdField, feePerCreditField, creditHoursField;
    private JLabel feeResultLabel;

    // Report tab
    private JTextArea reportArea;

    // Constructor: prepares the main window and creates the four application tabs.
    public StudentManagementGUI() {
        setTitle("Student Management System");
        setSize(950, 650);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // A JTabbedPane lets the user switch between the Home, Students, Tuition Fee and Reports screens.
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Home", createHomePanel());
        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Tuition Fee", createFeePanel());
        tabs.addTab("Reports", createReportPanel());
        add(tabs);

        refreshAll();
    }

    // -------------------- COMMON DESIGN --------------------
    // Creates a standard panel so all tabs share the same background, spacing and margins.
    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(new Color(244, 246, 249));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        return panel;
    }
    // Creates a heading label with the common font and colour used in the application.
    private JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 23));
        label.setForeground(new Color(30, 45, 74));
        return label;
    }
    // Creates a consistently styled button. The button action is connected elsewhere.
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 55, 88));
        button.setForeground(Color.WHITE);
        return button;
    }
    // Applies common row height, font, selection and header settings to a table.
    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(215, 227, 242));
        table.setSelectionForeground(new Color(30, 45, 74));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(230, 235, 242));
        table.setFillsViewportHeight(true);
    }

    // -------------------- HOME TAB --------------------
    // Builds the Home tab with a welcome message, summary cards, recent records and shortcuts.
    private JPanel createHomePanel() {
        JPanel panel = createMainPanel();

        JPanel welcome = new JPanel(new GridLayout(2, 1));
        welcome.setOpaque(false);
        welcome.add(createHeading("Welcome to Student Management"));
        JLabel subtitle = new JLabel("Manage student information and academic records.");
        subtitle.setForeground(new Color(100, 110, 125));
        welcome.add(subtitle);

        JPanel summary = new JPanel(new GridLayout(1, 2, 15, 0));
        summary.setOpaque(false);
        totalLabel = new JLabel("0");
        registeredLabel = new JLabel("0");
        summary.add(createSummaryCard("Total Students", totalLabel, new Color(65, 105, 160)));
        summary.add(createSummaryCard("Registered Students", registeredLabel, new Color(55, 135, 105)));

        JPanel top = new JPanel(new BorderLayout(0, 15));
        top.setOpaque(false);
        top.add(welcome, BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);

        String[] columns = {"Student ID", "Student Name", "Course", "Student Type", "Registration"};
        recentModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable recentTable = new JTable(recentModel);
        styleTable(recentTable);

        JPanel recentPanel = new JPanel(new BorderLayout(8, 8));
        recentPanel.setBackground(Color.WHITE);
        recentPanel.setBorder(BorderFactory.createTitledBorder("Recent Student Records"));
        recentPanel.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        JPanel quickButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        quickButtons.setOpaque(false);
        JButton manageButton = createButton("Manage Students");
        JButton reportsButton = createButton("View Reports");
        quickButtons.add(manageButton);
        quickButtons.add(reportsButton);
        manageButton.addActionListener(e -> tabs.setSelectedIndex(1));
        reportsButton.addActionListener(e -> {
            tabs.setSelectedIndex(3);
            generateReport();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(recentPanel, BorderLayout.CENTER);
        panel.add(quickButtons, BorderLayout.SOUTH);
        return panel;
    }

    // Builds one dashboard card. Its value label is updated when the student list changes.
    private JPanel createSummaryCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 229, 235)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(100, 110, 125));
        value.setFont(new Font("Arial", Font.BOLD, 30));
        value.setForeground(accent);
        card.add(titleLabel);
        card.add(value);
        return card;
    }

    // Recalculates the dashboard totals and displays up to five of the newest student records.
    private void updateDashboard() {
        int registered = 0;
        recentModel.setRowCount(0);

        for (Student student : students) {
            if (student.checkRegistration()) {
                registered++;
            }
        }

        totalLabel.setText(String.valueOf(students.size()));
        registeredLabel.setText(String.valueOf(registered));

        // Show up to five newest records, starting from the end of the list.
        for (int i = students.size() - 1; i >= 0 && i >= students.size() - 5; i--) {
            Student student = students.get(i);
            recentModel.addRow(new Object[] {
                student.getStudentId(), student.getName(), student.getCourse(),
                student.getStudentType(),
                student.checkRegistration() ? "Registered" : "Pending"
            });
        }
    }

    // -------------------- STUDENTS TAB --------------------
    // Builds the Students tab: student form, action buttons and the student records table.
    private JPanel createStudentPanel() {
        JPanel panel = createMainPanel();
        panel.add(createHeading("Student Management"), BorderLayout.NORTH);

        // Main form uses two sections so the Extra Details area
        // can take the full width instead of being squeezed into one grid cell.
        JPanel form = new JPanel(new BorderLayout(8, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Student Information"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JPanel basicFields = new JPanel(new GridLayout(0, 4, 8, 8));
        basicFields.setOpaque(false);

        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        courseField = new JTextField();
        semesterField = new JTextField();
        cgpaField = new JTextField();
        typeBox = new JComboBox<>(new String[] {
            "General Student", "Undergraduate Student", "Postgraduate Student"
        });
        scholarshipBox = new JCheckBox("Eligible");
        discountField = new JTextField();
        researchTopicField = new JTextField();
        researchLevyField = new JTextField();

        basicFields.add(new JLabel("Student ID:")); basicFields.add(idField);
        basicFields.add(new JLabel("Student Name:")); basicFields.add(nameField);
        basicFields.add(new JLabel("Age:")); basicFields.add(ageField);
        basicFields.add(new JLabel("Course:")); basicFields.add(courseField);
        basicFields.add(new JLabel("Semester:")); basicFields.add(semesterField);
        basicFields.add(new JLabel("CGPA:")); basicFields.add(cgpaField);
        basicFields.add(new JLabel("Student Type:")); basicFields.add(typeBox);

        // Each type-specific row uses the full width of the Extra Details box.
        scholarshipPanel = new JPanel(new GridLayout(1, 4, 8, 5));
        scholarshipPanel.setOpaque(false);
        scholarshipPanel.add(new JLabel("Scholarship:"));
        scholarshipPanel.add(scholarshipBox);
        scholarshipPanel.add(new JLabel("Discount (%):"));
        scholarshipPanel.add(discountField);

        researchPanel = new JPanel(new GridLayout(1, 4, 8, 5));
        researchPanel.setOpaque(false);
        researchPanel.add(new JLabel("Research Topic:"));
        researchPanel.add(researchTopicField);
        researchPanel.add(new JLabel("Research Levy (%):"));
        researchPanel.add(researchLevyField);

        JPanel extraDetails = new JPanel();
        extraDetails.setLayout(new BoxLayout(extraDetails, BoxLayout.Y_AXIS));
        extraDetails.setBackground(Color.WHITE);
        extraDetails.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Extra Details"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        extraDetails.add(scholarshipPanel);
        extraDetails.add(researchPanel);

        scholarshipPanel.setVisible(false);
        researchPanel.setVisible(false);

        form.add(basicFields, BorderLayout.NORTH);
        form.add(extraDetails, BorderLayout.CENTER);
        // When the user changes student type, update which extra fields are visible.
       
        typeBox.addActionListener(e -> updateStudentTypeFields());

        JButton addButton = createButton("Add Student");
        JButton searchButton = createButton("Search");
        JButton registerButton = createButton("Register");
        editButton = createButton("Edit Student");
        JButton deleteButton = createButton("Delete Student");
        JButton clearButton = createButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(searchButton);
        buttons.add(registerButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel upper = new JPanel(new BorderLayout(0, 8));
        upper.setOpaque(false);
        upper.add(form, BorderLayout.CENTER);
        upper.add(buttons, BorderLayout.SOUTH);

        String[] columns = {"Student ID", "Name", "Age", "Course", "Semester", "CGPA", "Student Type", "Registered"};
        studentModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        // JTable presents the student data; the model controls its columns and displayed rows.
        studentTable = new JTable(studentModel);
        styleTable(studentTable);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Student List"));
        tablePanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        panel.add(upper, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);

        // ActionListeners respond to button clicks and call the matching methods.
        addButton.addActionListener(e -> addStudent());
        searchButton.addActionListener(e -> searchStudent());
        registerButton.addActionListener(e -> registerStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        return panel;
    }

    // Shows scholarship inputs for undergraduate students or research inputs for postgraduate students.
    private void updateStudentTypeFields() {
        String type = (String) typeBox.getSelectedItem();

        scholarshipPanel.setVisible("Undergraduate Student".equals(type));
        researchPanel.setVisible("Postgraduate Student".equals(type));

        // Recalculate the form size after showing or hiding the extra fields.
        scholarshipPanel.getParent().revalidate();
        scholarshipPanel.getParent().repaint();
    }

    // Creates a student from the form, checks for a duplicate ID, then adds and displays the record.
    private void addStudent() {
        try {
            Student student = createStudentFromForm(false);
            if (findStudent(student.getStudentId()) != null) {
                JOptionPane.showMessageDialog(this, "Student ID already exists.");
                return;
            }
            students.add(student);
            refreshAll();
            clearForm();
            JOptionPane.showMessageDialog(this, "Student added successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in the numeric fields.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // Builds the correct object according to the student type selected in the form.
    private Student createStudentFromForm(boolean registered) {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || course.isEmpty()) {
            throw new IllegalArgumentException("Please complete Student ID, Name and Course.");
        }

        // Text fields return Strings, so convert numeric values before using them in calculations.
        int age = Integer.parseInt(ageField.getText().trim());
        int semester = Integer.parseInt(semesterField.getText().trim());
        double cgpa = Double.parseDouble(cgpaField.getText().trim());

        if (age < 1 || age > 100) throw new IllegalArgumentException("Age must be between 1 and 100.");
        if (semester < 1 || semester > 20) throw new IllegalArgumentException("Semester must be between 1 and 20.");
        if (cgpa < 0 || cgpa > 4) throw new IllegalArgumentException("CGPA must be between 0 and 4.0.");

        String type = (String) typeBox.getSelectedItem();

        // Create an UndergraduateStudent object so its scholarship data and overridden methods are available.

        if ("Undergraduate Student".equals(type)) {
            double discount = discountField.getText().trim().isEmpty()
                    ? 0 : Double.parseDouble(discountField.getText().trim());
            if (discount < 0 || discount > 100) {
                throw new IllegalArgumentException("Discount must be between 0 and 100.");
            }
            return new UndergraduateStudent(id, name, age, course, semester,
                    cgpa, registered, scholarshipBox.isSelected(), discount);
        }

        // Create a PostgraduateStudent object so its research data and overridden methods are available.

        if ("Postgraduate Student".equals(type)) {
            String topic = researchTopicField.getText().trim();
            if (topic.isEmpty()) throw new IllegalArgumentException("Please enter the research topic.");
            double levy = Double.parseDouble(researchLevyField.getText().trim());
            if (levy < 0) throw new IllegalArgumentException("Research levy cannot be negative.");
            return new PostgraduateStudent(id, name, age, course, semester,
                    cgpa, registered, topic, levy);
        }

        return new Student(id, name, age, course, semester, cgpa, registered);
    }

    // Searches by Student ID and displays the matching student information.
    private void searchStudent() {
        String id = JOptionPane.showInputDialog(this, "Enter Student ID:");
        if (id == null || id.trim().isEmpty()) return;

        Student student = findStudent(id.trim());
        if (student == null) {
            JOptionPane.showMessageDialog(this, "Student not found.");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Student ID: " + student.getStudentId()
                + "\nName: " + student.getName()
                + "\nAge: " + student.getAge()
                + "\nCourse: " + student.getCourse()
                + "\nSemester: " + student.getSemester()
                + "\nCGPA: " + student.getCgpa()
                + "\nType: " + student.getStudentType()
                + "\nRegistration: " + (student.checkRegistration() ? "Registered" : "Pending"));
    }

    // Registers the row selected in the table, unless it has already been registered.
    private void registerStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student from the table.");
            return;
        }

        String id = studentModel.getValueAt(studentTable.convertRowIndexToModel(row), 0).toString();
        Student student = findStudent(id);
        if (student.checkRegistration()) {
            JOptionPane.showMessageDialog(this, "This student is already registered.");
            return;
        }

        student.registerStudent();
        refreshAll();
        JOptionPane.showMessageDialog(this, "Student registered successfully.");
    }

    // First click loads a selected record. The next click saves the changes.
    private void editStudent() {
        if (editingId == null) {
            int row = studentTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a student first.");
                return;
            }

            String id = studentModel.getValueAt(studentTable.convertRowIndexToModel(row), 0).toString();
            Student student = findStudent(id);
            loadStudentIntoForm(student);
            editingId = id;
            editButton.setText("Save Changes");
        } else {
            saveStudentChanges();
        }
    }
    
    // Copies an existing student details into the form so the user can edit them.
    private void loadStudentIntoForm(Student student) {
        idField.setText(student.getStudentId());
        nameField.setText(student.getName());
        ageField.setText(String.valueOf(student.getAge()));
        courseField.setText(student.getCourse());
        semesterField.setText(String.valueOf(student.getSemester()));
        cgpaField.setText(String.valueOf(student.getCgpa()));
        typeBox.setSelectedItem(student.getStudentType());

        if (student instanceof UndergraduateStudent) {
            UndergraduateStudent undergrad = (UndergraduateStudent) student;
            scholarshipBox.setSelected(undergrad.getScholarshipEligible());
            discountField.setText(String.valueOf(undergrad.getScholarshipDiscount()));
        } else if (student instanceof PostgraduateStudent) {
            PostgraduateStudent postgrad = (PostgraduateStudent) student;
            researchTopicField.setText(postgrad.getResearchTopic());
            researchLevyField.setText(String.valueOf(postgrad.getResearchLevy()));
        }
        updateStudentTypeFields();
    }
    
    // Validates the edited information and replaces the old object in the ArrayList.
    private void saveStudentChanges() {
        try {
            Student oldStudent = findStudent(editingId);
            Student newStudent = createStudentFromForm(oldStudent.checkRegistration());
            Student duplicate = findStudent(newStudent.getStudentId());

            if (duplicate != null && duplicate != oldStudent) {
                JOptionPane.showMessageDialog(this, "Another student already uses this ID.");
                return;
            }

            students.set(students.indexOf(oldStudent), newStudent);
            clearForm();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Student information updated.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers in the numeric fields.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // Deletes the selected record only after the user confirms the action.
    private void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        String id = studentModel.getValueAt(studentTable.convertRowIndexToModel(row), 0).toString();
        Student student = findStudent(id);
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + student.getName() + " (" + id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            students.remove(student);
            if (id.equals(editingId)) clearForm();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Student record deleted.");
        }
    }

    // Searches the list by ID. Returns the Student object if found, otherwise returns null.
    private Student findStudent(String id) {
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(id)) return student;
        }
        return null;
    }

    // Rebuilds the table rows using the latest information in the students ArrayList.
    private void refreshStudentTable() {
        studentModel.setRowCount(0);
        for (Student student : students) {
            studentModel.addRow(new Object[] {
                student.getStudentId(), student.getName(), student.getAge(),
                student.getCourse(), student.getSemester(), student.getCgpa(),
                student.getStudentType(), student.checkRegistration() ? "Yes" : "No"
            });
        }
    }

     // Clears the input fields and resets the form to add-new-student mode.
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        courseField.setText("");
        semesterField.setText("");
        cgpaField.setText("");
        discountField.setText("");
        researchTopicField.setText("");
        researchLevyField.setText("");
        scholarshipBox.setSelected(false);
        typeBox.setSelectedIndex(0);
        editingId = null;
        editButton.setText("Edit Student");
        updateStudentTypeFields();
    }

    // -------------------- TUITION FEE TAB --------------------
    // Builds the Tuition Fee tab and connects the Calculate button to its event handler.
    private JPanel createFeePanel() {
        JPanel panel = createMainPanel();
        panel.add(createHeading("Tuition Fee Calculator"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 12, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Fee Information"),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        feeIdField = new JTextField();
        feePerCreditField = new JTextField();
        creditHoursField = new JTextField();
        JButton calculateButton = createButton("Calculate Tuition Fee");
        feeResultLabel = new JLabel("Total Tuition Fee: RM 0.00", SwingConstants.CENTER);
        feeResultLabel.setFont(new Font("Arial", Font.BOLD, 19));
        feeResultLabel.setForeground(new Color(55, 125, 95));

        form.add(new JLabel("Student ID:")); form.add(feeIdField);
        form.add(new JLabel("Fee Per Credit (RM):")); form.add(feePerCreditField);
        form.add(new JLabel("Credit Hours:")); form.add(creditHoursField);
        form.add(calculateButton); form.add(feeResultLabel);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(form);
        panel.add(center, BorderLayout.CENTER);

        calculateButton.addActionListener(e -> calculateTuitionFee());
        return panel;
    }

    // Finds the selected student and calculates the fee using that student class method.
    private void calculateTuitionFee() {
        try {
            Student selectedStudent = findStudent(feeIdField.getText().trim());
            if (selectedStudent == null) {
                JOptionPane.showMessageDialog(this, "Student not found.");
                return;
            }

            double feePerCredit = Double.parseDouble(feePerCreditField.getText().trim());
            int creditHours = Integer.parseInt(creditHoursField.getText().trim());
            if (feePerCredit < 0 || creditHours <= 0) {
                JOptionPane.showMessageDialog(this, "Fee cannot be negative and credit hours must be positive.");
                return;
            }

        // Polymorphism: Java runs the overridden method belonging to the actual student object.
        // Polymorphism happens here: Student, UndergraduateStudent and PostgraduateStudent
        // can calculate the fee differently through their overridden method.
            double totalFee = selectedStudent.calculateTuitionFee(feePerCredit, creditHours);
            feeResultLabel.setText(String.format("Total Tuition Fee: RM %.2f", totalFee));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.");
        }
    }

    // -------------------- REPORTS TAB --------------------
    // Builds the Reports tab with a read-only text area and a Generate Report button.
    private JPanel createReportPanel() {
        JPanel panel = createMainPanel();
        panel.add(createHeading("Student Reports"), BorderLayout.NORTH);

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setBackground(Color.WHITE);
        reportArea.setMargin(new Insets(15, 15, 15, 15));

        JButton generateButton = createButton("Generate Report");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(generateButton);

        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        generateButton.addActionListener(e -> generateReport());
        return panel;
    }

    // Builds a report containing individual student details and summary statistics.
    private void generateReport() {
        StringBuilder report = new StringBuilder();
        int registered = 0;
        double totalCgpa = 0;

        report.append("STUDENT MANAGEMENT REPORT\n");
        report.append("====================================\n\n");

        if (students.isEmpty()) {
            report.append("No student records available.\n");
        }

        for (Student student : students) {
            report.append("Student ID: ").append(student.getStudentId()).append("\n");
            report.append("Name: ").append(student.getName()).append("\n");
            report.append("Student Type: ").append(student.getStudentType()).append("\n");
            report.append("Course: ").append(student.getCourse()).append("\n");
            report.append("CGPA: ").append(student.getCgpa()).append("\n");
            report.append("Academic Status: ").append(student.checkAcademicStatus()).append("\n");
            report.append("Registration: ")
                    .append(student.checkRegistration() ? "Registered" : "Pending")
                    .append("\n------------------------------------\n");

            if (student.checkRegistration()) registered++;
            totalCgpa += student.getCgpa();
        }

        double averageCgpa = students.isEmpty() ? 0 : totalCgpa / students.size();
        report.append("\nSUMMARY\n====================================\n");
        report.append("Total Students: ").append(students.size()).append("\n");
        report.append("Registered Students: ").append(registered).append("\n");
        report.append("Pending Registration: ").append(students.size() - registered).append("\n");
        report.append(String.format("Average CGPA: %.2f", averageCgpa));

        reportArea.setText(report.toString());
        reportArea.setCaretPosition(0);
    }

    // Refresh the student table, dashboard and report after a record changes.
    private void refreshAll() {
        if (studentModel != null) refreshStudentTable();
        if (totalLabel != null) updateDashboard();
        if (reportArea != null) generateReport();
    }
    }
