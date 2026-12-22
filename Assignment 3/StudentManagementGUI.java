import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** GUI for the Assignment 2 Student Management System. */
public class StudentManagementGUI extends JFrame {

    private final ArrayList<Student> students = new ArrayList<>();
    private final Course[] courses = {
        new Course("CS101", "Object Oriented Programming", 3, 250.00),
        new Course("IT701", "Research in Information Technology", 4, 300.00)
    };

    // Input components
    final JComboBox<String> typeBox = new JComboBox<>(
            new String[] {"General", "Undergraduate", "Postgraduate"});
    final JTextField idField = new JTextField(14);
    final JTextField nameField = new JTextField(14);
    final JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(20, 16, 100, 1));
    final JTextField programmeField = new JTextField(14);
    final JSpinner semesterSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    final JTextField cgpaField = new JTextField(14);
    final JCheckBox scholarshipBox = new JCheckBox("Scholarship eligible");
    final JTextField rateField = new JTextField("0", 14);
    final JTextField topicField = new JTextField(14);
    private final JLabel rateLabel = new JLabel("Discount / levy (%)");
    final JComboBox<String> courseBox = new JComboBox<>();

    // Output components
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Name", "Type", "Semester", "CGPA", "Registered"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    final JTable table = new JTable(model);
    final JTextArea output = new JTextArea(10, 60);

    // Buttons
    final JButton addButton = new JButton("Add Student");
    final JButton feeButton = new JButton("Register & Calculate Fee");
    final JButton allButton = new JButton("Compare All Fees");
    final JButton semesterButton = new JButton("Next Semester");
    final JButton searchButton = new JButton("Search by ID");
    final JButton clearButton = new JButton("Clear");

    public StudentManagementGUI() {
        super("Student Management System");
        for (Course c : courses) {
            courseBox.addItem(c.getCourseCode() + " - " + c.getCourseName());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Student details"));
        addRow(form, new JLabel("Student type"), typeBox);
        addRow(form, new JLabel("Student ID"), idField);
        addRow(form, new JLabel("Name"), nameField);
        addRow(form, new JLabel("Age"), ageSpinner);
        addRow(form, new JLabel("Programme"), programmeField);
        addRow(form, new JLabel("Semester"), semesterSpinner);
        addRow(form, new JLabel("CGPA (0 - 4)"), cgpaField);
        addRow(form, new JLabel("Scholarship"), scholarshipBox);
        addRow(form, rateLabel, rateField);
        addRow(form, new JLabel("Research topic"), topicField);
        addRow(form, new JLabel("Course to register"), courseBox);

        JPanel buttons = new JPanel(new GridLayout(2, 3, 6, 6));
        for (JButton b : new JButton[] {addButton, feeButton, allButton,
                semesterButton, searchButton, clearButton}) {
            buttons.add(b);
        }

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        add(left, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Event handlers
        typeBox.addActionListener(e -> updateFields());
        addButton.addActionListener(e -> addStudent());
        feeButton.addActionListener(e -> registerAndCalculate());
        allButton.addActionListener(e -> compareAllFees());
        semesterButton.addActionListener(e -> nextSemester());
        searchButton.addActionListener(e -> search());
        clearButton.addActionListener(e -> clearForm());

        loadSampleData();
        updateFields();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel panel, JLabel label, JComponent field) {
        panel.add(label);
        panel.add(field);
    }

    /** Enables only the fields that apply to the chosen student type. */
    private void updateFields() {
        String type = (String) typeBox.getSelectedItem();
        boolean undergraduate = type.equals("Undergraduate");
        boolean postgraduate = type.equals("Postgraduate");
        scholarshipBox.setEnabled(undergraduate);
        rateField.setEnabled(undergraduate || postgraduate);
        topicField.setEnabled(postgraduate);
        rateLabel.setText(undergraduate ? "Discount (%)"
                : postgraduate ? "Research levy (%)" : "Discount / levy (%)");
    }

    /** Validates the form, then creates the matching object. */
    private void addStudent() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String programme = programmeField.getText().trim();
        String type = (String) typeBox.getSelectedItem();
        if (id.isEmpty() || name.isEmpty() || programme.isEmpty()) {
            showError("Please fill in ID, name and programme.");
            return;
        }
        if (new StudentReport().searchStudent(toArray(), id) != null) {
            showError("This student ID already exists.");
            return;
        }
        try {
            double cgpa = readNumber(cgpaField, 4);
            double rate = type.equals("General") ? 0 : readNumber(rateField, 100);
            int age = (Integer) ageSpinner.getValue();
            int semester = (Integer) semesterSpinner.getValue();

            // Polymorphic reference: a Student variable holds any subclass object
            Student student;
            if (type.equals("Undergraduate")) {
                student = new UndergraduateStudent(id, name, age, programme, semester,
                        cgpa, false, scholarshipBox.isSelected(), rate);
            } else if (type.equals("Postgraduate")) {
                student = new PostgraduateStudent(id, name, age, programme, semester,
                        cgpa, false, topicField.getText().trim(), rate);
            } else {
                student = new Student(id, name, age, programme, semester, cgpa, false);
            }
            students.add(student);
            refreshTable();
            output.setText("Added " + student.getStudentType() + ": " + name);
        } catch (NumberFormatException ex) {
            showError("CGPA must be 0 to 4. Discount or levy must be 0 to 100.");
        }
    }

    private double readNumber(JTextField field, double maximum) {
        double value = Double.parseDouble(field.getText().trim());
        if (!(value >= 0 && value <= maximum)) {
            throw new NumberFormatException();
        }
        return value;
    }

    private void registerAndCalculate() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        Course course = courses[courseBox.getSelectedIndex()];
        Registration registration = new Registration(
                "R-" + student.getStudentId() + "-" + course.getCourseCode(), student, course);
        registration.registerCourse();
        refreshTable();

        double basic = course.getFeePerCredit() * course.getCreditHours();
        // Polymorphism: calculateFee() calls the overridden calculateTuitionFee()
        output.setText(String.format(
                "Registration ID : %s%nStudent         : %s%nType            : %s%n"
                + "Course          : %s%nAcademic status : %s%n"
                + "Basic fee       : RM %.2f%nAmount to pay   : RM %.2f",
                registration.getRegistrationId(), student.getName(),
                student.getStudentType(), course.getCourseName(),
                student.checkAcademicStatus(), basic, registration.calculateFee()));
    }

    /** One loop, one method call, a different result for each object type. */
    private void compareAllFees() {
        Course course = courses[courseBox.getSelectedIndex()];
        StringBuilder text = new StringBuilder("Fees for " + course.getCourseName() + "\n\n");
        for (Student student : students) {
            double fee = student.calculateTuitionFee(
                    course.getFeePerCredit(), course.getCreditHours());
            text.append(String.format("%-7s %-14s %-22s RM %8.2f%n", student.getStudentId(),
                    student.getName(), student.getStudentType(), fee));
        }
        output.setText(text.toString());
    }

    private void nextSemester() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        int before = student.getSemester();
        student.updateSemester();
        refreshTable();
        output.setText(before == student.getSemester() ? "Maximum semester reached."
                : student.getName() + " is now in semester " + student.getSemester());
    }

    private void search() {
        String id = idField.getText().trim();
        Student found = new StudentReport().searchStudent(toArray(), id);
        if (found == null) {
            showError("Student not found. Type an ID in the Student ID box.");
            return;
        }
        int row = students.indexOf(found);
        table.setRowSelectionInterval(row, row);
        output.setText("Found: " + found.getName() + " (" + found.getStudentType() + ")");
    }

    private void clearForm() {
        for (JTextField f : new JTextField[] {idField, nameField, programmeField,
                cgpaField, topicField}) {
            f.setText("");
        }
        rateField.setText("0");
        scholarshipBox.setSelected(false);
        typeBox.setSelectedIndex(0);
        ageSpinner.setValue(20);
        semesterSpinner.setValue(1);
        table.clearSelection();
        output.setText("");
    }

    private Student selectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Please select a student in the table first.");
            return null;
        }
        return students.get(row);
    }

    private Student[] toArray() {
        return students.toArray(new Student[0]);
    }

    private void refreshTable() {
        int selected = table.getSelectedRow();
        model.setRowCount(0);
        for (Student s : students) {
            model.addRow(new Object[] {s.getStudentId(), s.getName(), s.getStudentType(),
                s.getSemester(), String.format("%.2f", s.getCgpa()),
                s.checkRegistration() ? "Yes" : "No"});
        }
        if (selected >= 0) {
            table.setRowSelectionInterval(selected, selected);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check input", JOptionPane.ERROR_MESSAGE);
    }

    private void loadSampleData() {
        students.add(new Student("S1001", "Alex Tan", 20, "Computer Science", 2, 3.80, false));
        students.add(new Student("S1002", "Sarah Lim", 21, "Information Technology", 3, 3.20, true));
        students.add(new UndergraduateStudent("S1003", "Jason Lee", 20, "Computer Science",
                2, 3.75, false, true, 20.0));
        students.add(new PostgraduateStudent("S1004", "Mei Wong", 24,
                "Master of Information Technology", 1, 3.80, false, "Cybersecurity", 10.0));
        refreshTable();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentManagementGUI().setVisible(true));
    }
}
