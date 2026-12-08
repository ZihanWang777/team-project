
package interface_adapter.save_diagram;

import use_case.save_diagram.SaveDiagramInputBoundary;
import use_case.save_diagram.SaveDiagramInputData;

public class SaveDiagramController {

    private final SaveDiagramInputBoundary interactor;

    public SaveDiagramController(
            SaveDiagramInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void saveStandalone(String tikzCode, String destinationPath) {
        if (tikzCode == null || tikzCode.isBlank()) {
            throw new IllegalArgumentException("LaTeX code cannot be empty.");
        }
        String document = "\\documentclass{standalone}\n"
                + "\\usepackage{tikz}\n"
                + "\\begin{document}\n"
                + tikzCode.stripTrailing() + "\n"
                + "\\end{document}\n";
        execute(document, destinationPath);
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
