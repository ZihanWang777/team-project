package data_access;

import entity.TargetEntity;
import use_case.edit_element.EditElementDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class InMemoryShapeDataAccessObject implements EditElementDataAccessInterface {

    private final List<TargetEntity> shapes = new ArrayList<>();


    @Override
    public TargetEntity getElement(int index) {
        return shapes.get(index);
    }

    @Override
    public List<TargetEntity> getAllElements() {
        return shapes;
    }

    @Override
    public void delete(int index) {
        shapes.remove(index);
    }

    @Override
    public void replace(int index, TargetEntity newShape) {
        shapes.set(index, newShape);
    }

    public void add(TargetEntity shape) {
        // put the shape at the end of the list
        shapes.add(shape);
    }
}
