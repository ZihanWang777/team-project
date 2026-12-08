package use_case.save_diagram;

import java.io.IOException;

public class SaveDiagramInteractor
        implements SaveDiagramInputBoundary {

    private final SaveDiagramFileGateway fileGateway;

    public SaveDiagramInteractor(
            SaveDiagramFileGateway fileGateway) {
        this.fileGateway = fileGateway;
    }

    @Override
    public void execute(SaveDiagramInputData inputData) {

        if (inputData == null
                || inputData.getLatexCode() == null
                || inputData.getLatexCode().isBlank()) {
            throw new IllegalArgumentException(
                    "LaTeX code cannot be empty.");
        }

        if (inputData.getDestinationPath() == null
                || inputData.getDestinationPath().isBlank()) {
            throw new IllegalArgumentException(
                    "Destination path cannot be empty.");
        }

        try {
            fileGateway.save(
                    inputData.getLatexCode(),
                    inputData.getDestinationPath()
            );
        }
        catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to save diagram.", e);
        }
    }
}