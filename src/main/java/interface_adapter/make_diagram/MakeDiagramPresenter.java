package interface_adapter.make_diagram;

import use_case.make_diagram.MakeDiagramOutputBoundary;

import java.nio.file.Path;

public class MakeDiagramPresenter implements MakeDiagramOutputBoundary {
    private final MakeDiagramViewModel viewModel;

    public MakeDiagramPresenter(MakeDiagramViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareDiagramRefresh(Path preview) {
        this.viewModel.notifyStateChanged();
    }
}
