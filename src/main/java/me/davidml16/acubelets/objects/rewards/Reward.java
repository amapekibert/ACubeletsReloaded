package me.davidml16.acubelets.objects.rewards;

import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Rarity;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Reward {

    private volatile String id;
    private volatile String name;
    private volatile Rarity rarity;
    private volatile ItemStack icon;
    private volatile CubeletType parentCubelet;
    private volatile boolean bypassDuplicationSystem;

    private volatile List<CommandObject> commands=new java.util.concurrent.CopyOnWriteArrayList<>();
    private volatile List<PermissionObject> permissions=new java.util.concurrent.CopyOnWriteArrayList<>();
    private volatile List<ItemObject> items=new java.util.concurrent.CopyOnWriteArrayList<>();

    private volatile UUID rewardUUID;

    public Reward(String id, String name, Rarity rarity, ItemStack icon, CubeletType parentCubelet) {
        this.id = id;
        this.name = name;
        this.rarity = rarity;
        this.icon = icon;
        this.parentCubelet = parentCubelet;
        this.rewardUUID = UUID.randomUUID();
        this.bypassDuplicationSystem = true;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() { return name; }

    public String getName(org.bukkit.entity.Player viewer) {
        Object value = parentCubelet.localized(viewer, "rewards." + rewardUUID + ".name");
        return me.davidml16.acubelets.localization.Text.markup(viewer, value instanceof String text ? text : name);
    }

    public String getRarityName(org.bukkit.entity.Player viewer) {
        Object value = parentCubelet.localized(viewer, "rarities." + rarity.getId() + ".name");
        return me.davidml16.acubelets.localization.Text.markup(viewer, value instanceof String text ? text : rarity.getName());
    }

    public void setName(String name) { this.name = name; }

    public Rarity getRarity() { return rarity; }

    public void setRarity(Rarity rarity) { this.rarity = rarity; }

    public ItemStack getIcon() {
        return icon;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon;
    }

    public CubeletType getParentCubelet() { return parentCubelet; }

    public void setParentCubelet(CubeletType parentCubelet) { this.parentCubelet = parentCubelet; }

    public UUID getRewardUUID() {
        return rewardUUID;
    }

    public void setRewardUUID(UUID rewardUUID) {
        this.rewardUUID = rewardUUID;
    }

    public boolean isBypassDuplicationSystem() {
        return bypassDuplicationSystem;
    }

    public void setBypassDuplicationSystem(boolean bypassDuplicationSystem) {
        this.bypassDuplicationSystem = bypassDuplicationSystem;
    }

    public List<CommandObject> getCommands() {
        return commands;
    }

    public void setCommands(List<CommandObject> commands) {
        this.commands = new java.util.concurrent.CopyOnWriteArrayList<>(commands);
    }

    public CommandObject getCommand(String id) {
        return commands.stream().filter(commandObject -> commandObject.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public void recreateCommands() {
        int i = 0;
        for(CommandObject commandObject : getCommands()) {
            commandObject.setId("command-" + i);
            i++;
        }
    }


    public List<PermissionObject> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<PermissionObject> permissions) {
        this.permissions = new java.util.concurrent.CopyOnWriteArrayList<>(permissions);
    }

    public PermissionObject getPermission(String id) {
        return permissions.stream().filter(permissionObject -> permissionObject.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public void recreatePermissions() {
        int i = 0;
        for(PermissionObject permissionObject : getPermissions()) {
            permissionObject.setId("permission-" + i);
            i++;
        }
    }


    public List<ItemObject> getItems() {
        return items;
    }

    public void setItems(List<ItemObject> items) { this.items = new java.util.concurrent.CopyOnWriteArrayList<>(items); }

    public ItemObject getItem(String id) {
        return items.stream().filter(itemObject -> itemObject.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public void recreateItems() {
        int i = 0;
        for(ItemObject itemObject : getItems()) {
            itemObject.setId("item-" + i);
            i++;
        }
    }



    @Override
    public String toString() {
        return "Reward{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", rarity=" + rarity +
                ", icon=" + icon +
                '}';
    }

}
