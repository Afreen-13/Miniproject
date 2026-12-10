
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class StudentResult extends JFrame {

    // Store all student records
    static ArrayList<Student> students = new ArrayList<>();

    // GUI components
    JTextField nameField, rollField, classField;
    JTextField[] marksFields = new JTextField[5];
    JTextArea resultArea;

    String[] subjects = {
        "Java", "DSA", "DBMS", "Operating System", "Mathematics"
    };

    // Student class
    static class Student {
        String name, roll, studentClass;
        int[] marks;
        int total;
        double percentage, cgpa;
        String grade;
        int rank;

        Student(String name, String roll, String studentClass,
                int[] marks) {

            this.name = name;
            this.roll = roll;
            this.studentClass = studentClass;
            this.marks = marks;

            total = 0;

            for (int mark : marks) {
                total += mark;
            }

            percentage = total / 5.0;
            cgpa = percentage / 10.0;

            boolean failed = false;

            for (int mark : marks) {
                if (mark < 40) {
                    failed = true;
                    break;
                }
            }

            if (failed) {
                grade = "F";
            } else if (percentage >= 90) {
                grade = "A+";
            } else if (percentage >= 80) {
                grade = "A";
            } else if (percentage >= 70) {
                grade = "B+";
            } else if (percentage >= 60) {
                grade = "B";
            } else if (percentage >= 50) {
                grade = "C";
            } else {
                grade = "D";
            }
        }
    }

    // Constructor
    StudentResult() {

        setTitle("Student Result Processing System");
        setSize(750, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Heading
        JLabel heading = new JLabel(
            "STUDENT RESULT PROCESSING SYSTEM",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(new Color(25, 70, 130));

        mainPanel.add(heading, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Student Details and Marks")
        );

        nameField = new JTextField();
        rollField = new JTextField();
        classField = new JTextField();

        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Roll Number:"));
        inputPanel.add(rollField);

        inputPanel.add(new JLabel("Class:"));
        inputPanel.add(classField);

        for (int i = 0; i < 5; i++) {
            marksFields[i] = new JTextField();

            inputPanel.add(new JLabel(subjects[i] + " Marks:"));
            inputPanel.add(marksFields[i]);
        }

        // Buttons
        JButton calculateButton = new JButton("Calculate & Add");
        JButton saveButton = new JButton("Save All Reports");
        JButton viewButton = new JButton("View Students");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        buttonPanel.add(calculateButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(clearButton);

        // Result area
        resultArea = new JTextArea(15, 40);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Result / Report Card")
        );

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Button actions
        calculateButton.addActionListener(e -> calculateResult());

        saveButton.addActionListener(e -> saveReports());

        viewButton.addActionListener(e -> viewStudents());

        clearButton.addActionListener(e -> clearFields());

        setVisible(true);
    }

    // Calculate result and add student
    void calculateResult() {

        try {

            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();
            String studentClass = classField.getText().trim();

            if (name.isEmpty() || roll.isEmpty()
                    || studentClass.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this, "Please enter all student details."
                );
                return;
            }

            // Check duplicate roll number
            for (Student s : students) {

                if (s.roll.equalsIgnoreCase(roll)) {

                    JOptionPane.showMessageDialog(
                        this, "This roll number already exists."
                    );
                    return;
                }
            }

            int[] marks = new int[5];

            for (int i = 0; i < 5; i++) {

                String value = marksFields[i].getText().trim();

                if (value.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this, "Please enter all subject marks."
                    );
                    return;
                }

                marks[i] = Integer.parseInt(value);

                if (marks[i] < 0 || marks[i] > 100) {

                    JOptionPane.showMessageDialog(
                        this, "Marks must be between 0 and 100."
                    );
                    return;
                }
            }

            Student student = new Student(
                name, roll, studentClass, marks
            );

            students.add(student);

            // Calculate rank for all students
            calculateRanks();

            // Display student report
            displayStudent(student);

            JOptionPane.showMessageDialog(
                this, "Student result calculated successfully!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this, "Please enter valid numeric marks."
            );
        }
    }

    // Calculate rank among classmates
    static void calculateRanks() {

        for (Student s : students) {

            int rank = 1;

            for (Student other : students) {

                if (other.percentage > s.percentage) {
                    rank++;
                }
            }

            s.rank = rank;
        }
    }

    // Display individual report
    void displayStudent(Student s) {

        StringBuilder report = new StringBuilder();

        report.append("\n========== STUDENT REPORT CARD ==========\n");
        report.append("Name: ").append(s.name).append("\n");
        report.append("Roll Number: ").append(s.roll).append("\n");
        report.append("Class: ").append(s.studentClass).append("\n");

        report.append("-----------------------------------------\n");

        for (int i = 0; i < 5; i++) {

            report.append(subjects[i])
                  .append(": ")
                  .append(s.marks[i])
                  .append("/100\n");
        }

        report.append("-----------------------------------------\n");

        report.append("Total Marks: ")
              .append(s.total).append("/500\n");

        report.append("Percentage: ")
              .append(String.format("%.2f", s.percentage))
              .append("%\n");

        report.append("Grade: ").append(s.grade).append("\n");

        report.append("CGPA: ")
              .append(String.format("%.2f", s.cgpa))
              .append("\n");

        report.append("Class Rank: ").append(s.rank).append("\n");

        report.append("=========================================\n");

        resultArea.setText(report.toString());
    }

    // Save all reports into text file
    void saveReports() {

        if (students.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "No student records available to save."
            );
            return;
        }

        calculateRanks();

        File folder = new File("reports");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(folder, "StudentReports.txt");

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, false))) {

            writer.write("STUDENT RESULT PROCESSING SYSTEM");
            writer.newLine();
            writer.write("ALL STUDENT REPORT CARDS");
            writer.newLine();
            writer.write("=========================================");
            writer.newLine();

            for (Student s : students) {

                writer.newLine();
                writer.write("Name: " + s.name);
                writer.newLine();

                writer.write("Roll Number: " + s.roll);
                writer.newLine();

                writer.write("Class: " + s.studentClass);
                writer.newLine();

                for (int i = 0; i < 5; i++) {

                    writer.write(
                        subjects[i] + ": " + s.marks[i] + "/100"
                    );

                    writer.newLine();
                }

                writer.write("Total: " + s.total + "/500");
                writer.newLine();

                writer.write(
                    "Percentage: " +
                    String.format("%.2f", s.percentage) + "%"
                );

                writer.newLine();

                writer.write("Grade: " + s.grade);
                writer.newLine();

                writer.write(
                    "CGPA: " + String.format("%.2f", s.cgpa)
                );

                writer.newLine();

                writer.write("Rank: " + s.rank);
                writer.newLine();

                writer.write("-----------------------------------------");
                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                this,
                "All reports saved successfully!\n" +
                file.getAbsolutePath()
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this, "Error saving file: " + ex.getMessage()
            );
        }
    }

    // View all student records
    void viewStudents() {

        if (students.isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "No student records available."
            );
            return;
        }

        calculateRanks();

        StringBuilder data = new StringBuilder();

        data.append("========== ALL STUDENT RESULTS ==========\n");

        for (Student s : students) {

            data.append("\nName: ").append(s.name);
            data.append("\nRoll Number: ").append(s.roll);

            data.append("\nTotal: ").append(s.total);

            data.append("\nPercentage: ")
                .append(String.format("%.2f", s.percentage))
                .append("%");

            data.append("\nGrade: ").append(s.grade);
            data.append("\nCGPA: ")
                .append(String.format("%.2f", s.cgpa));

            data.append("\nRank: ").append(s.rank);

            data.append("\n-----------------------------------------\n");
        }

        resultArea.setText(data.toString());
    }

    // Clear input fields
    void clearFields() {

        nameField.setText("");
        rollField.setText("");
        classField.setText("");

        for (int i = 0; i < 5; i++) {
            marksFields[i].setText("");
        }

        resultArea.setText("");
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StudentResult();
        });
    }
}
