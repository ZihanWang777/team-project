package use_case.edit_element;

public interface EditElementInputBoundary {
    void executeEdit(EditElementInputData inputData);
    void executeDelete(int index);
}
