package view;

import entity.TargetEntity;
import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import interface_adapter.LaTeXTranslation.LaTeXViewModelListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class NewShapeDialog extends JDialog implements PropertyChangeListener {
    private static final String[] SHAPES = {"Curve", "Function", "Line", "Straight"};
    private static final int LABEL_WIDTH = 95;
    private static final int DOUBLE_FIELD_WIDTH = 6;

    /**
     * These are going to be two text boxes
     * that are shown as "( x , y )."
     */
    private static class PointField {
        final JTextField x = new JTextField(4);
        final JTextField y = new JTextField(4);

        JPanel panel() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
            p.add(new JLabel("("));
            p.add(x);
            p.add(new JLabel(","));
            p.add(y);
            p.add(new JLabel(")"));
            return p;
        }

        String[] raw() { return new String[]{x.getText(), y.getText()}; }
    }

    private final LaTeXController controller;
    private final LaTeXViewModel viewModel;

    /**
     * These are the fields that are always shown
     * no matter the selection of the shape.
     */
    private final JComboBox<String> shapeBox = new JComboBox<>(SHAPES);
    private final JTextField fillField = new JTextField(7);
    private final JTextField lineField = new JTextField(7);
    private final JCheckBox dashedBox = new JCheckBox("Dashed line");
    private final JTextField nameField = new JTextField(12);

    // Fields for Curve Shapes
    private final PointField curveOrigin = new PointField();
    private final JTextField curveR1 = new JTextField(DOUBLE_FIELD_WIDTH);
    private final JTextField curveR2 = new JTextField(DOUBLE_FIELD_WIDTH);
    private final JTextField curveAngle = new JTextField(DOUBLE_FIELD_WIDTH);

    // Fields for Functions
    private final JTextField funcEqn = new JTextField(18);
    private final JTextField xMin = new JTextField(DOUBLE_FIELD_WIDTH);
    private final JTextField xMax = new JTextField(DOUBLE_FIELD_WIDTH);

    // Fields for Lines
    private final PointField lineStart = new PointField();
    private final PointField lineEnd = new PointField();

    // Straight Shapes - Note that the fourth coord is optional
    private final PointField[] shapePoints = {
            new PointField(), new PointField(), new PointField(), new PointField()
    };

    private final JPanel extrasHolder = new JPanel(new BorderLayout());
    private final Map<String, JPanel> extras = new HashMap<>();

    private NewShapeDialog(Frame owner, LaTeXController controller, LaTeXViewModel viewModel) {
        super(owner, "New Shape", true);
        this.controller = controller;
        this.viewModel = viewModel;

        extras.put(SHAPES[0], curvePanel());
        extras.put(SHAPES[1], functionPanel());
        extras.put(SHAPES[2], linePanel());
        extras.put(SHAPES[3], straightShapePanel());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 12, 6, 12));
        addRow(form, 0, "Shape:", shapeBox);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(extrasHolder, c);

        addRow(form, 1, "Fill Colour:", hexPanel(fillField, "(blank = none)"));
        addRow(form, 2, "Line colour:", hexPanel(lineField, "(blank = default)"));
        addRow(form, 3, "Line style:", dashedBox);
        addRow(form, 3, "Name:", withHint(nameField, "(optional)"));

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);

        shapeBox.addActionListener(e -> showExtras());
        showExtras();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Passes raw text to the controller.
     */
    private void submit() {
        String shapeType = (String) shapeBox.getSelectedItem();
        List<String[]> points = List.of();
        List<String> numbers = List.of();
        String equation = "";

        switch (shapeType) {
            case "Curve" -> {
                points = List.<String[]>of(curveOrigin.raw());
                numbers = List.of(curveR1.getText(), curveR2.getText(), curveAngle.getText());
            }
            case "Function" -> {
                equation = funcEqn.getText();
                numbers = List.of(xMin.getText(), xMax.getText());
            }
            case "Line" -> points = List.of(lineStart.raw(), lineEnd.raw());
            case "Straight" -> points = Arrays.stream(shapePoints).map(PointField::raw).toList();
        }

        controller.createShape(shapeType, points, numbers, equation,
                fillField.getText(), lineField.getText(), dashedBox.isSelected(), nameField.getText());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "error" -> JOptionPane.showMessageDialog(this, evt.getNewValue(),
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            case "cards" -> dispose();
            default -> {}
        }
    }

    /**
     * Here we define the shape-specific panels.
     */
    private void showExtras() {
        extrasHolder.removeAll();
        extrasHolder.add(extras.get((String) shapeBox.getSelectedItem()), BorderLayout.NORTH);
        extrasHolder.revalidate();
        extrasHolder.repaint();
        pack();
    }

    private JPanel curvePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "Origin:", curveOrigin.panel());
        addRow(p, 1, "Radius x:", curveR1);
        addRow(p, 2, "Radius y:", curveR2);
        addRow(p, 3, "Angle:", withHint(curveAngle, "(degrees)"));
        return p;
    }

    private JPanel functionPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "y =", funcEqn);
        addRow(p, 1, "From x:", xMin);
        addRow(p, 2, "To x:", xMax);
        return p;
    }

    private JPanel linePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        addRow(p, 0, "Start:", lineStart.panel());
        addRow(p, 1, "End:", lineEnd.panel());
        return p;
    }

    private JPanel straightShapePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        for (int i = 0; i < shapePoints.length; i++) {
            String label = "Point " + (i + 1) + ":";
            JComponent comp = i < 3 ? shapePoints[i].panel() : withHint(shapePoints[i].panel(), "(optional)");
            addRow(p, i, label, comp);
        }
        return p;
    }

    /**
     * All the helpers we need
     */
    private static void addRow(JPanel p, int row, String label, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        p.add(comp, c);
    }

    private static JPanel hexPanel(JTextField f, String hint) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        p.add(new JLabel("#"));
        p.add(f);
        JLabel h = new JLabel(hint);
        h.setForeground(Color.GRAY);
        p.add(h);
        return p;
    }

    private static JPanel withHint(JComponent c, String hint) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        p.add(c);
        p.add(grey(hint));
        return p;
    }

    private static JLabel grey(String text) {
        JLabel h = new JLabel(text);
        h.setForeground(Color.GRAY);
        return h;
    }
}
