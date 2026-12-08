package interface_adapter.edit_element;

import java.util.ArrayList;
import java.util.List;

public class EditElementViewModel {

    private final List<EditElementViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "edit";

    private EditElementState state = new EditElementState();

    public EditElementState getState() {
        return this.state;
    }

    public void setState(EditElementState state) {
        this.state = state;
    }

    public void addListener(EditElementViewModelListener listener) {
        listeners.add(listener);
    }

    public void removeListener(EditElementViewModelListener listener) { listeners.remove(listener);}

    public void notifyStateChanged() {
        for (EditElementViewModelListener listener : new ArrayList<>(listeners)) {
            listener.stateChanged();
        }
    }
}
