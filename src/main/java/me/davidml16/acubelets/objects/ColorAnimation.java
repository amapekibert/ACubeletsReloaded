package me.davidml16.acubelets.objects;

import java.util.List;

public class ColorAnimation {

    private List<String> colors;
    private int index;

    public ColorAnimation() {
        this.index = 0;
    }

    public ColorAnimation(List<String> colors) {
        this.colors = colors;
        this.index = 0;
    }

    public List<String> getColors() {
        return colors;
    }

    public synchronized void setColors(List<String> colors) {
        this.colors = List.copyOf(colors);
        index=0;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public synchronized String nextColor() {
        if(colors==null||colors.isEmpty())return "<red>";
        index++;
        if(index >= colors.size()) index = 0;
        return colors.get(index);
    }

    public void reset() {
        this.index = 0;
    }

}
