package org.example;

public class SBClass {
    private StringBuilder sb;

    public SBClass() {
        this.sb = new StringBuilder();
    }

    public void append(String newString){
        sb.append(newString);
    }

    public StringMemento save(){
        return new StringMemento(sb.toString());
    }

    public void restore(StringMemento stringMemento){
        this.sb = new StringBuilder(stringMemento.string());
    }

    @Override
    public String toString() {
        return sb.toString();
    }
}
