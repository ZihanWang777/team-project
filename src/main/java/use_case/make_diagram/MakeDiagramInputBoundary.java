package use_case.make_diagram;

import entity.TargetEntity;
import java.util.List;

public interface MakeDiagramInputBoundary {
    void execute(TargetEntity tikzCode);
    void execute(List<TargetEntity> entities);
}
