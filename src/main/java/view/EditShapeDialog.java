package view;

import entity.*;
import interface_adapter.edit_element.EditElementController;
import interface_adapter.edit_element.EditElementViewModel;
import interface_adapter.edit_element.EditElementViewModelListener;
import use_case.LaTeXTranslation.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EditShapeDialog extends JDialog implements EditElementViewModelListener {
    private final EditElementController controller;
    private final EditElementViewModel viewModel;
    private final TargetEntity shape;
    private final int index;

    private final JTextField nameField = new JTextField(15);
    private final JComboBox<String> solidBox = new JComboBox<>(new String[]{"solid", "dashed"});
    private final ColourChooser lineColour;
    private final ColourChooser fillColour;

    private final JTextField detail1 = new JTextField(15);
    private final JTextField detail2 = new JTextField(15);
    private final JTextField detail3 = new JTextField(15);
    private final JTextField detail4 = new JTextField(15);


    public EditShapeDialog(Window owner, EditElementController controller,
                           EditElementViewModel viewModel, TargetEntity shape, int index) {
        super(owner, "Edit shape", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.viewModel = viewModel;
        this.shape = shape;
        this.index = index;

        // start the colour choosers at the shape's current colours
        Style style = shape.getStyle();
        this.lineColour = new ColourChooser("Line colour", toColor(style.getLineColor()));
        boolean noFill = style.getFillColor() == null;
        this.fillColour = new ColourChooser("Fill colour",
                noFill ? ColourChooser.DEFAULT_FILL : toColor(style.getFillColor()), true, noFill);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        form.add(new JLabel("Shape:"));
        form.add(new JLabel(shape.getClass().getSimpleName()));

        form.add(new JLabel("Name:"));
        form.add(nameField);

        form.add(new JLabel("Line style:"));
        form.add(solidBox);

        form.add(new JLabel("Line colour:"));
        form.add(lineColour);

        fillCommonFields();
        addTypeSpecificRows(form);

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        JButton delete = new JButton("Delete");
        ok.addActionListener(e -> onOk());
        delete.addActionListener(e -> onDelete());
        cancel.addActionListener(e -> {
            viewModel.removeListener(this);
            dispose();
        });

        // Delete on the left, away from OK; Cancel and OK on the right
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftButtons.add(delete);
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightButtons.add(cancel);
        rightButtons.add(ok);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.add(leftButtons, BorderLayout.WEST);
        buttons.add(rightButtons, BorderLayout.EAST);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);

        viewModel.addListener(this);
    }

    private void fillCommonFields() {
        Style style = shape.getStyle();
        nameField.setText(style.getName());
        solidBox.setSelectedItem(String.valueOf(style.getSolid()));
    }

    private void addTypeSpecificRows(JPanel form) {
        if (shape instanceof StraightShapeEntity) {
            StraightShapeEntity s = (StraightShapeEntity) shape;
            addFillRow(form);
            addRow(form, "Points (x,y);(x,y);...", detail1, pointsText(s.getEdges()));
        } else if (shape instanceof CurveShapeEntity) {
            CurveShapeEntity c = (CurveShapeEntity) shape;
            addFillRow(form);
            addRow(form, "Origin (x,y)", detail1, pointText(c.getOrigin()));
            addRow(form, "X radius", detail2, String.valueOf(c.getXRadius()));
            addRow(form, "Y radius", detail3, String.valueOf(c.getYRadius()));
            addRow(form, "Rotation", detail4, String.valueOf(c.getDegree()));
        } else if (shape instanceof LineEntity) {
            LineEntity l = (LineEntity) shape;
            addRow(form, "End points (x,y);(x,y)", detail1, pointsText(l.getEndPoints()));
            addRow(form, "Control points (x,y);...", detail2, pointsText(l.getMidPoints()));
        } else if (shape instanceof FunctionEntity) {
            FunctionEntity f = (FunctionEntity) shape;
            addRow(form, "Function", detail1, String.valueOf(f.getFunction()));
            addRow(form, "X min", detail2, String.valueOf(f.getXMin()));
            addRow(form, "X max", detail3, String.valueOf(f.getXMax()));
        }
    }

    private void addFillRow(JPanel form) {
        form.add(new JLabel("Fill colour:"));
        form.add(fillColour);
    }

    private void addRow(JPanel form, String label, JTextField field, String value) {
        form.add(new JLabel(label));
        field.setText(value);
        form.add(field);
    }

    private void onOk() {
        String name = nameField.getText().trim();
        String solid = (String) solidBox.getSelectedItem();
        String colour = lineColour.getHex();
        String fill = fillColour.getHex();

        try {
            LaTeXInputData data;
            if (shape instanceof StraightShapeEntity) {
                data = new StraightShapeInputData(name, solid, colour, fill, splitPoints(detail1.getText()));
            } else if (shape instanceof CurveShapeEntity) {
                data = new CurveShapeInputData(name, solid, colour, fill, detail1.getText().trim(),
                        detail2.getText().trim(), detail3.getText().trim(), detail4.getText().trim());
            } else if (shape instanceof LineEntity) {
                data = new LineInputData(name, solid, colour,
                        splitPoints(detail1.getText()), splitPoints(detail2.getText()));
            } else {
                data = new FunctionInputData(name, solid, colour, detail1.getText().trim(),
                        detail2.getText().trim(),
                        detail3.getText().trim());
            }
            controller.executeEdit(index, data);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.");
        }
    }

    // asks first; on Yes, the delete use case removes the shape and this dialog closes (see stateChanged)
    private void onDelete() {
        String name = shape.getStyle().getName();
        String which = name == null || name.isBlank() ? "this shape" : "\"" + name + "\"";
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + which + "? This can't be undone.",
                "Delete shape", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            controller.executeDelete(index);
        }
    }

    @Override
    public void stateChanged() {
        if (!isShowing()) {
            return;
        }
        String error = viewModel.getState().getErrorMessage();
        if (error != null && !error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error);
        } else {
            viewModel.removeListener(this);
            dispose();
        }
    }

    private static Color toColor(RGBColor c) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue());
    }

    private String pointText(CoordinatePair p) {
        return "(" + p.getXAxis() + "," + p.getYAxis() + ")";
    }

    private String pointsText(List<CoordinatePair> points) {
        List<String> parts = new ArrayList<>();
        for (CoordinatePair p : points) {
            parts.add(pointText(p));
        }
        return String.join(";", parts);
    }

    private List<String> splitPoints(String text) {
        List<String> result = new ArrayList<>();
        if (text.trim().isEmpty()) {
            return result;
        }
        for (String part : text.split(";")) {
            result.add(part.trim());
        }
        return result;
    }
}
