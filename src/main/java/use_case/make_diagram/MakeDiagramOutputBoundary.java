package use_case.make_diagram;

import entity.TargetEntity;

import java.nio.file.Path;
import java.util.List;

public interface MakeDiagramOutputBoundary {
    void prepareDiagramRefresh(Path Preview);

    /**
     * The shapes now in the diagram and the TikZ code of the whole picture.
     * Sent before the preview is drawn, since drawing takes a moment.
     */
    void prepareDiagramContents(List<TargetEntity> shapes, String tikzCode);

    /** The preview couldn't be drawn (for example LaTeX isn't installed). */
    void preparePreviewFailView(String errorMessage);
}
