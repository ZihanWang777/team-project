package view;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class BasePanel extends JFrame {
    static class ImagePanel extends JPanel {
        private BufferedImage image;

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) return;
            double s = Math.min((double) getWidth() / image.getWidth(),
                    (double) getHeight() / image.getHeight());
            int w = (int) (image.getWidth() * s);
            int h = (int) (image.getHeight() * s);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        }
    }

    private final JPanel entitiesBar = new JPanel();
    private final ImagePanel preview = new ImagePanel();

    public BasePanel() {
        super("Base Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        entitiesBar.setLayout(new BoxLayout(entitiesBar, BoxLayout.Y_AXIS));
        JPanel wrapper = new JPanel(new BorderLayout());
        JScrollPane entitiesBar = new JScrollPane(wrapper,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        entitiesBar.setPreferredSize(new Dimension(250,0));

        add(entitiesBar, BorderLayout.WEST);
        add(preview, BorderLayout.CENTER);

        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    public void setSaveControls(JPanel saveControls) {
        add(saveControls, BorderLayout.NORTH);
        revalidate();
        repaint();
    }
}
