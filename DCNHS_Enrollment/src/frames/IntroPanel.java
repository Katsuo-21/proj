package frames;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class IntroPanel extends JPanel {

    public IntroPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(new Color(230, 240, 255));

        // Title and logo
        JLabel title = new JLabel(
            "DOÑA CARMEN DENIA NATIONAL HIGH SCHOOL",
            JLabel.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(0, 51, 153));

        // Double click for teacher login
        title.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    new TeacherLoginDialog(frame);
                }
            }
        });

        JLabel logo = Utils.createLogoLabel("/assets/logo.jpg", 120, 120);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(230, 240, 255));
        topPanel.add(logo, BorderLayout.WEST);
        topPanel.add(title, BorderLayout.CENTER);

        // Introduction and guidelines
        JTextArea info = new JTextArea(
            "WELCOME TO DOÑA CARMEN DENIA NATIONAL HIGH SCHOOL (DCNHS) ENROLLMENT SYSTEM\n\n" +

            "ABOUT THE SCHOOL:\n" +
            "DCNHS is committed to providing quality education for students from grades 7 to 12.\n" +
            "Our vision is to develop lifelong learners with strong character and academic excellence.\n\n" +

            "ENROLLMENT GUIDELINES:\n" +
            "1. Fill out the enrollment form completely. All fields are required except optional fields.\n" +
            "2. Upload the necessary documents:\n" +
            "   - Birth Certificate\n" +
            "   - Form 138 / SF9\n" +
            "   - Certificate of Good Moral Character\n" +
            "3. Submit the form for teacher approval.\n" +
            "4. Once approved, students can print the official Hand-Off Slip from the system.\n" +
            "5. For inquiries, visit the school office or contact our admin staff."
        );
        info.setEditable(false);
        info.setFont(new Font("Arial", Font.PLAIN, 16));
        info.setBackground(new Color(230, 240, 255));
        info.setMargin(new Insets(20, 40, 20, 40));
        info.setLineWrap(true);
        info.setWrapStyleWord(true);

        // Buttons
        JButton enrollBtn = new JButton("START ENROLLMENT");
        enrollBtn.setFont(new Font("Arial", Font.BOLD, 18));
        enrollBtn.addActionListener(e -> frame.showEnrollment());

        JButton dashboardBtn = new JButton("CHECK APPROVAL STATUS");
        dashboardBtn.setFont(new Font("Arial", Font.BOLD, 18));
        dashboardBtn.addActionListener(e -> frame.showStudentDashboard());

        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(230, 240, 255));
        buttons.add(enrollBtn);
        buttons.add(dashboardBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(info), BorderLayout.CENTER); // Scrollable info for long text
        add(buttons, BorderLayout.SOUTH);
    }
}
