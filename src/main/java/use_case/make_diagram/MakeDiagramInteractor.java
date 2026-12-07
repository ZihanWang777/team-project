package use_case.make_diagram;

import entity.TargetEntity;
import use_case.LaTeXTranslation.LaTeXOutputData;
import java.util.List;

import static use_case.LaTeXTranslation.LaTeXTranslationHelpers.convert;

public class MakeDiagramInteractor implements MakeDiagramInputBoundary {
    private final MakeDiagramDataAccessInterface latexFile;
    private final MakeDiagramOutputBoundary diagramPresenter;

    public MakeDiagramInteractor(MakeDiagramDataAccessInterface makeDiagramDataAccessObject,
                                 MakeDiagramOutputBoundary makeDiagramOutputBoundary) {
        this.latexFile = makeDiagramDataAccessObject;
        this.diagramPresenter = makeDiagramOutputBoundary;
    }

    @Override
    public void execute(TargetEntity entity) {
        LaTeXOutputData tikzCode = convert(entity);

        latexFile.append(tikzCode.getLatexCode());
        diagramPresenter.prepareDiagramRefresh(latexFile);
    }

    @Override
    public void execute(List<TargetEntity> entities) {
        for (TargetEntity entity : entities) {
            this.execute(entity);
        }
    }
}
