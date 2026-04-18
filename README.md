# Result Management System

A comprehensive, Java-based Desktop Application for managing student results, courses, and generating professional academic marksheets. This project includes both a Command-Line Interface (CLI) and a Graphical User Interface (GUI) built with Java Swing.

## 🚀 Features

### Graphical User Interface (GUI)
- **Modern Look & Feel:** Utilizes the Nimbus Look & Feel with custom UI/UX enhancements.
- **Student Management:** Complete CRUD operations for student records.
- **Course Management:** Manage course codes, names, and credits seamlessly.
- **Result Management:** Record and update grades for students across multiple courses.
- **Marksheet Generation:** Instantly generate professional, structured marksheets for students, calculating their GPA automatically based on their grades and credits.
- **Export to PNG:** Download the generated marksheet as a high-quality PNG image.

### Command-Line Interface (CLI)
- A lightweight CLI alternative (`ResultManagementSystem.java`) to perform basic operations like viewing, adding, updating, and deleting student results right from the terminal.

## 🛠️ Tech Stack

- **Language:** Java
- **UI Framework (GUI):** Java Swing, AWT
- **Database:** MySQL
- **Connectivity:** JDBC (Java Database Connectivity)

## 📋 Prerequisites

Before running the application, make sure you have the following installed:
- [Java Development Kit (JDK)](https://www.oracle.com/java/technologies/downloads/)
- [MySQL Server](https://dev.mysql.com/downloads/mysql/)
- [MySQL JDBC Connector (`mysql-connector-j.jar`)](https://dev.mysql.com/downloads/connector/j/)

## ⚙️ Database Setup

1. Open your MySQL client or a GUI tool like MySQL Workbench.
2. Run the following SQL commands to create the database and necessary tables:

```sql
CREATE DATABASE result;
USE result;

CREATE TABLE student (
    roll_no VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50),
    batch_year INT
);

CREATE TABLE course (
    course_code VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    credits INT NOT NULL
);

CREATE TABLE result (
    result_id VARCHAR(20) PRIMARY KEY,
    roll_no VARCHAR(20),
    course_code VARCHAR(20),
    grade VARCHAR(5),
    FOREIGN KEY (roll_no) REFERENCES student(roll_no) ON DELETE CASCADE,
    FOREIGN KEY (course_code) REFERENCES course(course_code) ON DELETE CASCADE
);
```

> **Note:** The default database credentials in the project are set to:
> - **Username:** `root`
> - **Password:** `dbms`
> 
> *If your MySQL credentials differ, please update the `USER` and `PASS` constants in both `ResultManagementSystem.java` and `ResultGUI.java`.*

## 🚀 How to Run

1. **Clone the repository:**
   ```sh
   git clone https://github.com/your-username/result-management-system.git
   cd result-management-system
   ```

2. **Add JDBC Driver:**
   Ensure `mysql-connector-j.jar` is added to your project's build path/classpath.

3. **Compile and Run the GUI Version:**
   Compile and run the `ResultGUI.java` file.
   ```sh
   javac ResultGUI.java
   java ResultGUI
   ```

4. **Compile and Run the CLI Version:**
   Compile and run the `ResultManagementSystem.java` file.
   ```sh
   javac -d . ResultManagementSystem.java
   java resultmanagement.ResultManagementSystem
   ```

## 🖼️ Screenshots

*(Replace the placeholder links below with actual paths to your screenshots after uploading them)*

- **Student Management:** `![Student Panel](path/to/image.png)`
- **Marksheet Generator:** `![Marksheet Panel](path/to/image.png)`
- **Exported Marksheet:** `![Sample Marksheet](path/to/image.png)`

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](https://github.com/your-username/result-management-system/issues) if you want to contribute.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
