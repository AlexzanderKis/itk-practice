package org.example;

import java.util.ArrayDeque;
import java.util.Deque;

public class UndoableSB {
    private StringBuilder stringBuilder = new StringBuilder();
    private final Deque<String> history = new ArrayDeque<>();
    private final int maxHistorySize;

    public UndoableSB() {
        this(5);
    }
    public UndoableSB(int maxHistorySize) {
        if (maxHistorySize < 1) throw new IllegalArgumentException("maxHistorySize >= 1");
        this.maxHistorySize = maxHistorySize;
    }

    public void append(String newString) {
        backup();
        stringBuilder.append(newString);
    }

    public void backup() {
        if (history.size() >= maxHistorySize) {
            history.removeFirst();
        }
        history.addLast(stringBuilder.toString());
    }

    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        stringBuilder = new StringBuilder(history.removeLast());
        return true;
    }

 /*
    public int getMaxHistorySize() {
        return maxHistorySize;
    }

    public int getSize() {
        return history.size();
    }

        public void restore(StringMemento stringMemento) {
        this.sb = new StringBuilder(stringMemento.string());
    }
  */

    @Override
    public String toString() {
        return stringBuilder.toString();
    }
}
