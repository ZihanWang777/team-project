package use_case.make_diagram;

import entity.TargetEntity;
import use_case.LaTeXTranslation.LaTeXOutputData;

import java.util.ArrayList;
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
        List<String> tikzCode = new ArrayList<>();
        for (TargetEntity entity : entities) {
            tikzCode.add(convert(entity).getLatexCode());
        }
        latexFile.append(tikzCode);
        diagramPresenter.prepareDiagramRefresh(latexFile);
    }
}
