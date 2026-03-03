package frames;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Date;
import db.DBConnection;

public class TeacherReviewPanel extends JPanel {

    JTable table;
    MainFrame frame;

    JTextArea studentInfoArea;
    JButton approveBtn;
    JButton declineBtn;

    public TeacherReviewPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Color.white);

        // ===== TOP PANEL =====
        JLabel title = new JLabel("TEACHER REVIEW PANEL", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel logo = Utils.createLogoLabel("/assets/logo.jpg", 80, 80);

        JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.addActionListener(e -> {
            frame.setContentPane(new IntroPanel(frame));
            frame.revalidate();
        });

        JButton registerBtn = new JButton("Register New Staff");
        registerBtn.addActionListener(e -> openRegisterDialog());

        JPanel rightTopPanel = new JPanel(new FlowLayout());
        rightTopPanel.setBackground(Color.white);
        rightTopPanel.add(registerBtn);
        rightTopPanel.add(logoutBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.white);
        topPanel.add(logo, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(rightTopPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable();
        loadData();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> showSelectedStudent());

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(600, 0));

        // ===== RIGHT PANEL =====
        JPanel rightPanel = new JPanel(new BorderLayout());

        studentInfoArea = new JTextArea();
        studentInfoArea.setEditable(false);
        studentInfoArea.setFont(new Font("Arial", Font.PLAIN, 14));
        studentInfoArea.setLineWrap(true);
        studentInfoArea.setWrapStyleWord(true);

        approveBtn = new JButton("APPROVE");
        declineBtn = new JButton("DECLINE");

        approveBtn.setEnabled(false);
        declineBtn.setEnabled(false);

        approveBtn.addActionListener(e -> approveSelectedStudent());
        declineBtn.addActionListener(e -> declineSelectedStudent());

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(approveBtn);
        bottomPanel.add(declineBtn);

        rightPanel.add(new JScrollPane(studentInfoArea), BorderLayout.CENTER);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);
        rightPanel.setPreferredSize(new Dimension(400, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, rightPanel);
        split.setDividerLocation(600);
        add(split, BorderLayout.CENTER);
    }

    // ===== LOAD DATA =====
    void loadData() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery(
                    "SELECT id, fname, lname, student_type, grade_level, track, strand, status FROM students ORDER BY id DESC"
            );

            DefaultTableModel model = new DefaultTableModel(
                    new Object[][]{},
                    new String[]{"ID", "First Name", "Last Name", "Type", "Grade", "Track", "Strand", "Status"}
            );

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("fname"),
                        rs.getString("lname"),
                        rs.getString("student_type"),
                        rs.getString("grade_level"),
                        rs.getString("track"),
                        rs.getString("strand"),
                        rs.getString("status")
                });
            }

            table.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== SHOW SELECTED STUDENT =====
    void showSelectedStudent() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        try {
            int id = (int) table.getValueAt(row, 0);
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT * FROM students WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String info = "Student Type: " + rs.getString("student_type") +
                        "\nName: " + rs.getString("fname") + " " + rs.getString("lname") +
                        "\nGrade: " + rs.getString("grade_level") +
                        (rs.getString("track") != null ? "\nTrack: " + rs.getString("track") : "") +
                        (rs.getString("strand") != null ? "\nStrand: " + rs.getString("strand") : "") +
                        "\nGender: " + rs.getString("gender") +
                        "\nAddress: " + rs.getString("address") +
                        "\nContact: " + rs.getString("contact") +
                        "\nStatus: " + rs.getString("status");

                studentInfoArea.setText(info);

                String status = rs.getString("status");
                approveBtn.setEnabled(status.equals("PENDING"));
                declineBtn.setEnabled(status.equals("PENDING"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== APPROVE =====
    void approveSelectedStudent() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner dateSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);

        int option = JOptionPane.showConfirmDialog(
                this,
                dateSpinner,
                "Select Enrollment Date",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (option != JOptionPane.OK_OPTION) return;

        try {
            int id = (int) table.getValueAt(row, 0);
            Date selectedDate = (Date) dateSpinner.getValue();
            java.sql.Date sqlDate = new java.sql.Date(selectedDate.getTime());

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE students SET status='APPROVED', enrollment_date=? WHERE id=?"
            );

            ps.setDate(1, sqlDate);
            ps.setInt(2, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student Approved!");
            loadData();

            studentInfoArea.setText("");
            approveBtn.setEnabled(false);
            declineBtn.setEnabled(false);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== DECLINE =====
    void declineSelectedStudent() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        try {
            int id = (int) table.getValueAt(row, 0);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE students SET status='DECLINED' WHERE id=?"
            );

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student Declined.");
            loadData();

            studentInfoArea.setText("");
            approveBtn.setEnabled(false);
            declineBtn.setEnabled(false);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== REGISTER STAFF =====
    void openRegisterDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register New Staff", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));

        JTextField usernameField = new JTextField();
        JTextField fullnameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        dialog.add(new JLabel("Username:"));
        dialog.add(usernameField);
        dialog.add(new JLabel("Full Name:"));
        dialog.add(fullnameField);
        dialog.add(new JLabel("Password:"));
        dialog.add(passwordField);

        JButton registerBtn = new JButton("Register");
        registerBtn.addActionListener(e -> {
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO teachers (username, password, fullname) VALUES (?,?,?)"
                );
                ps.setString(1, usernameField.getText().trim());
                ps.setString(2, new String(passwordField.getPassword()));
                ps.setString(3, fullnameField.getText().trim());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Staff registered successfully!");
                dialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error registering staff.");
            }
        });

        dialog.add(new JLabel());
        dialog.add(registerBtn);
        dialog.setVisible(true);
    }
}