package org.example;

import java.util.ArrayDeque;
import java.util.Deque;

public class HistoryManager {
    private final Deque<StringMemento> history = new ArrayDeque<>();
    private final SBClass sbClass;
    private final int maxHistorySize;

    public HistoryManager(SBClass sbClass, int maxHistorySize) {
        this.sbClass = sbClass;
        this.maxHistorySize = maxHistorySize;
    }

    public void backup(){
        if (history.size() >= maxHistorySize){
            history.removeFirst();
        }
        history.addLast(sbClass.save());
    }

    public boolean undo(){
        if (history.isEmpty()){
            return false;
        }
        StringMemento strLastState = history.removeLast();
        sbClass.restore(strLastState);
        return true;
    }

    public int getMaxHistorySize(){
        return maxHistorySize;
    }

    public int getSize(){
        return history.size();
    }
}
