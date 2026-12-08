package app;

import entity.TargetEntity;
import use_case.make_diagram.MakeDiagramInputBoundary;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runs the Make Diagram use case on its own thread, one request at a time,
 * so compiling LaTeX for the preview never freezes the window.
 */
class BackgroundMakeDiagram implements MakeDiagramInputBoundary {
    private final MakeDiagramInputBoundary makeDiagram;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "make-diagram");
        thread.setDaemon(true);
        return thread;
    });

    BackgroundMakeDiagram(MakeDiagramInputBoundary makeDiagram) {
        this.makeDiagram = makeDiagram;
    }

    @Override
    public void execute(TargetEntity entity) {
        worker.execute(() -> makeDiagram.execute(entity));
    }

    @Override
    public void execute(List<TargetEntity> entities) {
        List<TargetEntity> copy = new ArrayList<>(entities);
        worker.execute(() -> makeDiagram.execute(copy));
    }
}
