package use_case.edit_element;
import java.util.List;
import entity.TargetEntity;

public class EditElementOutputData {
    private final int index;
    private final List<TargetEntity> remainingShapes;
    private final boolean deleted;

    public EditElementOutputData(int index, List<TargetEntity> remainingShapes, boolean deleted) {
        this.index = index;
        this.remainingShapes = remainingShapes;
        this.deleted = deleted;
    }

    public int getIndex() {
        return index;
    }

    public List<TargetEntity> getRemainingShapes() {
        return remainingShapes;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
