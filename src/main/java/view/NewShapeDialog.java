package view;

import entity.CurveShapeEntity;
import entity.TargetEntity;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.regex.Pattern;

public class NewShapeDialog extends JDialog {
    private static final String[] SHAPES = {"Curve", "Function", "Line", "Straight"};
    private static final Pattern HEX = Pattern.compile("^[0-9a-fA-F]{6}$");

    private final JComboBox<String> shapeBox = new JComboBox<>(SHAPES);
    private final JTextField fillField = new JTextField(7);
    private final JTextField lineField = new JTextField(7);
    private final JTextField nameField = new JTextField(12);
    private TargetEntity result;

    private NewShapeDialog(Frame owner) {
        super(owner, "New Shape", true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 12, 6, 12));
        addRow(form, 0, "Shape:", shapeBox);
        addRow(form, 1, "Fill Colour:", hexPanel(fillField, "(blank = none)"));
        addRow(form, 2, "Line colour:", hexPanel(lineField, "(blank = default)"));
        addRow(form, 3, "Name:", wrap(nameField, "(optional)"));

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public static TargetEntity show(Frame owner) {
        NewShapeDialog d = new NewShapeDialog(owner);
        d.setVisible(true);
        return d.result;
    }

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

    private static JPanel wrap(JTextField f, String hint) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        p.add(f);
        JLabel h = new JLabel(hint);
        h.setForeground(Color.GRAY);
        p.add(h);
        return p;
    }

    private void onOk() {
        String fill = fillField.getText().trim().replaceFirst("^#", "");
        String line = lineField.getText().trim().replaceFirst("^#", "");

        if (!fill.isEmpty() && !HEX.matcher(fill).matches()) {
            error("Fill colour must be a 6-digit hex code (e.g. 3366ff), or blank for none.");
            return;
        }
        if (!line.isEmpty() && !HEX.matcher(line).matches()) {
            error("Line colour must be a 6-digit hex code (e.g. 000000), or blank for default.");
            return;
        }
        result = new TargetEntity(nameField.getText().trim(),
                "false",
                line.isEmpty() ? null : "#" + line,
                fill.isEmpty() ? null : "#" + fill);

        result = switch ((String) shapeBox.getSelectedItem()) {
            case "Curve" -> new CurveShapeEntity(nameField.getText().trim(),
                    "false",
                    line.isEmpty() ? null : "#" + line,
                    fill.isEmpty() ? null : "#" + fill);
        }
        dispose();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid input", JOptionPane.WARNING_MESSAGE);
    }
}
