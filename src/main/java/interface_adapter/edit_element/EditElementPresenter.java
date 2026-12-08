package interface_adapter.edit_element;

import use_case.edit_element.EditElementOutputBoundary;
import use_case.edit_element.EditElementOutputData;

public class EditElementPresenter implements EditElementOutputBoundary {

    private final EditElementViewModel viewModel;

    public EditElementPresenter(EditElementViewModel viewModel){
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EditElementOutputData outputData) {
        EditElementState state = viewModel.getState();
        state.setCurrentShapes(outputData.getRemainingShapes());
        state.setIndex(outputData.getIndex());
        state.setDeleted(outputData.isDeleted());
        state.setErrorMessage("");
        this.viewModel.notifyStateChanged();

    }

    @Override
    public void prepareFailView(String errorMessage) {
        EditElementState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        this.viewModel.notifyStateChanged();
    }
}
