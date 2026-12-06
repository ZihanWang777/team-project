package interface_adapter.edit_element;

import use_case.LaTeXTranslation.LaTeXInputData;
import use_case.edit_element.EditElementInputBoundary;
import use_case.edit_element.EditElementInputData;

public class EditElementController {

    private final EditElementInputBoundary editElementUseCaseInteractor;

    public EditElementController(EditElementInputBoundary editElementUseCaseInteractor){
        this.editElementUseCaseInteractor = editElementUseCaseInteractor;
    }

    public void executeEdit(int index, LaTeXInputData newData) {
        EditElementInputData data = new EditElementInputData(index, newData);
        editElementUseCaseInteractor.executeEdit(data);
    }

    public void executeDelete(int index) {
        editElementUseCaseInteractor.executeDelete(index);
    }
}
