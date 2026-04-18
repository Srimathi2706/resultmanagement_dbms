package resultmanagement;

import java.sql.*;
import java.util.Scanner;

public class ResultManagementSystem {

    // Make sure your database name is correct here. Retained "project" from your code.
    static final String DB_URL = "jdbc:mysql://localhost:3306/result?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {

            while (true) {
                System.out.println("\n===== RESULT MANAGEMENT SYSTEM =====");
                System.out.println("1. View Students");
                System.out.println("2. View Courses");
                System.out.println("3. View Results");
                System.out.println("4. Add Student");
                System.out.println("5. Update Student Grade");
                System.out.println("6. Delete Student");
                System.out.println("7. Exit");
                System.out.print("Enter choice: ");

                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        viewStudents(conn);
                        break;

                    case 2:
                        viewCourses(conn);
                        break;

                    case 3:
                        viewResults(conn);
                        break;

                    case 4:
                        addStudent(conn, sc);
                        break;

                    case 5:
                        updateGrade(conn, sc);
                        break;

                    case 6:
                        deleteStudent(conn, sc);
                        break;

                    case 7:
                        System.out.println("Exiting...");
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 1. VIEW STUDENTS
    static void viewStudents(Connection conn) throws SQLException {
        String sql = "SELECT * FROM student";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Student List ---");
        while (rs.next()) {
            System.out.println(rs.getString("roll_no") + " | "
                    + rs.getString("name") + " | "
                    + rs.getString("department") + " | "
                    + rs.getInt("batch_year"));
        }
    }

    // 2. VIEW COURSES
    static void viewCourses(Connection conn) throws SQLException {
        String sql = "SELECT * FROM course";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Course List ---");
        while (rs.next()) {
            System.out.println(rs.getString("course_code") + " | "
                    + rs.getString("course_name") + " | "
                    + rs.getInt("credits"));
        }
    }

    // 3. VIEW RESULTS
    static void viewResults(Connection conn) throws SQLException {
        String sql = "SELECT * FROM result";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\n--- Results List ---");
        while (rs.next()) {
            System.out.println(rs.getString("result_id") + " | "
                    + rs.getString("roll_no") + " | "
                    + rs.getString("course_code") + " | "
                    + rs.getString("grade"));
        }
    }

    // 4. ADD STUDENT
    static void addStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Roll Number: ");
        String rollNo = sc.next();

        System.out.print("Enter Name: ");
        String name = sc.next();

        System.out.print("Enter Department: ");
        String dept = sc.next();

        System.out.print("Enter Batch Year: ");
        int year = sc.nextInt();

        // Avoid SQL Injection by Using Prepared Statements
        String sql = "INSERT INTO student VALUES (?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, rollNo);
        ps.setString(2, name);
        ps.setString(3, dept);
        ps.setInt(4, year);

        ps.executeUpdate();
        System.out.println("Student added successfully!");
    }

    // 5. UPDATE STUDENT GRADE
    static void updateGrade(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Result ID: ");
        String resultId = sc.next();

        System.out.print("Enter New Grade (e.g., A, B, C): ");
        String grade = sc.next();

        String sql = "UPDATE result SET grade=? WHERE result_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, grade);
        ps.setString(2, resultId);

        int rows = ps.executeUpdate();
        if(rows > 0) {
            System.out.println(rows + " row(s) updated successfully.");
        } else {
            System.out.println("No matching Result ID found.");
        }
    }

    // 6. DELETE STUDENT
    static void deleteStudent(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Enter Roll Number to Delete: ");
        String rollNo = sc.next();

        String sql = "DELETE FROM student WHERE roll_no=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, rollNo);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println(rows + " student(s) deleted.");
        } else {
             System.out.println("No matching Roll Number found.");
        }
    }
}
