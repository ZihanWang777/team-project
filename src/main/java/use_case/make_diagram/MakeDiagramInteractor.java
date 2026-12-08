package use_case.make_diagram;

import entity.TargetEntity;
import use_case.LaTeXTranslation.LaTeXOutputData;

import java.util.ArrayList;
import java.util.List;

import static use_case.LaTeXTranslation.LaTeXTranslationHelpers.convert;

public class MakeDiagramInteractor implements MakeDiagramInputBoundary {
    private final MakeDiagramDataAccessInterface latexFile;
    private final MakeDiagramOutputBoundary diagramPresenter;
    private final MakeDiagramUserDataAccessInterface userDB;

    public MakeDiagramInteractor(MakeDiagramDataAccessInterface makeDiagramDataAccessObject,
                                 MakeDiagramOutputBoundary makeDiagramOutputBoundary,
                                 MakeDiagramUserDataAccessInterface userDB) {
        this.latexFile = makeDiagramDataAccessObject;
        this.diagramPresenter = makeDiagramOutputBoundary;
        this.userDB = userDB;
    }

    public void execute() {
        this.execute(userDB.get(userDB.getCurrentUsername())
                .getEntities());
    }

    /**
     * This is the standard use case execution
     * It adds a single new entity to the pre-existing diagram
     * @param entity The new entity to append to the diagram
     */
    @Override
    public void execute(TargetEntity entity) {
        LaTeXOutputData tikzCode = convert(entity);

        latexFile.append(tikzCode.getLatexCode());
        diagramPresenter.prepareDiagramRefresh(latexFile.toPreview());
    }

    /**
     * The use case execution for edits to the diagram.
     * The diagram is regenerated from scratch to match the
     * provided list of entities.
     * @param entities The list of entities to regenerate
     *                 the diagram according to.
     */
    @Override
    public void execute(List<TargetEntity> entities) {
        List<String> tikzCode = new ArrayList<>();
        for (TargetEntity entity : entities) {
            tikzCode.add(convert(entity).getLatexCode());
        }
        latexFile.regenerate(tikzCode);
        diagramPresenter.prepareDiagramRefresh(latexFile.toPreview());
    }
}
