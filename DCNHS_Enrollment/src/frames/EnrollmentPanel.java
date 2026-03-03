package frames;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;
import db.DBConnection;
import com.toedter.calendar.JDateChooser;

public class EnrollmentPanel extends JPanel {

    JComboBox<String> studentType;

    JTextField lrnField, fname, lname, ageField;
    JComboBox<String> gender;
    JTextField currAddress, emailField;

    JTextField elemSchool;
    JTextField transfLastSchool;
    JTextField retLastSchoolYear;

    JCheckBox dataPrivacyConsent;
    JDateChooser birthdateChooser;

    // NEW FIELDS
    JComboBox<String> gradeLevel;
    JComboBox<String> track;
    JComboBox<String> strand;

    public EnrollmentPanel(MainFrame frame) {

        setLayout(new BorderLayout());
        setBackground(Color.white);

        JLabel title = new JLabel("Student Enrollment");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));
        formPanel.setBackground(Color.white);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ===== Student Type =====
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Student Type:"), gbc);

        studentType = new JComboBox<>(new String[]{
                "New Student",
                "Transferee",
                "Returnee"
        });
        gbc.gridx = 1;
        formPanel.add(studentType, gbc);

        // ===== LRN =====
        lrnField = addField(formPanel, gbc, "LRN:", 1);

        // LRN - numbers only, max 12 digits
        ((AbstractDocument) lrnField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (string.matches("\\d+") &&
                        fb.getDocument().getLength() + string.length() <= 12) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text.matches("\\d+") &&
                        fb.getDocument().getLength() - length + text.length() <= 12) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });

        lname = addField(formPanel, gbc, "Last Name:", 2);
        fname = addField(formPanel, gbc, "First Name:", 3);

        // ===== Calendar Birthdate =====
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Birthdate:"), gbc);

        birthdateChooser = new JDateChooser();
        birthdateChooser.setDateFormatString("yyyy-MM-dd");
        birthdateChooser.setMaxSelectableDate(new java.util.Date());
        gbc.gridx = 1;
        formPanel.add(birthdateChooser, gbc);

        ageField = addField(formPanel, gbc, "Age:", 5);
        ageField.setEditable(false);

        gender = addCombo(formPanel, gbc, "Gender:", new String[]{"Male","Female"}, 6);
        currAddress = addField(formPanel, gbc, "Address:", 7);
        emailField = addField(formPanel, gbc, "Email:", 8);

        // ===== Grade Level =====
        gradeLevel = addCombo(formPanel, gbc, "Grade Level:", 
                new String[]{"7","8","9","10","11","12"}, 9);

        // ===== Track & Strand (hidden initially) =====
        track = addCombo(formPanel, gbc, "Track:", 
                new String[]{"Academic","Technical-Vocational","Sports","Arts & Design"}, 10);
        strand = addCombo(formPanel, gbc, "Strand:", 
                new String[]{"STEM","ABM","GAS","HUMSS","ICT","Home Economics","Sports","Arts"}, 11);
        track.setVisible(false);
        strand.setVisible(false);

        elemSchool = addField(formPanel, gbc, "Elementary School:", 12);
        transfLastSchool = addField(formPanel, gbc, "Last School Attended:", 13);
        retLastSchoolYear = addField(formPanel, gbc, "Last School Year Attended:", 14);

        dataPrivacyConsent = new JCheckBox("I agree to the Data Privacy Policy");
        gbc.gridx = 0; gbc.gridy = 15; gbc.gridwidth = 2;
        formPanel.add(dataPrivacyConsent, gbc);

        add(formPanel, BorderLayout.CENTER);

        // ===== Events =====
        studentType.addActionListener(e -> updateFields());
        gradeLevel.addActionListener(e -> updateTrackStrand());
        birthdateChooser.addPropertyChangeListener("date", evt -> calculateAge());
        updateFields();

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.white);

        JButton submit = new JButton("SUBMIT");
        JButton back = new JButton("BACK");

        submit.addActionListener(e -> save(frame));
        back.addActionListener(e -> {
            frame.setContentPane(new IntroPanel(frame));
            frame.revalidate();
        });

        btnPanel.add(back);
        btnPanel.add(submit);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private JTextField addField(JPanel panel, GridBagConstraints gbc, String label, int y) {
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel(label), gbc);

        JTextField tf = new JTextField(20);
        gbc.gridx = 1;
        panel.add(tf, gbc);
        return tf;
    }

    private JComboBox<String> addCombo(JPanel panel, GridBagConstraints gbc, String label, String[] options, int y) {
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel(label), gbc);

        JComboBox<String> cb = new JComboBox<>(options);
        gbc.gridx = 1;
        panel.add(cb, gbc);
        return cb;
    }

    private void updateFields() {
        String type = (String) studentType.getSelectedItem();
        elemSchool.setVisible(type.equals("New Student"));
        transfLastSchool.setVisible(type.equals("Transferee"));
        retLastSchoolYear.setVisible(type.equals("Returnee"));
    }

    private void updateTrackStrand() {
        String grade = (String) gradeLevel.getSelectedItem();
        boolean showTracks = grade.equals("11") || grade.equals("12");
        track.setVisible(showTracks);
        strand.setVisible(showTracks);
    }

    private void calculateAge() {
        if (birthdateChooser.getDate() == null) {
            ageField.setText("");
            return;
        }

        LocalDate birth = new java.sql.Date(
                birthdateChooser.getDate().getTime()).toLocalDate();

        int age = Period.between(birth, LocalDate.now()).getYears();
        ageField.setText(String.valueOf(age));
    }

    private void save(MainFrame frame) {

        String type = (String) studentType.getSelectedItem();
        String lrn = lrnField.getText().trim();
        String firstName = fname.getText().trim();
        String lastName = lname.getText().trim();
        String address = currAddress.getText().trim();
        String email = emailField.getText().trim();
        String grade = (String) gradeLevel.getSelectedItem();
        String selectedTrack = track.isVisible() ? (String) track.getSelectedItem() : null;
        String selectedStrand = strand.isVisible() ? (String) strand.getSelectedItem() : null;

        if (lrn.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                birthdateChooser.getDate() == null || ageField.getText().isEmpty() ||
                address.isEmpty() || email.isEmpty() || grade.isEmpty() ||
                (grade.equals("11") || grade.equals("12")) && (selectedTrack == null || selectedStrand == null)) {

            JOptionPane.showMessageDialog(this, "All required fields must be filled!");
            return;
        }

        if (lrn.length() != 12) {
            JOptionPane.showMessageDialog(this, "LRN must be exactly 12 digits.");
            return;
        }

        if (!Pattern.matches("^[A-Za-z0-9+_.-]+@(.+)$", email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format.");
            return;
        }

        if (!dataPrivacyConsent.isSelected()) {
            JOptionPane.showMessageDialog(this, "You must agree to Data Privacy Policy.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement check = con.prepareStatement(
                    "SELECT lrn FROM students WHERE lrn = ?");
            check.setString(1, lrn);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "LRN already exists!");
                return;
            }

            String sql = "INSERT INTO students (" +
                    "student_type, lrn, fname, lname, birthdate, age, gender, address, email, grade_level, track, strand, data_privacy_consent" +
                    ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, type);
            ps.setString(2, lrn);
            ps.setString(3, firstName);
            ps.setString(4, lastName);
            ps.setDate(5, new java.sql.Date(birthdateChooser.getDate().getTime()));
            ps.setInt(6, Integer.parseInt(ageField.getText()));
            ps.setString(7, (String) gender.getSelectedItem());
            ps.setString(8, address);
            ps.setString(9, email);
            ps.setString(10, grade);
            ps.setString(11, selectedTrack);
            ps.setString(12, selectedStrand);
            ps.setBoolean(13, true);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Enrollment submitted successfully!");

            // Auto go back to Intro
            frame.setContentPane(new IntroPanel(frame));
            frame.revalidate();
            frame.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }
}