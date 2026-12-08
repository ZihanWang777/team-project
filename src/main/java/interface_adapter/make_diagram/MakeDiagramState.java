package interface_adapter.make_diagram;

import entity.TargetEntity;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * What the editor shows about the current diagram:
 * the shapes (left list), the whole TikZ code (bottom right) and the preview picture (top right).
 */
public class MakeDiagramState {
    private List<TargetEntity> shapes = new ArrayList<>();
    private String tikzCode = "";
    private Path preview;
    private String previewMessage;
    private boolean drawing;

    public List<TargetEntity> getShapes() {
        return shapes;
    }

    public void setShapes(List<TargetEntity> shapes) {
        this.shapes = shapes;
    }

    public String getTikzCode() {
        return tikzCode;
    }

    public void setTikzCode(String tikzCode) {
        this.tikzCode = tikzCode;
    }

    public Path getPreview() {
        return preview;
    }

    public void setPreview(Path preview) {
        this.preview = preview;
    }

    /** Text shown instead of the picture (why there is no preview), or null. */
    public String getPreviewMessage() {
        return previewMessage;
    }

    public void setPreviewMessage(String previewMessage) {
        this.previewMessage = previewMessage;
    }

    /** True while LaTeX is drawing a new preview. */
    public boolean isDrawing() {
        return drawing;
    }

    public void setDrawing(boolean drawing) {
        this.drawing = drawing;
    }
}
