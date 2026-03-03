package frames;

import javax.swing.*;
import java.awt.*;

public class Utils {
    public static JLabel createLogoLabel(String path, int width, int height) {
        java.net.URL imgURL = Utils.class.getResource(path);
        if(imgURL == null){
            System.out.println("Logo not found at: " + path);
            return new JLabel("LOGO");
        }
        ImageIcon icon = new ImageIcon(imgURL);
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(img));
        label.setHorizontalAlignment(JLabel.CENTER);
        return label;
    }
}
