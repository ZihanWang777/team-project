package interface_adapter.make_diagram;

import java.util.ArrayList;

public class MakeDiagramViewModel {
    private final ArrayList<MakeDiagramViewModelListener> listeners = new ArrayList<>();
    private final MakeDiagramState state = new MakeDiagramState();

    public MakeDiagramState getState() {
        return state;
    }

    public void notifyStateChanged() {
        for (MakeDiagramViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void addListener(MakeDiagramViewModelListener listener) {
        listeners.add(listener);
    }
}
