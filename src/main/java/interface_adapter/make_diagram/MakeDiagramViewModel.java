package interface_adapter.make_diagram;

import java.util.ArrayList;

public class MakeDiagramViewModel {
    private final ArrayList<MakeDiagramViewModelListener> listeners = new ArrayList<>();

    public void notifyStateChanged() {
        for (MakeDiagramViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void addListener(MakeDiagramViewModelListener listener) {
        listeners.add(listener);
    }
}
