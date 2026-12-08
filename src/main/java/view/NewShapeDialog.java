package view;

import interface_adapter.LaTeXTranslation.LaTeXController;
import interface_adapter.LaTeXTranslation.LaTeXViewModel;
import entity.TargetEntity;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NewShapeDialog extends JDialog {
    private static final String[] SHAPES = {"Curve", "Function", "Line", "Straight"};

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

    public static void show(Component owner, LaTeXController controller, LaTeXViewModel viewModel) {
        JComboBox<String> types = new JComboBox<>(SHAPES);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        JTextField name = new JTextField(12);
        JTextField lineColor = new JTextField(12);
        JTextField fillColor = new JTextField(12);
        JCheckBox dashed = new JCheckBox("Dashed");
        JPanel geometry = new JPanel(new GridLayout(0, 2, 6, 6));
        List<JTextField> fields = new ArrayList<>();

        form.add(new JLabel("Type"));
        form.add(types);
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Line colour (hex)"));
        form.add(lineColor);
        form.add(new JLabel("Fill colour (hex)"));
        form.add(fillColor);
        form.add(new JLabel("Line style"));
        form.add(dashed);

        Runnable updateGeometry = () -> {
            geometry.removeAll();
            fields.clear();
            String[] labels = switch ((String) types.getSelectedItem()) {
                case "Curve" -> new String[]{"Centre X", "Centre Y", "X radius", "Y radius", "Angle"};
                case "Function" -> new String[]{"Expression in x", "Minimum X", "Maximum X"};
                case "Line" -> new String[]{"Start X", "Start Y", "End X", "End Y"};
                default -> new String[]{"First X", "First Y", "Second X", "Second Y",
                        "Third X", "Third Y", "Fourth X (optional)", "Fourth Y (optional)"};
            };
            for (String label : labels) {
                JTextField field = new JTextField(12);
                geometry.add(new JLabel(label));
                geometry.add(field);
                fields.add(field);
            }
            geometry.revalidate();
            geometry.repaint();
            Window window = SwingUtilities.getWindowAncestor(geometry);
            if (window != null) {
                window.pack();
            }
        };
        types.addActionListener(event -> updateGeometry.run());
        updateGeometry.run();

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.add(form, BorderLayout.NORTH);
        content.add(geometry, BorderLayout.CENTER);

        while (JOptionPane.showConfirmDialog(owner, content, "Create Shape",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String type = (String) types.getSelectedItem();
            List<String> values = fields.stream().map(field -> field.getText().trim()).toList();
            List<String[]> points = new ArrayList<>();
            List<String> numbers = List.of();
            String equation = "";
            switch (type) {
                case "Curve" -> {
                    points.add(new String[]{values.get(0), values.get(1)});
                    numbers = values.subList(2, 5);
                }
                case "Function" -> {
                    equation = values.get(0);
                    numbers = values.subList(1, 3);
                }
                default -> {
                    for (int index = 0; index < values.size(); index += 2) {
                        points.add(new String[]{values.get(index), values.get(index + 1)});
                    }
                }
            }

            String error;
            try {
                controller.createShape(type, points, numbers, equation, fillColor.getText(),
                        lineColor.getText(), dashed.isSelected(), name.getText());
                error = viewModel.getState().getErrorMessage();
                if (error == null) {
                    return;
                }
            } catch (NumberFormatException e) {
                error = "Enter a valid number in each required numeric field.";
            } catch (IllegalArgumentException e) {
                error = e.getMessage();
            }
            JOptionPane.showMessageDialog(owner, error, "Invalid Shape", JOptionPane.ERROR_MESSAGE);
        }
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

}
