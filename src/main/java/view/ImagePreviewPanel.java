package view;

import interface_adapter.make_diagram.MakeDiagramViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Supplier;

public class ImagePreviewPanel extends JPanel implements MakeDiagramViewModelListener {
    private final Supplier<Path> previewSource;
    private BufferedImage image;

    public ImagePreviewPanel(Supplier<Path> previewSource) {
        this.previewSource = previewSource;
        setBackground(Color.WHITE);
    }

    @Override
    public void stateChanged() {
        try {
            Path png = previewSource.get();
            BufferedImage img = ImageIO.read(png.toFile());
            if (img == null) throw new IOException("Not a readable image: " + png);

            SwingUtilities.invokeLater(() -> {
                image = img;
                repaint();
            });
        } catch (Exception e) {
            // Keeps showing previous image
            System.err.println("Couldn't refresh preview: " + e);
        }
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
