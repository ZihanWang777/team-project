package view;

import interface_adapter.make_diagram.MakeDiagramState;
import interface_adapter.make_diagram.MakeDiagramViewModel;
import interface_adapter.make_diagram.MakeDiagramViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * The preview picture of the whole diagram.
 * Shows a short message instead when there is nothing to draw or LaTeX couldn't draw it.
 */
public class ImagePreviewPanel extends JPanel implements MakeDiagramViewModelListener {
    private static final int PADDING = 12;

    private final MakeDiagramViewModel viewModel;
    private final JLabel message = new JLabel("", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private BufferedImage image;

    public ImagePreviewPanel(MakeDiagramViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;
        setBackground(Color.WHITE);
        message.setForeground(Color.GRAY);
        status.setForeground(Color.GRAY);
        add(message, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        showMessage("Create a shape to see it here.");
    }

    /** May be called from the background drawing thread: read the state here, change the screen on Swing's thread. */
    @Override
    public void stateChanged() {
        MakeDiagramState state = viewModel.getState();
        boolean drawing = state.isDrawing();
        Path png = state.getPreview();
        String text = state.getPreviewMessage();
        boolean empty = state.getShapes().isEmpty();

        BufferedImage loaded = null;
        if (!drawing && png != null) {
            try {
                loaded = ImageIO.read(png.toFile());
                if (loaded == null) {
                    throw new IOException("not a picture");
                }
            }
            catch (IOException e) {
                text = "Couldn't open the preview picture.";
            }
        }
        if (text == null && empty) {
            text = "Create a shape to see it here.";
        }

        BufferedImage picture = loaded;
        String shownText = text;
        SwingUtilities.invokeLater(() -> {
            status.setText(drawing ? "Drawing preview…" : " ");
            if (drawing) {
                return; // keep the old picture until the new one is ready
            }
            image = picture;
            showMessage(picture == null ? shownText : null);
            repaint();
        });
    }

    private void showMessage(String text) {
        // html lets a long message wrap onto several lines
        message.setText(text == null ? "" : "<html><div style='text-align:center; width:320px'>" + text + "</div></html>");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) {
            return;
        }
        int areaW = getWidth() - 2 * PADDING;
        int areaH = getHeight() - 2 * PADDING - status.getHeight();
        double s = Math.min((double) areaW / image.getWidth(), (double) areaH / image.getHeight());
        int w = (int) (image.getWidth() * s);
        int h = (int) (image.getHeight() * s);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(image, (getWidth() - w) / 2, PADDING + (areaH - h) / 2, w, h, null);
    }
}
