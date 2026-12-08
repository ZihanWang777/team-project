
package use_case.save_diagram;

public class SaveDiagramInputData {

    private final String latexCode;
    private final String destinationPath;

    public SaveDiagramInputData(String latexCode, String destinationPath) {
        this.latexCode = latexCode;
        this.destinationPath = destinationPath;
    }

    public String getLatexCode() {
        return latexCode;
    }

    public String getDestinationPath() {
        return destinationPath;
    }
}
