package interface_adapter.make_diagram;

import entity.TargetEntity;
import use_case.make_diagram.MakeDiagramOutputBoundary;

import java.nio.file.Path;
import java.util.List;

public class MakeDiagramPresenter implements MakeDiagramOutputBoundary {
    private final MakeDiagramViewModel viewModel;

    public MakeDiagramPresenter(MakeDiagramViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareDiagramContents(List<TargetEntity> shapes, String tikzCode) {
        MakeDiagramState state = viewModel.getState();
        state.setShapes(shapes);
        state.setTikzCode(tikzCode);
        state.setDrawing(!shapes.isEmpty());
        this.viewModel.notifyStateChanged();
    }

    @Override
    public void prepareDiagramRefresh(Path preview) {
        MakeDiagramState state = viewModel.getState();
        state.setPreview(preview);
        state.setPreviewMessage(null);
        state.setDrawing(false);
        this.viewModel.notifyStateChanged();
    }

    @Override
    public void preparePreviewFailView(String errorMessage) {
        MakeDiagramState state = viewModel.getState();
        state.setPreview(null);
        state.setPreviewMessage(errorMessage);
        state.setDrawing(false);
        this.viewModel.notifyStateChanged();
    }
}
