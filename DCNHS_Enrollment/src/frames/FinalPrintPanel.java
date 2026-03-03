package frames;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;

public class FinalPrintPanel extends JPanel implements Printable {

    String id, fullName, grade, enrollDate, teacher;

    public FinalPrintPanel(Object[] data) {
        id = data[0].toString();
        fullName = data[1].toString();
        grade = data[3].toString();
        enrollDate = data[4].toString();
        teacher = data[5].toString();

        JButton printBtn = new JButton("PRINT HAND-OFF SLIP");
        printBtn.addActionListener(e -> printSlip());
        add(printBtn);
    }

    void printSlip() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try { job.print(); } catch (Exception e) { e.printStackTrace(); }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int page) throws PrinterException {
        if (page > 0) return NO_SUCH_PAGE;

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());

        int y = 50;
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString("DOÑA CARMEN DENIA NATIONAL HIGH SCHOOL", 50, y); y += 25;
        g2d.drawString("ENROLLMENT HAND-OFF SLIP", 50, y); y += 40;

        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString("ID: " + id, 50, y); y += 20;
        g2d.drawString("Name: " + fullName, 50, y); y += 20;
        g2d.drawString("Grade: " + grade, 50, y); y += 20;
        g2d.drawString("Date to Go to School: " + enrollDate, 50, y); y += 20;
        g2d.drawString("Approved by: Admin ", 50, y); y += 30;
        g2d.drawString("Please proceed to the DCNHS Office by the given date.", 50, y);

        return PAGE_EXISTS;
    }
}