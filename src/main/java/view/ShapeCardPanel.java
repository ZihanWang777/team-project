package view;

import entity.*;
import interface_adapter.edit_element.EditElementController;
import interface_adapter.edit_element.EditElementViewModel;

import javax.swing.*;
import java.awt.*;

public class ShapeCardPanel extends JPanel {

    private final int index;
    private final TargetEntity shape;
    private final EditElementController controller;
    private final EditElementViewModel viewModel;
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");

    public ShapeCardPanel(TargetEntity shape, int index,
                          EditElementController controller, EditElementViewModel viewModel){
        this.shape = shape;
        this.index = index;
        this.controller = controller;
        this.viewModel = viewModel;

        // vertical layout + a visible box around the card
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        // labels
        addStyleLabels(shape);
        addShapeDetails(shape);

        // a row for the two buttons
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.add(editButton);
        buttonRow.add(deleteButton);
        add(Box.createVerticalStrut(6));
        add(buttonRow);


        // connecting to the controller
        editButton.addActionListener(e -> {
            EditShapeDialog dialog = new EditShapeDialog(
                    SwingUtilities.getWindowAncestor(this), controller, viewModel, shape, index);
            dialog.setVisible(true);
        });

        deleteButton.addActionListener(e -> {
            controller.executeDelete(index);
        });

    }

    public int getIndex() {
        return index;
    }

    // labels shared by every shape: styles
    private void addStyleLabels(TargetEntity shape){
        Style style = shape.getStyle();
        addLabel("Name: " + style.getName());
        addLabel("Solid: " + style.getSolid());
        addLabel("Colour: " + describeColor(style.getLineColor()));
        if (style.getFillColor() != null) {
            addLabel("Fill: " + describeColor(style.getFillColor()));
        }
    }

    private void addLabel(String text) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(label);
    }

    private String describeColor(RGBColor c) {
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        if (r >= g && r>= b) {
            return "Red";
        }
        else if (g >= r && g >= b) {
            return "Green";
        }
        return "Blue";
    }

    // Picking the right method for the shape's type
    private void addShapeDetails(TargetEntity shape){
        if (shape instanceof StraightShapeEntity) {
            addStraightShapeLabels((StraightShapeEntity) shape);
        }
        else if (shape instanceof CurveShapeEntity) {
            addCurveShapeLabels((CurveShapeEntity) shape);
        }
        else if (shape instanceof LineEntity) {
            addLineLabels((LineEntity) shape);
        }
        else if (shape instanceof FunctionEntity) {
            addFunctionLabels((FunctionEntity) shape);
        }
    }

    private void addStraightShapeLabels(StraightShapeEntity s) {
        addLabel("Straight shape");
        addLabel("Points: " + s.getEdges().size());
    }

    private void addCurveShapeLabels(CurveShapeEntity c) {
        addLabel("Curve shape");
        addLabel("Origin: (" + c.getOrigin().getXAxis() + ", " + c.getOrigin().getYAxis() + ")");
        addLabel("Radii: " + c.getXRadius() + ", " + c.getYRadius());
        addLabel("Rotation: " + c.getDegree());
    }

    private void addLineLabels(LineEntity l) {
        addLabel("Line");
        addLabel("End points: " + l.getEndPoints().size());
        addLabel("Control points: " + l.getMidPoints().size());
    }

    private void addFunctionLabels(FunctionEntity f) {
        addLabel("Function");
        addLabel("y = " + f.getFunction());
        addLabel("Domain: " + f.getXMin() + " to " + f.getXMax());
    }
}
