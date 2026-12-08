package view;

import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * The "Create Shape" pop-up.
 * It collects plain text and numbers, hands them to the LaTeX controller,
 * then closes on success or shows the error and stays open.
 */
public class NewShapeDialog extends JDialog {
    private static final String FUNCTION = "Function";
    private static final String STRAIGHT = "Straight shape";
    private static final String CURVE = "Curve (circle / ellipse)";
    private static final String LINE = "Line";
    private static final String[] SHAPES = {FUNCTION, STRAIGHT, CURVE, LINE};

    /** Coordinates stay inside +-280 so the whole picture fits what TeX can draw. */
    private static final double LIMIT = 280;

    private final LaTeXController controller;
    private final LaTeXViewModel viewModel;

    private final JComboBox<String> shapeBox = new JComboBox<>(SHAPES);
    private final JTextField nameField = new JTextField(12);
    private final CardLayout cards = new CardLayout();
    private final JPanel inputCards = new JPanel(cards);

    // Function
    private final JTextField equationField = new JTextField("sin(x)", 18);
    private final JSpinner xMin = coordinate(-3);
    private final JSpinner xMax = coordinate(3);

    // Straight shape: starts as a triangle, 3 to 50 corners
    private final PointTable corners = new PointTable(new double[][]{{0, 0}, {2, 0}, {1, 2}}, 3, 50, "corner");

    // Curve
    private final JSpinner centreX = coordinate(0);
    private final JSpinner centreY = coordinate(0);
    private final JSpinner xRadius = radius(2);
    private final JSpinner yRadius = radius(1);
    private final JSpinner rotation = spinner(0, 0, 359, 5);

    // Line: two end points and 0 to 2 control points
    private final JSpinner startX = coordinate(0);
    private final JSpinner startY = coordinate(0);
    private final JSpinner endX = coordinate(4);
    private final JSpinner endY = coordinate(0);
    private final PointTable controls = new PointTable(new double[0][], 0, 2, "control point");

    // Style
    private Color lineColor = Color.BLACK;
    private Color fillColor = new Color(0x99, 0xCC, 0xFF);
    private final JLabel lineSwatch = swatch(lineColor);
    private final JLabel fillSwatch = swatch(fillColor);
    private final JButton fillChoose = new JButton("Choose…");
    private final JCheckBox noFill = new JCheckBox("No fill", true);
    private final JCheckBox dashed = new JCheckBox("Dashed line");

