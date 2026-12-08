package view;

import entity.CurveShapeEntity;
import entity.FunctionEntity;
import entity.LineEntity;
import entity.StraightShapeEntity;
import entity.TargetEntity;
import interface_adapter.edit_element.EditElementController;
import interface_adapter.edit_element.EditElementViewModel;

import javax.swing.*;
import java.awt.*;

/**
 * One shape in the editor's left list.
 * A function shows its name and its f(x); any other shape shows its name. Both have an Edit button.
 */
public class ShapeCardPanel extends JPanel {
    private final TargetEntity shape;
    private final int index;
    private final EditElementController controller;
    private final EditElementViewModel viewModel;
    private final JButton editButton = new JButton("Edit");

    public ShapeCardPanel(TargetEntity shape, int index,
                          EditElementController controller, EditElementViewModel viewModel) {
        super(new BorderLayout(8, 0));
        this.shape = shape;
        this.index = index;
        this.controller = controller;
        this.viewModel = viewModel;

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        // left: the name, and for a function its body
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);

        JLabel name = new JLabel(displayName(shape));
        name.setFont(name.getFont().deriveFont(Font.BOLD));
        name.setToolTipText(name.getText());
        text.add(name);

        if (shape instanceof FunctionEntity) {
            JLabel body = new JLabel("f(x) = " + ((FunctionEntity) shape).getFunction());
            body.setToolTipText(body.getText());
            text.add(Box.createVerticalStrut(2));
            text.add(body);
        }
        add(text, BorderLayout.CENTER);

        // right: the Edit button, centred up and down
        JPanel buttonBox = new JPanel(new GridBagLayout());
        buttonBox.setOpaque(false);
        buttonBox.add(editButton);
        add(buttonBox, BorderLayout.EAST);

        editButton.addActionListener(e -> {
            EditShapeDialog dialog = new EditShapeDialog(
                    SwingUtilities.getWindowAncestor(this), controller, viewModel, shape, index);
            dialog.setVisible(true);
        });

        // full width of the list, only as tall as it needs
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, getPreferredSize().height));
    }

    public int getIndex() {
        return index;
    }

    /** The shape's name, or "Unnamed curve" (etc.) when it was left blank. */
    private static String displayName(TargetEntity shape) {
        String name = shape.getStyle().getName();
        if (name != null && !name.isBlank()) {
            return name;
        }
        return "Unnamed " + typeName(shape).toLowerCase();
    }

    private static String typeName(TargetEntity shape) {
        if (shape instanceof FunctionEntity) {
            return "Function";
        }
        if (shape instanceof StraightShapeEntity) {
            return "Straight shape";
        }
        if (shape instanceof CurveShapeEntity) {
            return "Curve";
        }
        if (shape instanceof LineEntity) {
            return "Line";
        }
        return "Shape";
    }
}
