import java.io.*;
import java.util.*;

/**
 * Student Management System
 * A beginner-friendly console application with file-based storage.
 */
public class StudentManagementSystem {
    private static final String FILE_NAME = "students.txt";
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Integer, Student> students = new LinkedHashMap<>();

    static class Student {
        int id;
        String name;
        int age;
        String course;
        double marks;

        Student(int id, String name, int age, String course, double marks) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.course = course;
            this.marks = marks;
        }

        String grade() {
            if (marks >= 90) return "A+";
            if (marks >= 80) return "A";
            if (marks >= 70) return "B";
            if (marks >= 60) return "C";
            if (marks >= 50) return "D";
            return "F";
        }

        String toFileLine() {
            return id + "|" + name.replace("|", " ") + "|" + age + "|"
                    + course.replace("|", " ") + "|" + marks;
        }
    }

    public static void main(String[] args) {
        loadStudents();
        System.out.println("=================================");
        System.out.println("     STUDENT MANAGEMENT SYSTEM");
        System.out.println("=================================");

        while (true) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> showStatistics();
                case 0 -> {
                    saveStudents();
                    System.out.println("Data saved. Thank you for using the system!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n------------- MENU -------------");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search student by ID");
        System.out.println("4. Update student");
        System.out.println("5. Delete student");
        System.out.println("6. Show class statistics");
        System.out.println("0. Save and exit");
        System.out.println("--------------------------------");
    }

    private static void addStudent() {
        int id = readInt("Student ID: ");
        if (students.containsKey(id)) {
            System.out.println("A student with this ID already exists.");
            return;
        }

        String name = readText("Student name: ");
        int age = readInt("Age: ");
        String course = readText("Course: ");
        double marks = readMarks();

        students.put(id, new Student(id, name, age, course, marks));
        saveStudents();
        System.out.println("Student added successfully.");
    }

    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.printf("%-8s %-22s %-6s %-18s %-8s %-6s%n",
                "ID", "NAME", "AGE", "COURSE", "MARKS", "GRADE");
        System.out.println("---------------------------------------------------------------------");
        for (Student s : students.values()) {
            printStudent(s);
        }
    }

    private static void searchStudent() {
        int id = readInt("Enter student ID to search: ");
        Student s = students.get(id);
        if (s == null) {
            System.out.println("Student not found.");
        } else {
            System.out.println("\nStudent details:");
            printStudent(s);
        }
    }

    private static void updateStudent() {
        int id = readInt("Enter student ID to update: ");
        Student s = students.get(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Press Enter to keep the existing value.");
        System.out.print("Name [" + s.name + "]: ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty()) s.name = name;

        System.out.print("Age [" + s.age + "]: ");
        String ageText = scanner.nextLine().trim();
        if (!ageText.isEmpty()) {
            try {
                int age = Integer.parseInt(ageText);
                if (age > 0 && age < 120) s.age = age;
                else System.out.println("Invalid age. Keeping previous age.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid age. Keeping previous age.");
            }
        }

        System.out.print("Course [" + s.course + "]: ");
        String course = scanner.nextLine().trim();
        if (!course.isEmpty()) s.course = course;

        System.out.print("Marks [" + s.marks + "]: ");
        String marksText = scanner.nextLine().trim();
        if (!marksText.isEmpty()) {
            try {
                double marks = Double.parseDouble(marksText);
                if (marks >= 0 && marks <= 100) s.marks = marks;
                else System.out.println("Invalid marks. Keeping previous marks.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid marks. Keeping previous marks.");
            }
        }

        saveStudents();
        System.out.println("Student record updated.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter student ID to delete: ");
        Student removed = students.remove(id);
        if (removed == null) {
            System.out.println("Student not found.");
        } else {
            saveStudents();
            System.out.println("Student record deleted.");
        }
    }

    private static void showStatistics() {
        if (students.isEmpty()) {
            System.out.println("No records available for statistics.");
            return;
        }

        double total = 0;
        Student topper = null;
        for (Student s : students.values()) {
            total += s.marks;
            if (topper == null || s.marks > topper.marks) topper = s;
        }

        System.out.printf("Total students : %d%n", students.size());
        System.out.printf("Average marks  : %.2f%n", total / students.size());
        System.out.printf("Topper         : %s (%.2f marks)%n", topper.name, topper.marks);
    }

    private static void printStudent(Student s) {
        System.out.printf("%-8d %-22s %-6d %-18s %-8.2f %-6s%n",
                s.id, s.name, s.age, s.course, s.marks, s.grade());
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value > 0) return value;
                System.out.println("Please enter a positive number.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readMarks() {
        while (true) {
            System.out.print("Marks (0-100): ");
            try {
                double marks = Double.parseDouble(scanner.nextLine().trim());
                if (marks >= 0 && marks <= 100) return marks;
                System.out.println("Marks must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid marks.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static void loadStudents() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length == 5) {
                    try {
                        Student s = new Student(
                                Integer.parseInt(parts[0]),
                                parts[1],
                                Integer.parseInt(parts[2]),
                                parts[3],
                                Double.parseDouble(parts[4]));
                        students.put(s.id, s);
                    } catch (NumberFormatException ignored) {
                        // Skip a damaged record and continue loading the others.
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load saved records: " + e.getMessage());
        }
    }

    private static void saveStudents() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student s : students.values()) writer.println(s.toFileLine());
        } catch (IOException e) {
            System.out.println("Could not save records: " + e.getMessage());
        }
    }
}
