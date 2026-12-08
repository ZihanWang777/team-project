package use_case.edit_element;

import use_case.LaTeXTranslation.LaTeXInputData;

public class EditElementInputData {
    private final int index;
    private final LaTeXInputData newData;

    public EditElementInputData(int index, LaTeXInputData newShapes) {
        this.index = index;
        this.newData = newShapes;
    }

    public int getIndex() {
        return index;
    }

    public LaTeXInputData getNewShapes() {
        return newData;
    }
}
