
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.*;
import javax.imageio.ImageIO;

public class ResultGUI {

    // Ensure this DB_URL matches your MySQL configuration and the database name is "result"
    static final String DB_URL = "jdbc:mysql://localhost:3306/result?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    JFrame frame;

    // Custom Colors & Fonts
    Color primaryColor = new Color(52, 152, 219);      // Blue
    Color successColor = new Color(46, 204, 113);      // Green
    Color warningColor = new Color(241, 196, 15);      // Yellow
    Color dangerColor = new Color(231, 76, 60);        // Red
    Color bgColor = new Color(245, 247, 250);          // Light Gray
    Color darkOverlay = new Color(44, 62, 80);         // Dark Slate
    
    Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
    Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    Font headerFont = new Font("Segoe UI", Font.BOLD, 16);

    public ResultGUI() {
        setModernLookAndFeel();

        frame = new JFrame("Result Management System");
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null); // Center Window
        frame.getContentPane().setBackground(bgColor);

        // Header Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(darkOverlay);
        titlePanel.setPreferredSize(new Dimension(1000, 70));
        titlePanel.setLayout(new GridBagLayout());
        JLabel titleLabel = new JLabel("Result Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setIconTextGap(15);
        titlePanel.add(titleLabel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(boldFont);
        tabs.setBackground(Color.WHITE);
        
        tabs.addTab("  Student  ", studentPanel());
        tabs.addTab("  Course   ", coursePanel());
        tabs.addTab("  Result   ", resultPanel());
        tabs.addTab("  Marksheet  ", marksheetPanel()); // NEW MARKSHEET TAB
        
        tabs.setBorder(new EmptyBorder(10, 10, 10, 10));

        frame.setLayout(new BorderLayout());
        frame.add(titlePanel, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void setModernLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    
                    // Specific Nimbus UI customizations for a cleaner look
                    UIManager.put("control", Color.WHITE);
                    UIManager.put("nimbusBase", primaryColor);
                    UIManager.put("nimbusFocus", new Color(0, 0, 0, 0)); // Remove focus rings
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Nimbus Look and Feel not found. Using default.");
        }
    }

    // ================= HELPER METHODS =================
    private void styleButton(JButton btn, Color bgColor) {
        btn.setFont(boldFont);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        // If not using Nimbus, ensure it looks flat
        btn.setBorderPainted(false); 
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 40));
    }

    private void styleTable(JTable table) {
        table.setFont(mainFont);
        table.setRowHeight(40); // Increased row height for readability
        table.setSelectionBackground(new Color(189, 224, 254)); // Light Blue Selection
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 230, 230));
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(headerFont);
        header.setBackground(darkOverlay);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 50));

        // Center align text
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i = 0; i < table.getColumnCount(); i++){
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private JPanel createButtonPanel(JButton... buttons) {
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 15));
        btnPanel.setBackground(bgColor);
        for (JButton btn : buttons) {
            btnPanel.add(btn);
        }
        return btnPanel;
    }

    private int showFormDialog(String title, JPanel inputPanel) {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        return JOptionPane.showConfirmDialog(frame, inputPanel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }

    private JPanel createInputPanel(JLabel[] labels, JTextField[] fields) {
        JPanel inputPanel = new JPanel(new GridLayout(labels.length, 2, 10, 20));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        for (int i = 0; i < labels.length; i++) {
            labels[i].setFont(boldFont);
            fields[i].setFont(mainFont);
            fields[i].setPreferredSize(new Dimension(200, 35));
            inputPanel.add(labels[i]);
            inputPanel.add(fields[i]);
        }
        return inputPanel;
    }

    // ================= MARKSHEET FEATURE (NEW) =================
    JPanel marksheetPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(bgColor);

        // TOP CONTROLS (Input + Action Buttons)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        
        JLabel lblRoll = new JLabel("Enter Student Roll No:");
        lblRoll.setFont(headerFont);
        JTextField txtRoll = new JTextField(15);
        txtRoll.setFont(mainFont);
        txtRoll.setPreferredSize(new Dimension(200, 38));
        
        JButton btnGenerate = new JButton("Generate Marksheet");
        styleButton(btnGenerate, primaryColor);
        btnGenerate.setPreferredSize(new Dimension(180, 40));

        JButton btnDownload = new JButton("Download as PNG");
        styleButton(btnDownload, successColor);
        btnDownload.setPreferredSize(new Dimension(180, 40));
        btnDownload.setEnabled(false); 

        topPanel.add(lblRoll);
        topPanel.add(txtRoll);
        topPanel.add(btnGenerate);
        topPanel.add(btnDownload);

        // DOCUMENT PANEL
        JPanel documentContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        documentContainer.setBackground(bgColor);
        
        // This 'printableArea' is the exact panel that gets saved as an image
        JPanel printableArea = new JPanel(new BorderLayout(0, 25));
        printableArea.setBackground(Color.WHITE);
        printableArea.setPreferredSize(new Dimension(800, 800)); // Fixed dimension for the image
        printableArea.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 200, 200), 2),
            new EmptyBorder(40, 50, 40, 50)
        ));

        // Marksheet Header Info
        JPanel headerInfoPanel = new JPanel(new BorderLayout(0, 20));
        headerInfoPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("OFFICIAL ACADEMIC MARKSHEET", JLabel.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 26));
        titleLabel.setForeground(darkOverlay);
        titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, darkOverlay));
        
        // Student Details grid
        JPanel detailsPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        JLabel nameLbl = new JLabel("Name: ---");
        JLabel rollLbl = new JLabel("Roll No: ---");
        JLabel deptLbl = new JLabel("Department: ---");
        JLabel batchLbl = new JLabel("Batch Year: ---");
        
        Font docFont = new Font("Segoe UI", Font.BOLD, 15);
        nameLbl.setFont(docFont); rollLbl.setFont(docFont);
        deptLbl.setFont(docFont); batchLbl.setFont(docFont);

        detailsPanel.add(nameLbl); detailsPanel.add(rollLbl);
        detailsPanel.add(deptLbl); detailsPanel.add(batchLbl);

        headerInfoPanel.add(titleLabel, BorderLayout.NORTH);
        headerInfoPanel.add(detailsPanel, BorderLayout.CENTER);

        // Grades Table
        DefaultTableModel marksModel = new DefaultTableModel(new String[]{"Course Code", "Course Name", "Credits", "Grade", "Points"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable marksTable = new JTable(marksModel);
        styleTable(marksTable);
        // Simplify table styling for print friendly look
        marksTable.getTableHeader().setBackground(new Color(230, 230, 230));
        marksTable.getTableHeader().setForeground(Color.BLACK);
        marksTable.setGridColor(Color.GRAY);
        
        JScrollPane scrollPane = new JScrollPane(marksTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // GPA Footer
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JLabel gpaLabel = new JLabel("GPA: ---", JLabel.RIGHT);
        gpaLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gpaLabel.setForeground(primaryColor);
        footerPanel.add(gpaLabel, BorderLayout.EAST);

        JLabel stampLabel = new JLabel("Authorized Signature");
        stampLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        // Add a line above for signature
        stampLabel.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(50, 0, 0, 0), 
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK)
        ));
        footerPanel.add(stampLabel, BorderLayout.WEST);

        printableArea.add(headerInfoPanel, BorderLayout.NORTH);
        printableArea.add(scrollPane, BorderLayout.CENTER);
        printableArea.add(footerPanel, BorderLayout.SOUTH);
        
        documentContainer.add(printableArea);

        // Put container in scrollpane so UI doesn't break on small screens
        JScrollPane mainScroll = new JScrollPane(documentContainer);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(mainScroll, BorderLayout.CENTER);

        // Generate Action
        btnGenerate.addActionListener(e -> {
            String roll = txtRoll.getText().trim();
            if (roll.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter a Roll No.", "Input required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                // Fetch student
                PreparedStatement psStd = c.prepareStatement("SELECT * FROM student WHERE roll_no=?");
                psStd.setString(1, roll);
                ResultSet rsStd = psStd.executeQuery();
                if (!rsStd.next()) {
                    JOptionPane.showMessageDialog(frame, "Student not found in database!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                nameLbl.setText("Name: " + rsStd.getString("name"));
                rollLbl.setText("Roll No: " + rsStd.getString("roll_no"));
                deptLbl.setText("Department: " + rsStd.getString("department"));
                batchLbl.setText("Batch Year: " + rsStd.getInt("batch_year"));

                // Fetch results + courses
                PreparedStatement psRes = c.prepareStatement(
                    "SELECT c.course_code, c.course_name, c.credits, r.grade " +
                    "FROM result r JOIN course c ON r.course_code = c.course_code " +
                    "WHERE r.roll_no=?"
                );
                psRes.setString(1, roll);
                ResultSet rsRes = psRes.executeQuery();
                
                marksModel.setRowCount(0);
                double totalPointsAndCredits = 0;
                int totalCredits = 0;
                
                while (rsRes.next()) {
                    String code = rsRes.getString("course_code");
                    String cname = rsRes.getString("course_name");
                    int cred = rsRes.getInt("credits");
                    String grade = rsRes.getString("grade");
                    
                    int gp = convertGradeToPoints(grade);
                    marksModel.addRow(new Object[]{code, cname, cred, grade, gp});
                    
                    if (gp >= 0) { // Only calculate for valid graded subjects
                        totalPointsAndCredits += (gp * cred);
                        totalCredits += cred;
                    }
                }
                
                if (totalCredits > 0) {
                    double gpa = totalPointsAndCredits / totalCredits;
                    gpaLabel.setText(String.format("Final GPA: %.2f", gpa));
                } else {
                    gpaLabel.setText("Final GPA: N/A");
                }
                
                btnDownload.setEnabled(true); // Enable download since data fetched successfully
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error generating marksheet: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Download Action
        btnDownload.addActionListener(e -> {
           downloadPanelAsImage(printableArea, txtRoll.getText().trim());
        });

        return panel;
    }

    // Convert Grade letters to Standard GPA Points (Customizable)
    private int convertGradeToPoints(String grade) {
        if(grade == null) return 0;
        grade = grade.trim().toUpperCase();
        switch(grade) {
            case "O": return 10;
            case "A+": return 9;
            case "A": return 8;
            case "B+": return 7;
            case "B": return 6;
            case "C": return 5;
            default: return 0; // Represents U, F or invalid
        }
    }

    // Save JPanel as PNG
    private void downloadPanelAsImage(JPanel panel, String rollNo) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Marksheet As Image");
        fileChooser.setSelectedFile(new File(rollNo + "_Marksheet.png"));
        int userSelection = fileChooser.showSaveDialog(frame);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }

            try {
                // Ensure Layout is valid before paint
                panel.setSize(panel.getPreferredSize());
                panel.doLayout();
                
                BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = image.createGraphics();
                
                // Set high render quality
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                panel.paint(g2d);
                g2d.dispose();
                
                ImageIO.write(image, "png", fileToSave);
                JOptionPane.showMessageDialog(frame, "Marksheet saved successfully!\n" + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Failed to save the marksheet: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ================= STUDENT =================
    JPanel studentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Roll No", "Name", "Department", "Batch Year"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        JButton load = new JButton("Load");
        JButton add = new JButton("Add New");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        styleButton(load, primaryColor);
        styleButton(add, successColor);
        styleButton(update, warningColor);
        styleButton(delete, dangerColor);
        update.setForeground(Color.BLACK); 
        
        JPanel btnPanel = createButtonPanel(load, add, update, delete);

        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {
                ResultSet rs = s.executeQuery("SELECT * FROM student");
                while (rs.next()) {
                    model.addRow(new Object[]{ rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4) });
                }
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(frame, "Error loading students: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add.addActionListener(e -> {
            JTextField[] fields = {new JTextField(), new JTextField(), new JTextField(), new JTextField()};
            JLabel[] labels = {new JLabel("Roll No (e.g. S101):"), new JLabel("Name:"), new JLabel("Department:"), new JLabel("Batch Year:")};
            JPanel inputPanel = createInputPanel(labels, fields);

            if (showFormDialog("Add New Student", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("INSERT INTO student VALUES (?, ?, ?, ?)");
                    ps.setString(1, fields[0].getText());
                    ps.setString(2, fields[1].getText());
                    ps.setString(3, fields[2].getText());
                    ps.setInt(4, Integer.parseInt(fields[3].getText()));
                    ps.executeUpdate();
                    load.doClick(); // Auto refresh table
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error adding student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        update.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a student record to update.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String oldRollNo = model.getValueAt(r, 0).toString();
            JTextField[] fields = {
                new JTextField(oldRollNo), 
                new JTextField(model.getValueAt(r, 1).toString()), 
                new JTextField(model.getValueAt(r, 2).toString()), 
                new JTextField(model.getValueAt(r, 3).toString())
            };
            fields[0].setEditable(false); 
            fields[0].setBackground(new Color(240, 240, 240));
            
            JLabel[] labels = {new JLabel("Roll No (Read-Only):"), new JLabel("Name:"), new JLabel("Department:"), new JLabel("Batch Year:")};
            JPanel inputPanel = createInputPanel(labels, fields);
                     
            if (showFormDialog("Update Student Record", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("UPDATE student SET name=?, department=?, batch_year=? WHERE roll_no=?");
                    ps.setString(1, fields[1].getText());
                    ps.setString(2, fields[2].getText());
                    ps.setInt(3, Integer.parseInt(fields[3].getText()));
                    ps.setString(4, oldRollNo);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error updating student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a student record to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = model.getValueAt(r, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete student: " + id + "?\nAll related results will also be affected.", "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("DELETE FROM student WHERE roll_no=?");
                    ps.setString(1, id);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error deleting student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        return panel;
    }

    // ================= COURSE =================
    JPanel coursePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Course Code", "Course Name", "Credits"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        JButton load = new JButton("Load");
        JButton add = new JButton("Add New");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        styleButton(load, primaryColor);
        styleButton(add, successColor);
        styleButton(update, warningColor);
        styleButton(delete, dangerColor);
        update.setForeground(Color.BLACK);
        
        JPanel btnPanel = createButtonPanel(load, add, update, delete);

        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {
                ResultSet rs = s.executeQuery("SELECT * FROM course");
                while (rs.next()) {
                    model.addRow(new Object[]{ rs.getString(1), rs.getString(2), rs.getInt(3) });
                }
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(frame, "Error loading courses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add.addActionListener(e -> {
            JTextField[] fields = {new JTextField(), new JTextField(), new JTextField()};
            JLabel[] labels = {new JLabel("Course Code (e.g. CS101):"), new JLabel("Course Name:"), new JLabel("Credits:")};
            JPanel inputPanel = createInputPanel(labels, fields);
            
            if (showFormDialog("Add New Course", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("INSERT INTO course VALUES (?, ?, ?)");
                    ps.setString(1, fields[0].getText());
                    ps.setString(2, fields[1].getText());
                    ps.setInt(3, Integer.parseInt(fields[2].getText()));
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error adding course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        update.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a course to update.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String oldCourseCode = model.getValueAt(r, 0).toString();
            JTextField[] fields = {
                new JTextField(oldCourseCode), 
                new JTextField(model.getValueAt(r, 1).toString()), 
                new JTextField(model.getValueAt(r, 2).toString())
            };
            fields[0].setEditable(false); 
            fields[0].setBackground(new Color(240, 240, 240));
            
            JLabel[] labels = {new JLabel("Course Code (Read-Only):"), new JLabel("Course Name:"), new JLabel("Credits:")};
            JPanel inputPanel = createInputPanel(labels, fields);
                     
            if (showFormDialog("Update Course", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("UPDATE course SET course_name=?, credits=? WHERE course_code=?");
                    ps.setString(1, fields[1].getText());
                    ps.setInt(2, Integer.parseInt(fields[2].getText()));
                    ps.setString(3, oldCourseCode);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error updating course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a course to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = model.getValueAt(r, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete course: " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("DELETE FROM course WHERE course_code=?");
                    ps.setString(1, id);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error deleting course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        return panel;
    }

    // ================= RESULT =================
    JPanel resultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Result ID", "Roll No", "Course Code", "Grade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        JButton load = new JButton("Load");
        JButton add = new JButton("Add Result");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        styleButton(load, primaryColor);
        styleButton(add, successColor);
        styleButton(update, warningColor);
        styleButton(delete, dangerColor);
        update.setForeground(Color.BLACK);
        
        JPanel btnPanel = createButtonPanel(load, add, update, delete);

        load.addActionListener(e -> {
            model.setRowCount(0);
            try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS);
                 Statement s = c.createStatement()) {
                ResultSet rs = s.executeQuery("SELECT * FROM result");
                while (rs.next()) {
                    model.addRow(new Object[]{ rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4) });
                }
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(frame, "Error loading results: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add.addActionListener(e -> {
            JTextField[] fields = {new JTextField(), new JTextField(), new JTextField(), new JTextField()};
            JLabel[] labels = {new JLabel("Result ID (e.g. R001):"), new JLabel("Roll No (e.g. S101):"), new JLabel("Course Code:"), new JLabel("Grade (e.g. A+, B):")};
            JPanel inputPanel = createInputPanel(labels, fields);
            
            if (showFormDialog("Add Exam Result", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("INSERT INTO result VALUES (?, ?, ?, ?)");
                    ps.setString(1, fields[0].getText());
                    ps.setString(2, fields[1].getText());
                    ps.setString(3, fields[2].getText());
                    ps.setString(4, fields[3].getText());
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error adding result: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        update.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a result record to update.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String oldResultId = model.getValueAt(r, 0).toString();
            JTextField[] fields = {
                new JTextField(oldResultId), 
                new JTextField(model.getValueAt(r, 1).toString()), 
                new JTextField(model.getValueAt(r, 2).toString()), 
                new JTextField(model.getValueAt(r, 3).toString())
            };
            fields[0].setEditable(false);
            fields[0].setBackground(new Color(240, 240, 240));
            
            JLabel[] labels = {new JLabel("Result ID (Read-Only):"), new JLabel("Roll No:"), new JLabel("Course Code:"), new JLabel("Grade:")};
            JPanel inputPanel = createInputPanel(labels, fields);

            if (showFormDialog("Update Exam Result", inputPanel) == JOptionPane.OK_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("UPDATE result SET roll_no=?, course_code=?, grade=? WHERE result_id=?");
                    ps.setString(1, fields[1].getText());
                    ps.setString(2, fields[2].getText());
                    ps.setString(3, fields[3].getText());
                    ps.setString(4, oldResultId);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error updating result: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        delete.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(frame, "Please select a result record to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String id = model.getValueAt(r, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete result ID: " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection c = DriverManager.getConnection(DB_URL, USER, PASS)) {
                    PreparedStatement ps = c.prepareStatement("DELETE FROM result WHERE result_id=?");
                    ps.setString(1, id);
                    ps.executeUpdate();
                    load.doClick();
                } catch (Exception ex) { 
                    JOptionPane.showMessageDialog(frame, "Error deleting result: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        return panel;
    }

    public static void main(String[] args) {
        // Run the GUI inside the Event Dispatch Thread (Best Practice)
        SwingUtilities.invokeLater(ResultGUI::new);
    }
}
