package use_case.edit_element;

public class EditElementInteractor implements EditElementInputBoundary{
    private final EditElementDataAccessInterface dataAccess;
    private final EditElementOutputBoundary presenter;

    public EditElementInteractor(EditElementDataAccessInterface dataAccess, EditElementOutputBoundary presenter){
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void executeEdit(EditElementInputData inputData) {

    }

    @Override
    public void executeDelete(int index) {
        int shapesSize = dataAccess.getAllElements().size();
        if (index > shapesSize - 1 || index < 0) {
            presenter.prepareFailView("Not a valid choice");
            return;
        }
        dataAccess.delete(index);
        EditElementOutputData output = new EditElementOutputData(index, dataAccess.getAllElements(), true);
        presenter.prepareSuccessView(output);


    }
}
