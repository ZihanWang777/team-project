package use_case.make_diagram;

import use_case.LaTeXTranslation.LaTeXOutputData;

public class MakeDiagramInteractor implements MakeDiagramInputBoundary {
    private final MakeDiagramDataAccessInterface latexFile;
    private final MakeDiagramOutputBoundary diagramPresenter;

    public MakeDiagramInteractor(MakeDiagramDataAccessInterface makeDiagramDataAccessObject,
                                 MakeDiagramOutputBoundary makeDiagramOutputBoundary) {
        this.latexFile = makeDiagramDataAccessObject;
        this.diagramPresenter = makeDiagramOutputBoundary;
    }

    @Override
    public void execute(LaTeXOutputData tikzCode) {
        latexFile.append(tikzCode.getLatexCode());
        diagramPresenter.prepareDiagramRefresh(latexFile);
    }
}