    private NewShapeDialog(Frame owner, LaTeXController controller, LaTeXViewModel viewModel) {
        super(owner, "New Shape", true);
        this.controller = controller;
        this.viewModel = viewModel;

        // top row: which shape, and its name
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Shape:"));
        top.add(shapeBox);
        top.add(Box.createHorizontalStrut(12));
        top.add(new JLabel("Name:"));
        top.add(nameField);

        // middle: one input card per shape type
        inputCards.add(functionCard(), FUNCTION);
        inputCards.add(straightCard(), STRAIGHT);
        inputCards.add(curveCard(), CURVE);
        inputCards.add(lineCard(), LINE);
        shapeBox.addActionListener(e -> showCard());

        // bottom: style, then the buttons
        JButton lineChoose = new JButton("Choose…");
        lineChoose.addActionListener(e -> chooseLineColor());
        fillChoose.addActionListener(e -> chooseFillColor());
        noFill.addActionListener(e -> refreshFillSwatch());

        JPanel style = new JPanel(new GridBagLayout());
        style.setBorder(new TitledBorder("Style"));
        addRow(style, 0, "Line colour:", row(lineSwatch, lineChoose), dashed);
        addRow(style, 1, "Fill colour:", row(fillSwatch, fillChoose), noFill);

        JButton create = new JButton("Create");
        JButton cancel = new JButton("Cancel");
        create.addActionListener(e -> create());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(create);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(style, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setBorder(new EmptyBorder(8, 10, 6, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(inputCards, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(create);
        showCard();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Opens the dialog and waits until it is closed. */
    public static void show(Frame owner, LaTeXController controller, LaTeXViewModel viewModel) {
        new NewShapeDialog(owner, controller, viewModel).setVisible(true);
    }

    // ---------------------------------------------------------------- cards

    private JPanel functionCard() {
        JPanel p = card("Function of x");
        addRow(p, 0, "f(x) =", equationField, null);
        addRow(p, 1, "x from", row(xMin, new JLabel("  to  "), xMax), null);
        addHint(p, 2, "Examples: 2sin(x)+x^2, ln(x), log_2(x), sqrt(x), e^x");
        addFiller(p, 3);
        return p;
    }

    private JPanel straightCard() {
        JPanel p = card("Corners, in order around the shape");
        addWide(p, 0, corners);
        addFiller(p, 1);
        return p;
    }

    private JPanel curveCard() {
        JPanel p = card("Circle or ellipse");
        addRow(p, 0, "Centre", row(new JLabel("x"), centreX, new JLabel("  y"), centreY), null);
        addRow(p, 1, "Radius", row(new JLabel("x"), xRadius, new JLabel("  y"), yRadius), null);
        addRow(p, 2, "Rotation", row(rotation, new JLabel(" degrees")), null);
        addHint(p, 3, "Use the same x and y radius for a circle.");
        addFiller(p, 4);
        return p;
    }

    private JPanel lineCard() {
        JPanel p = card("Line");
        addRow(p, 0, "Start", row(new JLabel("x"), startX, new JLabel("  y"), startY), null);
        addRow(p, 1, "End", row(new JLabel("x"), endX, new JLabel("  y"), endY), null);
        addWide(p, 2, controls);
        addHint(p, 3, "No control points: a straight line. 1 or 2: the line bends toward them.");
        addFiller(p, 4);
        return p;
    }

    private void showCard() {
        String shape = (String) shapeBox.getSelectedItem();
        cards.show(inputCards, shape);
        // functions and lines have no inside to fill
        boolean canFill = STRAIGHT.equals(shape) || CURVE.equals(shape);
        fillChoose.setEnabled(canFill);
        noFill.setEnabled(canFill);
        refreshFillSwatch();
    }

    /** The swatch shows the fill colour only when the shape will actually be filled. */
    private void refreshFillSwatch() {
        boolean filled = noFill.isEnabled() && !noFill.isSelected();
        fillSwatch.setBackground(filled ? fillColor : UIManager.getColor("Panel.background"));
        fillSwatch.setToolTipText(filled ? hex(fillColor) : "No fill");
    }

    // ---------------------------------------------------------------- create

    private void create() {
        String shape = (String) shapeBox.getSelectedItem();
        try {
            List<String[]> points = new ArrayList<>();
            List<String> numbers = new ArrayList<>();
            String equation = null;
            String type;

            if (FUNCTION.equals(shape)) {
                type = "Function";
                equation = equationField.getText().trim();
                if (equation.isEmpty()) {
                    throw new IllegalArgumentException("Type a function of x, for example sin(x).");
                }
                numbers.add(value(xMin));
                numbers.add(value(xMax));
            }
            else if (STRAIGHT.equals(shape)) {
                type = "Straight";
                points.addAll(corners.points());
            }
            else if (CURVE.equals(shape)) {
                type = "Curve";
                points.add(new String[]{value(centreX), value(centreY)});
                numbers.add(value(xRadius));
                numbers.add(value(yRadius));
                numbers.add(value(rotation));
            }
            else {
                type = "Line";
                points.add(new String[]{value(startX), value(startY)});
                points.add(new String[]{value(endX), value(endY)});
                points.addAll(controls.points());
            }

            boolean canFill = "Straight".equals(type) || "Curve".equals(type);
            String fill = canFill && !noFill.isSelected() ? hex(fillColor) : null;

            controller.createShape(type, points, numbers, equation, fill, hex(lineColor),
                    dashed.isSelected(), nameField.getText().trim());
        }
        catch (IllegalArgumentException e) {
            // the controller's own checks (missing values, bad numbers)
            showError(e.getMessage());
            return;
        }

        // the use case answered through the presenter: an error, or the new code
        String error = viewModel.getState().getErrorMessage();
        if (error != null) {
            showError(error);
            return;
        }
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't create this shape", JOptionPane.WARNING_MESSAGE);
    }

    // ---------------------------------------------------------------- colours

    private void chooseLineColor() {
        Color chosen = pickColor("Line colour", lineColor);
        if (chosen != null) {
            lineColor = chosen;
            lineSwatch.setBackground(chosen);
        }
    }

    private void chooseFillColor() {
        Color chosen = pickColor("Fill colour", fillColor);
        if (chosen != null) {
            fillColor = chosen;
            noFill.setSelected(false);
            refreshFillSwatch();
        }
    }

    /** Opens a colour chooser starting at {@code start}; returns the picked colour, or null on Cancel. */
    private Color pickColor(String title, Color start) {
        JColorChooser chooser = new JColorChooser(start);
        hideRecentColors(chooser);
        Color[] picked = {null};
        JDialog dialog = JColorChooser.createDialog(this, title, true, chooser,
                e -> picked[0] = chooser.getColor(), null);
        dialog.setVisible(true);
        dialog.dispose();
        return picked[0];
    }

    /** Every pick opens a fresh chooser, so its "Recent" box would always be empty: hide it. */
    private static void hideRecentColors(Container c) {
        for (Component k : c.getComponents()) {
            if (isRecentBox(k)) {
                k.getParent().setVisible(false);
            }
            else if (k instanceof JLabel && isRecentBox(((JLabel) k).getLabelFor())) {
                k.setVisible(false);
            }
            else if (k instanceof Container) {
                hideRecentColors((Container) k);
            }
        }
    }

    private static boolean isRecentBox(Component k) {
        return k != null && "RecentSwatchPanel".equals(k.getClass().getSimpleName());
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private static JLabel swatch(Color c) {
        JLabel s = new JLabel();
        s.setOpaque(true);
        s.setBackground(c);
        s.setPreferredSize(new Dimension(28, 18));
        s.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return s;
    }

    // ---------------------------------------------------------------- number boxes

    private static JSpinner spinner(double value, double min, double max, double step) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        s.setEditor(new JSpinner.NumberEditor(s, "0.###"));
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField().setColumns(5);
        return s;
    }

    private static JSpinner coordinate(double value) {
        return spinner(value, -LIMIT, LIMIT, 1);
    }

    private static JSpinner radius(double value) {
        return spinner(value, 0.1, LIMIT, 0.5);
    }

    /** The spinner's number as text, after taking in whatever was just typed into it. */
    private static String value(JSpinner s) {
        try {
            s.commitEdit();
        }
        catch (ParseException e) {
            throw new IllegalArgumentException("Every number box needs a number.");
        }
        return String.valueOf(((Number) s.getValue()).doubleValue());
    }

    // ---------------------------------------------------------------- layout helpers

    private static JPanel card(String title) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new TitledBorder(title));
        return p;
    }

    private static JPanel row(JComponent... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        for (JComponent c : parts) {
            p.add(c);
        }
        return p;
    }

    private static void addRow(JPanel p, int y, String label, JComponent field, JComponent extra) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        p.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.weightx = 0;
            p.add(extra, c);
        }
    }

    private static void addWide(JPanel p, int y, JComponent part) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.gridx = 0;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(3, 4, 3, 4);
        p.add(part, c);
    }

