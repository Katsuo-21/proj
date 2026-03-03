package frames;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("DCNHS Enrollment System");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setContentPane(new IntroPanel(this));
        setVisible(true);
    }

    public void showEnrollment() {
        setContentPane(new EnrollmentPanel(this));
        revalidate();
    }

    public void showStudentDashboard() {
        setContentPane(new StudentDashboardPanel(this));
        revalidate();
    }

    public void showTeacherReview() {
        setContentPane(new TeacherReviewPanel(this));
        revalidate();
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}
