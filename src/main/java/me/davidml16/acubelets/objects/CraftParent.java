package me.davidml16.acubelets.objects;

import java.util.ArrayList;
import java.util.List;

public class CraftParent {

    private volatile String cubeletType;
    private volatile int slot;

    private volatile List<CraftIngredient> ingrediens;

    public CraftParent(String cubeletType, int slot) {
        this.cubeletType = cubeletType;
        this.slot = slot;
        this.ingrediens = new java.util.concurrent.CopyOnWriteArrayList<>();
    }

    public CraftParent(String cubeletType, int slot, List<CraftIngredient> ingrediens) {
        this.cubeletType = cubeletType;
        this.slot = slot;
        this.ingrediens = new java.util.concurrent.CopyOnWriteArrayList<>(ingrediens);
    }

    public CraftParent snapshot(){return new CraftParent(cubeletType,slot,ingrediens.stream().map(CraftIngredient::snapshot).toList());}

    public String getCubeletType() {
        return cubeletType;
    }

    public void setCubeletType(String cubeletType) {
        this.cubeletType = cubeletType;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) { this.slot = slot; }

    public List<CraftIngredient> getIngrediens() {
        return ingrediens;
    }

    public void setIngrediens(List<CraftIngredient> ingrediens) {
        this.ingrediens = new java.util.concurrent.CopyOnWriteArrayList<>(ingrediens);
    }

}
