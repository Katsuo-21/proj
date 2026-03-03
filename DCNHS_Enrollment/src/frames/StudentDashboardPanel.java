package frames;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import db.DBConnection;
import java.awt.*;
import java.sql.*;

public class StudentDashboardPanel extends JPanel {

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JButton printBtn, backBtn;
    private Object[] selectedStudent;
    private JTextField searchField;

    public StudentDashboardPanel(MainFrame frame) {

        setLayout(new BorderLayout());
        setBackground(Color.white);

        // ================= HEADER =================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.white);

        JLabel logo = Utils.createLogoLabel("/assets/logo.jpg", 90, 90);
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(logo, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(Color.white);
        searchPanel.add(new JLabel("Search by Name:"));

        searchField = new JTextField(20);
        searchPanel.add(searchField);

        headerPanel.add(searchPanel, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // ================= TABLE =================
        String[] columns = {
                "ID",
                "Name",
                "Grade",
                "Status",
                "Enrollment Date",
                "Approved By"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(sorter);

        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // ================= BUTTONS =================
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.white);

        printBtn = new JButton("Print Hand-Off Slip");
        printBtn.setEnabled(false);
        btnPanel.add(printBtn);

        backBtn = new JButton("Back");
        btnPanel.add(backBtn);

        add(btnPanel, BorderLayout.SOUTH);

        // ================= LOAD DATA =================
        loadStudents();

        // ================= ROW SELECTION =================
        studentTable.getSelectionModel().addListSelectionListener(e -> {

            int selectedRow = studentTable.getSelectedRow();

            if (selectedRow >= 0) {

                int modelRow = studentTable.convertRowIndexToModel(selectedRow);

                selectedStudent = new Object[]{
                        tableModel.getValueAt(modelRow, 0),
                        tableModel.getValueAt(modelRow, 1),
                        tableModel.getValueAt(modelRow, 2),
                        tableModel.getValueAt(modelRow, 3),
                        tableModel.getValueAt(modelRow, 4),
                        tableModel.getValueAt(modelRow, 5)
                };

                // Enable print only if status is APPROVED
                printBtn.setEnabled(
                        selectedStudent[3] != null &&
                        selectedStudent[3].toString().equalsIgnoreCase("APPROVED")
                );

            } else {
                selectedStudent = null;
                printBtn.setEnabled(false);
            }
        });

        // ================= SEARCH FILTER =================
        searchField.getDocument().addDocumentListener(new DocumentListener() {

            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText();

                if (text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 1));
                }
            }
        });

        // ================= BUTTON ACTIONS =================
        printBtn.addActionListener(e -> showHandOffPreview(frame));

        backBtn.addActionListener(e -> {
            frame.setContentPane(new IntroPanel(frame));
            frame.revalidate();
            frame.repaint();
        });
    }

    // ====================================================
    // LOAD STUDENTS
    // ====================================================
    private void loadStudents() {

        String query = """
            SELECT id, fname, lname, grade, status, enrollment_date
            FROM students
            ORDER BY id DESC
        """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            tableModel.setRowCount(0);

            while (rs.next()) {

                String fullName = rs.getString("fname") + " " + rs.getString("lname");
                String status = rs.getString("status");
                if (status == null) status = "PENDING";

                // Only show "Admin" if status is APPROVED
                String approvedBy = status.equalsIgnoreCase("APPROVED") ? "Admin" : "";

                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        fullName,
                        rs.getString("grade"),
                        status,
                        rs.getDate("enrollment_date"),
                        approvedBy
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading students.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ====================================================
    // HAND-OFF PREVIEW
    // ====================================================
    private void showHandOffPreview(JFrame parentFrame) {

        if (selectedStudent == null) return;

        String status = selectedStudent[3].toString();
        String enrollDate = selectedStudent[4] != null ? selectedStudent[4].toString() : "TBA";
        String approvedBy = status.equalsIgnoreCase("APPROVED") ? "Admin" : "";

        String previewText = """
                =====================================
                 DOÑA CARMEN DENIA NATIONAL HS
                 ENROLLMENT HAND-OFF SLIP
                =====================================

                ID: %s
                Name: %s
                Grade: %s
                Status: %s
                Date to Go to School: %s
                Approved by: %s
                Please bring the following:
                form 137
                PSA birth
                GoodMoral

                Please proceed to the school office
                on the given date.
                """.formatted(
                selectedStudent[0],
                selectedStudent[1],
                selectedStudent[2],
                status,
                enrollDate,
                approvedBy
        );

        JTextArea previewArea = new JTextArea(previewText);
        previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        int confirm = JOptionPane.showConfirmDialog(
                parentFrame,
                new JScrollPane(previewArea),
                "Hand-Off Slip Preview",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (confirm == JOptionPane.OK_OPTION) {

            FinalPrintPanel printPanel =
                    new FinalPrintPanel(selectedStudent);

            JFrame printFrame = new JFrame("Print Hand-Off Slip");
            printFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            printFrame.setSize(400, 300);
            printFrame.setLocationRelativeTo(this);
            printFrame.setContentPane(printPanel);
            printFrame.setVisible(true);
        }
    }
}