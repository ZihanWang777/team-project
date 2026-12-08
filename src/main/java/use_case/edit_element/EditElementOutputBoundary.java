package use_case.edit_element;

public interface EditElementOutputBoundary {
    void prepareSuccessView(EditElementOutputData outputData);
    void prepareFailView(String errorMessage);
}
