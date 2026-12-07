package use_case.edit_element;

import java.util.List;
import entity.TargetEntity;

public interface EditElementDataAccessInterface {
    TargetEntity getElement(int index);
    List<TargetEntity> getAllElements();
    void delete (int index);
    void replace (int index, TargetEntity newShape);

}
