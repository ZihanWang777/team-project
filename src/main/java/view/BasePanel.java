package view;

import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class BasePanel extends JPanel {
    public static final String VIEW_NAME = LaTeXViewModel.VIEW_NAME;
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
    private LaTeXController latexController;
    private LaTeXViewModel latexViewModel;

    private final JButton createShapeButton =
            new JButton("Create Shape");
    private final JButton changePasswordButton = new JButton("Change Password");
    private final JButton logOutButton = new JButton("Log Out");
    private Runnable changePasswordAction;
    private Runnable logOutAction;

    public BasePanel() {
        super(new BorderLayout());

        entitiesBar.setLayout(new BoxLayout(entitiesBar, BoxLayout.Y_AXIS));

// Put the actual shapes list inside a scroll pane
        JScrollPane scrollPane = new JScrollPane(
                entitiesBar,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setPreferredSize(new Dimension(250, 0));

        add(scrollPane, BorderLayout.WEST);
        add(preview, BorderLayout.CENTER);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(createShapeButton);
        topPanel.add(changePasswordButton);
        topPanel.add(logOutButton);

        add(topPanel, BorderLayout.NORTH);

        createShapeButton.addActionListener(e -> openNewShapeDialog());
        changePasswordButton.addActionListener(e -> {
            if (changePasswordAction != null) {
                changePasswordAction.run();
            }
        });
        logOutButton.addActionListener(e -> {
            if (logOutAction != null) {
                logOutAction.run();
            }
        });

        setPreferredSize(new Dimension(1000, 650));
    }

    private void openNewShapeDialog() {
        if (latexController == null || latexViewModel == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "LaTeX Controller is not connected.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        NewShapeDialog.show((Frame) SwingUtilities.getWindowAncestor(this), latexController, latexViewModel);
    }


    public void setSaveControls(JPanel saveControls) {
        add(saveControls, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    public void addShapeCard(ShapeCardPanel shapeCard) {
        entitiesBar.add(shapeCard);
        entitiesBar.revalidate();
        entitiesBar.repaint();
    }

    public void setLaTeXController(LaTeXController controller) {
        this.latexController = controller;
    }

    /** The view model the Create Shape dialog reads to see whether a shape was accepted. */
    public void setLaTeXViewModel(LaTeXViewModel viewModel) {
        this.latexViewModel = viewModel;
    }

    /** What the Change Password button does (AppBuilder sets it: open the account screen). */
    public void setChangePasswordAction(Runnable action) {
        this.changePasswordAction = action;
    }

    /** What the Log Out button does (AppBuilder sets it: run the logout use case). */
    public void setLogOutAction(Runnable action) {
        this.logOutAction = action;
    }

}
