package interface_adapter.LaTeXTranslation;

import java.util.ArrayList;

public class LaTeXViewModel {
    private LaTeXState state = new LaTeXState();
    private final ArrayList<LaTeXViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "editor";

    public LaTeXState getState() {
        return state;
    }

    public void notifyStateChanged() {
        for (LaTeXViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void addListeners(LaTeXViewModelListener latexViewModelListener) {
        listeners.add(latexViewModelListener);
    }
}
