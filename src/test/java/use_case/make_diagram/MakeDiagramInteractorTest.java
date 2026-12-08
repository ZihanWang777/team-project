package use_case.make_diagram;

import entity.FunctionEntity;
import entity.TargetEntity;
import entity.User;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MakeDiagramInteractorTest {
    private final FakeDiagramFile file = new FakeDiagramFile();
    private String diagramCode;
    private final List<Path> refreshes = new ArrayList<>();
    private final User user = new User("ada", "password");
    private final MakeDiagramInteractor interactor =
            new MakeDiagramInteractor(file, new RecordingPresenter(), new MakeDiagramUserDataAccessInterface() {
                @Override
                public User get(String username) {
                    assertEquals("ada", username);
                    return user;
                }

                @Override
                public String getCurrentUsername() {
                    return "ada";
                }
            });

    @Test
    void appendsOneEntityAndRefreshesTheGeneratedPreview() {
        interactor.execute(function("x"));

        assertEquals("existing drawing", file.lines.get(0));
        assertTrue(file.lines.get(1).endsWith("plot ({\\x}, {(\\x)});"));
        assertEquals(List.of(file.preview), refreshes);
    }

    @Test
    void rebuildsFromCurrentUsersEntitiesInOrder() {
        user.setEntities(function("x"));
        user.setEntities(function("2"));

        interactor.execute();

        assertEquals(2, file.lines.size());
        assertTrue(file.lines.get(0).endsWith("plot ({\\x}, {(\\x)});"));
        assertTrue(file.lines.get(1).endsWith("plot ({\\x}, {2});"));
        assertEquals(List.of(file.preview), refreshes);
    }

    @Test
    void clearsThePreviewAndCodeWithoutRenderingAnEmptyDiagram() {
        interactor.execute(List.of());

        assertEquals(List.of("existing drawing"), file.lines);
        assertEquals("", diagramCode);
        assertEquals(1, refreshes.size());
        assertNull(refreshes.get(0));
    }

    private TargetEntity function(String expression) {
        return new FunctionEntity("plot", "solid", "#000000", expression, 0, 1);
    }

    private class RecordingPresenter implements MakeDiagramOutputBoundary {
        @Override
        public void prepareDiagramRefresh(Path preview) {
            refreshes.add(preview);
        }

        @Override
        public void prepareDiagramContents(List<TargetEntity> shapes, String tikzCode) {
            diagramCode = tikzCode;
        }

        @Override
        public void preparePreviewFailView(String errorMessage) {
            fail(errorMessage);
        }
    }

    private static class FakeDiagramFile implements MakeDiagramDataAccessInterface {
        private final Path preview = Path.of("preview.png");
        private final List<String> lines = new ArrayList<>(List.of("existing drawing"));

        @Override
        public void append(String tikzCode) {
            lines.add(tikzCode);
        }

        @Override
        public void regenerate(List<String> tikzCode) {
            lines.clear();
            lines.addAll(tikzCode);
        }

        @Override
        public Path toPreview() {
            return preview;
        }
    }
}
