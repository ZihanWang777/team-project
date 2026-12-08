package view;

import entity.TargetEntity;
import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import interface_adapter.edit_element.EditElementController;
import interface_adapter.edit_element.EditElementViewModel;
import interface_adapter.make_diagram.MakeDiagramState;
import interface_adapter.make_diagram.MakeDiagramViewModel;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

/**
 * The editor screen.
 * Top: Create Shape, Change Password, Log Out.
 * Left: the user's shapes. Right: the preview on top, the TikZ code (with Save / Copy) below.
 */
public class BasePanel extends JPanel {
    public static final String VIEW_NAME = LaTeXViewModel.VIEW_NAME;

    private final JPanel entitiesBar = new JPanel();
    private final JPanel previewHolder = new JPanel(new BorderLayout());
    private final JPanel codePanel = new JPanel(new BorderLayout());
    private final JTextArea codeArea = new JTextArea();

    private LaTeXController latexController;
    private LaTeXViewModel latexViewModel;
    private EditElementController editElementController;
    private EditElementViewModel editElementViewModel;

    private final JButton createShapeButton = new JButton("Create Shape");
    private final JButton changePasswordButton = new JButton("Change Password");
    private final JButton logOutButton = new JButton("Log Out");
    private Runnable changePasswordAction;
    private Runnable logOutAction;

    public BasePanel() {
        super(new BorderLayout());

        // left: one card per shape
        entitiesBar.setLayout(new BoxLayout(entitiesBar, BoxLayout.Y_AXIS));
        entitiesBar.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        JScrollPane listScroll = new JScrollPane(
                entitiesBar,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        listScroll.setBorder(new TitledBorder("Shapes"));
        listScroll.setPreferredSize(new Dimension(260, 0));
        listScroll.getVerticalScrollBar().setUnitIncrement(16);
        showShapes(List.of());

        // right top: preview (filled in by setDiagramViewModel)
        previewHolder.setBorder(new TitledBorder("Preview"));

        // right bottom: the code of the whole diagram (Save / Copy go under it)
        codeArea.setEditable(false);
        codeArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        codeArea.setMargin(new Insets(6, 6, 6, 6));
        codePanel.add(new JScrollPane(codeArea), BorderLayout.CENTER);
        codePanel.setBorder(new TitledBorder("TikZ code"));

        JSplitPane right = new JSplitPane(JSplitPane.VERTICAL_SPLIT, previewHolder, codePanel);
        right.setResizeWeight(0.6);
        right.setContinuousLayout(true);
        right.setBorder(null);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(createShapeButton);
        topPanel.add(changePasswordButton);
        topPanel.add(logOutButton);

        add(topPanel, BorderLayout.NORTH);
        add(listScroll, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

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

    /** Rebuilds the left list: one card per shape, in the order they were made. */
    private void showShapes(List<TargetEntity> shapes) {
        entitiesBar.removeAll();
        if (shapes.isEmpty()) {
            JLabel empty = new JLabel("No shapes yet. Click Create Shape.");
            empty.setForeground(Color.GRAY);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            entitiesBar.add(empty);
        }
        for (int i = 0; i < shapes.size(); i++) {
            entitiesBar.add(new ShapeCardPanel(shapes.get(i), i, editElementController, editElementViewModel));
            entitiesBar.add(Box.createVerticalStrut(6));
        }
        entitiesBar.revalidate();
        entitiesBar.repaint();
    }

    /**
     * Connects the left list, the preview and the code box to the diagram.
     * The diagram is redrawn on a background thread, so the screen is changed on Swing's thread.
     */
    public void setDiagramViewModel(MakeDiagramViewModel viewModel) {
        ImagePreviewPanel preview = new ImagePreviewPanel(viewModel);
        previewHolder.add(preview, BorderLayout.CENTER);
        viewModel.addListener(preview);

        viewModel.addListener(() -> {
            MakeDiagramState state = viewModel.getState();
            List<TargetEntity> shapes = state.getShapes();
            String code = state.getTikzCode();
            SwingUtilities.invokeLater(() -> {
                showShapes(shapes);
                codeArea.setText(code);
                codeArea.setCaretPosition(0);
            });
        });
    }

    /** What each card's Edit button uses. */
    public void setEditElementController(EditElementController controller, EditElementViewModel viewModel) {
        this.editElementController = controller;
        this.editElementViewModel = viewModel;
    }

    /** The Save / Copy buttons, placed under the code box. */
    public void setSaveControls(JPanel saveControls) {
        codePanel.add(saveControls, BorderLayout.SOUTH);
        revalidate();
        repaint();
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
