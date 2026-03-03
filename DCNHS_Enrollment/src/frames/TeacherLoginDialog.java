package frames;

import javax.swing.*;
import java.sql.*;
import db.DBConnection;

public class TeacherLoginDialog extends JDialog {

    JTextField user;
    JPasswordField pass;

    public TeacherLoginDialog(MainFrame frame) {
        setTitle("Teacher Login");
        setSize(300, 200);
        setLocationRelativeTo(frame);
        setModal(true);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        add(new JLabel("Username"));
        user = new JTextField();
        add(user);

        add(new JLabel("Password"));
        pass = new JPasswordField();
        add(pass);

        JButton login = new JButton("LOGIN");
        login.addActionListener(e -> authenticate(frame));
        add(login);

        setVisible(true);
    }

    void authenticate(MainFrame frame) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM teachers WHERE username=? AND password=?"
            );
            ps.setString(1, user.getText());
            ps.setString(2, new String(pass.getPassword()));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                dispose();
                frame.showTeacherReview();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
