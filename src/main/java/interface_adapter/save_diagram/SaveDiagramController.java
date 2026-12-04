
package interface_adapter.save_diagram;

import use_case.save_diagram.SaveDiagramInputBoundary;
import use_case.save_diagram.SaveDiagramInputData;

public class SaveDiagramController {

    private final SaveDiagramInputBoundary interactor;

    public SaveDiagramController(
            SaveDiagramInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String latexCode,
                        String destinationPath) {

        SaveDiagramInputData inputData =
                new SaveDiagramInputData(
                        latexCode,
                        destinationPath
                );

        interactor.execute(inputData);
    }
}
