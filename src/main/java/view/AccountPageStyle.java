package view;

import javax.swing.*;
import java.awt.*;

final class AccountPageStyle {
    static final Color NAVY = new Color(19, 32, 55);
    static final Color BLUE = new Color(51, 105, 209);
    static final Color LIGHT = new Color(248, 250, 253);

    private AccountPageStyle() {
    }

    static JPanel createBrandPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(NAVY);
        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(60, 45, 45, 45)
        );

        JPanel branding = new JPanel();
        branding.setOpaque(false);
        branding.setLayout(new BoxLayout(branding, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("TikZ-Maker");
        brand.setFont(new Font("SansSerif", Font.BOLD, 29));
        brand.setForeground(new Color(130, 181, 255));

        JLabel headline = new JLabel(
                "<html>Create diagrams,<br>simply.</html>"
        );
        headline.setFont(new Font("SansSerif", Font.BOLD, 32));
        headline.setForeground(Color.WHITE);

        JLabel description = new JLabel(
                "<html>Design visually.<br>Export beautiful TikZ code.</html>"
        );
        description.setFont(new Font("SansSerif", Font.PLAIN, 16));
        description.setForeground(new Color(185, 199, 222));

        branding.add(Box.createVerticalStrut(70));

        branding.add(brand);
        branding.add(Box.createVerticalStrut(25));
        branding.add(headline);
        branding.add(Box.createVerticalStrut(20));
        branding.add(description);

        leftPanel.add(branding, BorderLayout.NORTH);
        return leftPanel;
    }
}
