package interface_adapter.edit_element;

import entity.TargetEntity;

import java.util.ArrayList;
import java.util.List;

public class EditElementState {
    private List<TargetEntity> currentShapes = new ArrayList<>();
    private String errorMessage = "";
    private int index = -1;
    private boolean deleted = false;

    public List<TargetEntity> getCurrentShapes() {
        return currentShapes;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public int getIndex() {
        return index;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setCurrentShapes(List<TargetEntity> currentShapes) {
        this.currentShapes = currentShapes;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