    /** Empty space under the last row, so the rows sit at the top of the card. */
    private static void addFiller(JPanel p, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y;
        c.gridx = 0;
        c.weighty = 1;
        p.add(Box.createGlue(), c);
    }

    private static void addHint(JPanel p, int y, String text) {
        JLabel hint = new JLabel(text);
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, hint.getFont().getSize2D() - 1f));
        hint.setForeground(Color.GRAY);
        addWide(p, y, hint);
    }

    /**
     * A small X / Y table with Add and Remove buttons.
     * Its cells only accept numbers, so every row is a valid point.
     */
    private static class PointTable extends JPanel {
        private final DefaultTableModel model = new DefaultTableModel(new Object[]{"x", "y"}, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return Double.class;
            }
        };
        private final JTable table = new JTable(model);
        private final int minRows;
        private final int maxRows;

        PointTable(double[][] start, int minRows, int maxRows, String what) {
            super(new BorderLayout(4, 0));
            this.minRows = minRows;
            this.maxRows = maxRows;
            for (double[] point : start) {
                model.addRow(new Object[]{point[0], point[1]});
            }
            table.setRowHeight(20);
            table.setPreferredScrollableViewportSize(new Dimension(220, 100));

            JButton add = new JButton("Add " + what);
            JButton remove = new JButton("Remove " + what);
            add.addActionListener(e -> {
                stopEditing();
                if (model.getRowCount() < maxRows) {
                    model.addRow(new Object[]{0.0, 0.0});
                }
            });
            remove.addActionListener(e -> {
                stopEditing();
                int row = table.getSelectedRow() >= 0 ? table.getSelectedRow() : model.getRowCount() - 1;
                if (row >= 0 && model.getRowCount() > minRows) {
                    model.removeRow(row);
                }
            });

            JPanel side = new JPanel(new GridLayout(0, 1, 0, 4));
            side.add(add);
            side.add(remove);
            JPanel sideTop = new JPanel(new BorderLayout());
            sideTop.add(side, BorderLayout.NORTH);

            add(new JScrollPane(table), BorderLayout.CENTER);
            add(sideTop, BorderLayout.EAST);
        }

        private void stopEditing() {
            if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
                throw new IllegalArgumentException("Every x and y needs a number.");
            }
        }

        /** Every row as {x, y} text. */
        List<String[]> points() {
            stopEditing();
            List<String[]> points = new ArrayList<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                Object x = model.getValueAt(r, 0);
                Object y = model.getValueAt(r, 1);
                if (x == null || y == null) {
                    throw new IllegalArgumentException("Every x and y needs a number.");
                }
                points.add(new String[]{x.toString(), y.toString()});
            }
            return points;
        }
    }
}
