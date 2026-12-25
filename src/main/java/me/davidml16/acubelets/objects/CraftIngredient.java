package me.davidml16.acubelets.objects;

import me.davidml16.acubelets.enums.CraftType;

import java.util.UUID;

public class CraftIngredient {

    private volatile UUID uuid;
    private volatile String parentType;
    private volatile CraftType craftType;
    private volatile String name;
    private volatile int amount;

    public CraftIngredient(String parentType, CraftType craftType, int amount) {
        this(parentType, craftType, "", amount);
    }

    public CraftIngredient(String parentType, CraftType craftType, String name, int amount) {
        this.uuid = UUID.randomUUID();
        this.parentType = parentType;
        this.craftType = craftType;
        this.amount = amount;

        if(craftType == CraftType.CUBELET)
            this.name = name;
        else if(craftType == CraftType.MONEY)
            this.name = "MONEY";
        else if(craftType == CraftType.POINTS)
            this.name = "POINTS";
    }

    public synchronized CraftIngredient snapshot(){var copy=new CraftIngredient(parentType,craftType,name,amount);copy.uuid=uuid;return copy;}

    public UUID getUuid() { return uuid; }

    public synchronized void setUuid(UUID uuid) { this.uuid = uuid; }

    public String getParentType() { return parentType; }

    public synchronized void setParentType(String parentType) {
        this.parentType = parentType;
    }

    public CraftType getCraftType() {
        return craftType;
    }

    public synchronized void setCraftType(CraftType craftType) {
        this.craftType = craftType;
    }

    public String getName() {
        return name;
    }

    public synchronized void setName(String name) {
        this.name = name;
    }

    public int getAmount() {
        return amount;
    }

    public synchronized void setAmount(int amount) {
        this.amount = amount;
    }

}
