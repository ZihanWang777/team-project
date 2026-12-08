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
        diagramPresenter.prepareDiagramContents(new ArrayList<>(entities), wholePicture(tikzCode));

        if (entities.isEmpty()) {
            diagramPresenter.prepareDiagramRefresh(null);
            return;
        }
        latexFile.regenerate(tikzCode);
        try {
            diagramPresenter.prepareDiagramRefresh(latexFile.toPreview());
        }
        catch (RuntimeException e) {
            diagramPresenter.preparePreviewFailView(previewError(e));
        }
    }

    /** Every shape's line inside one tikzpicture, ready to paste into a LaTeX document. */
    private static String wholePicture(List<String> tikzCode) {
        if (tikzCode.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder("\\begin{tikzpicture}\n");
        for (String line : tikzCode) {
            result.append("    ").append(line.trim()).append("\n");
        }
        return result.append("\\end{tikzpicture}").toString();
    }

    /** A short reason the preview failed, without LaTeX's whole log. */
    private static String previewError(RuntimeException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        String message = String.valueOf(cause.getMessage());
        if (message.contains("Cannot run program")) {
            return "No preview: LaTeX (pdflatex) isn't installed on this computer. The code below still works.";
        }
        // LaTeX marks its error lines with "!", e.g. "! Package pgfkeys Error: ..."
        for (String line : message.split("\\R")) {
            if (line.startsWith("!")) {
                return "No preview: LaTeX couldn't draw this diagram. " + line.substring(1).trim();
            }
        }
        return "No preview: LaTeX couldn't draw this diagram.";
    }
}
