package me.davidml16.acubelets.objects;

import me.davidml16.acubelets.utils.ComponentItems;
import io.github.bananapuncher714.nbteditor.NBTEditor;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.interfaces.RarityComparator;
import me.davidml16.acubelets.interfaces.RewardComparator;
import me.davidml16.acubelets.interfaces.RewardIDComparator;
import me.davidml16.acubelets.objects.rewards.CommandObject;
import me.davidml16.acubelets.objects.rewards.ItemObject;
import me.davidml16.acubelets.objects.rewards.PermissionObject;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.ItemStack64;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CubeletType {

    private final Main main;

    private volatile String id;
    private volatile String name;

    private volatile Long expireTime;

    private volatile ItemStack icon;
    private volatile List<String> loreAvailable;
    private volatile List<String> loreExpired;
    private volatile List<String> description;

    private volatile String animation;

    private volatile Map<String, List<Reward>> rewards;
    private volatile Map<String, Rarity> rarities;

    private volatile ItemStack key;
    private record KeyTemplate(String name,List<String> lore){}
    private volatile KeyTemplate keyTemplate=new KeyTemplate(null,null);

    public CubeletType(Main main, String id, String name) {
        this.main = main;
        this.id = id;
        this.name = name;
        this.rewards = new java.util.concurrent.ConcurrentHashMap<>();
        this.rarities = new java.util.concurrent.ConcurrentHashMap<>();
        this.expireTime = 0L;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private volatile Map<String,Object> translations=Map.of();
    public void setTranslationSnapshot(FileConfiguration config){
        Map<String,Object> snapshot=new HashMap<>();var section=config.getConfigurationSection("type.translations");
        if(section!=null)section.getValues(true).forEach((key,value)->{
            int split=key.indexOf('.');if(split<0)return;
            String normalized=me.davidml16.acubelets.handlers.LanguageHandler.normalize(key.substring(0,split))+key.substring(split);
            if(value instanceof String)snapshot.put(normalized,value);else if(value instanceof List<?> list)snapshot.put(normalized,List.copyOf(list));
        });
        translations=Map.copyOf(snapshot);
        // Keep raw MiniMessage templates. A serialized Component may have
        // already escaped unresolved MiniPlaceholders, so cannot restore them.
        keyTemplate=new KeyTemplate(config.getString("type.key.name"),config.isList("type.key.lore")?List.copyOf(config.getStringList("type.key.lore")):null);
    }
    public Object localized(org.bukkit.entity.Player viewer,String key) {
        Map<String,Object> snapshot=translations;
        for(String lang:main.getLanguageHandler().candidates(viewer)){Object value=snapshot.get(lang+"."+key);if(value!=null)return value;}
        return null;
    }
    public String getName(org.bukkit.entity.Player viewer) {
        Object v=localized(viewer,"name");
        return me.davidml16.acubelets.localization.Text.markup(viewer,v instanceof String text?text:name);
    }
    private List<String> localList(org.bukkit.entity.Player viewer,String key,List<String> base) {
        Object v=localized(viewer,key);
        if(v instanceof List<?> list) return list.stream().filter(String.class::isInstance).map(String.class::cast).map(x->me.davidml16.acubelets.localization.Text.markup(viewer,x)).toList();
        return base;
    }
    public List<String> getDescription(org.bukkit.entity.Player viewer) { return localList(viewer,"description",description); }
    public List<String> getLoreAvailable(org.bukkit.entity.Player viewer) { return localList(viewer,"lore.opening.available",loreAvailable); }
    public List<String> getLoreExpired(org.bukkit.entity.Player viewer) { return localList(viewer,"lore.opening.expired",loreExpired); }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, List<Reward>> getRewards() {
        return rewards;
    }

    public void setRewards(Map<String, List<Reward>> rewards) {
        var copy=new java.util.concurrent.ConcurrentHashMap<String,List<Reward>>();rewards.forEach((id,list)->copy.put(id,new java.util.concurrent.CopyOnWriteArrayList<>(list)));this.rewards=copy;
    }

    public List<Reward> getAllRewards() {
        List<Reward> rewards = new ArrayList<>();
        List<Rarity> rarities = new ArrayList<>(getRarities().values());

        if (main.isSetting("Rewards.AutoSorting")) rarities.sort(new RarityComparator());

        for (Rarity rarity : rarities) {

            List<Reward> rarityRewards = new ArrayList<>(getRewards().getOrDefault(rarity.getId(), new ArrayList<>()));
            if (main.isSetting("Rewards.AutoSorting")) rarityRewards.sort(new RewardComparator());

            rewards.addAll(rarityRewards);

        }

        if (!main.isSetting("Rewards.AutoSorting")) rewards.sort(new RewardIDComparator());

        return rewards;
    }

    public Reward getReward(String id) {
        for (Reward reward : getAllRewards())
            if (reward.getId().equalsIgnoreCase(id)) return reward;
        return null;
    }

    public List<String> getRaritiesIDs() {
        List<Rarity> rts = new ArrayList<>(getRarities().values());
        rts.sort(new RarityComparator());

        List<String> rarities = new ArrayList<>();
        for (Rarity rarity : rts) {
            rarities.add(rarity.getId());
        }

        return rarities;
    }

    public Map<String, Rarity> getRarities() {
        return rarities;
    }

    public void setRarities(Map<String, Rarity> rarities) {
        this.rarities = new java.util.concurrent.ConcurrentHashMap<>(rarities);
    }

    public ItemStack getIcon() {
        return icon;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon;
    }

    public List<String> getLoreAvailable() {
        return loreAvailable;
    }

    public void setLoreAvailable(List<String> loreAvailable) {
        this.loreAvailable = new java.util.concurrent.CopyOnWriteArrayList<>(loreAvailable);
    }

    public List<String> getLoreExpired() {
        return loreExpired;
    }

    public void setLoreExpired(List<String> loreExpired) {
        this.loreExpired = new java.util.concurrent.CopyOnWriteArrayList<>(loreExpired);
    }

    public List<String> getDescription() {
        return description;
    }

    public void setDescription(List<String> description) {
        this.description = new java.util.concurrent.CopyOnWriteArrayList<>(description);
    }

    public String getAnimation() {
        return animation;
    }

    public void setAnimation(String animation) {
        this.animation = animation;
    }

    public Long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Long expireTime) {
        this.expireTime = expireTime;
    }

    public ItemStack getKey() {
        return key;
    }

    public void setKey(ItemStack key) {
        this.key = key;
        keyTemplate=new KeyTemplate(null,null);
    }

    public ItemStack getKeyNBT() {
        ItemStack key = getKey().clone();
        key = NBTEditor.set(key, getId(), NBTEditor.CUSTOM_DATA, "keyType");
        return key;
    }

    public ItemStack getKeyNBT(org.bukkit.entity.Player viewer) {
        return getKeyNBT();
    }
    public ItemStack localizeKey(org.bukkit.entity.Player viewer,ItemStack original) {
        ItemStack item=original.clone();
        Object name = localized(viewer, "key.name");
        Object lore = localized(viewer, "key.lore");
        KeyTemplate template=keyTemplate;
        if(name==null)name=template.name();if(lore==null)lore=template.lore();
        ItemStack canonical=getKey();if(canonical==null)return item;
        var meta=item.getItemMeta();var base=canonical.getItemMeta();
        if(meta==null||base==null)return item;
        meta.displayName(name instanceof String text ? me.davidml16.acubelets.localization.Text.component(viewer,text).decorationIfAbsent(net.kyori.adventure.text.format.TextDecoration.ITALIC,net.kyori.adventure.text.format.TextDecoration.State.FALSE) : base.displayName());
        meta.lore(lore instanceof List<?> lines ? lines.stream().filter(String.class::isInstance).map(String.class::cast).map(line -> me.davidml16.acubelets.localization.Text.component(viewer,line).decorationIfAbsent(net.kyori.adventure.text.format.TextDecoration.ITALIC,net.kyori.adventure.text.format.TextDecoration.State.FALSE)).toList() : base.lore());
        item.setItemMeta(meta);
        return item;
    }

    public void addReward(String rarity, Reward reward) {
        Map<String, List<Reward>> rewardsAll = getRewards();
        List<Reward> commandRewards;
        if (getRewards().get(rarity) == null) commandRewards = new ArrayList<>();
        else commandRewards = getRewards().get(rarity);
        commandRewards.add(reward);
        rewardsAll.put(reward.getRarity().getId(), commandRewards);
        setRewards(rewardsAll);
    }

    @Override
    public String toString() {
        return "CubeletType{" + "id='" + id + '\'' + ", name='" + name + '\'' + ", icon=" + icon + ", rewards=" + rewards + ", rarities=" + rarities + '}';
    }

    public void saveType() {

        FileConfiguration config = main.getCubeletTypesHandler().getConfig(id);

        config.set("type.key", null);
        if (!main.isSetting("SerializeBase64")) {
            ComponentItems.serialize(key, Utils.getConfigurationSection(config, "type.key"));
            KeyTemplate template=keyTemplate;
            if(template.name()!=null)config.set("type.key.name",template.name());
            if(template.lore()!=null)config.set("type.key.lore",template.lore());
        } else config.set("type.key", ItemStack64.itemStackToBase64(key));

        config.set("type.rarities", new ArrayList<>());

        if (config.contains("type.rarities")) {

            List<Rarity> rts = new ArrayList<>(rarities.values());
            rts.sort(new RarityComparator());

            for (Rarity rarity : rts) {
                config.set("type.rarities." + rarity.getId() + ".name", rarity.getName());
                config.set("type.rarities." + rarity.getId() + ".chance", rarity.getChance());
                config.set("type.rarities." + rarity.getId() + ".duplicatePointsRange", rarity.getDuplicatePointsRange());
            }

        }

        config.set("type.rewards", new ArrayList<>());

        if (config.contains("type.rewards")) {

            List<Reward> rewards = getAllRewards();

            for (int i = 0; i < rewards.size(); i++) {

                Reward reward = rewards.get(i);
                config.set("type.rewards.reward_" + i + ".name", reward.getName());
                config.set("type.rewards.reward_" + i + ".rarity", reward.getRarity().getId());

                config.set("type.rewards.reward_" + i + ".rewardUUID", reward.getRewardUUID().toString());
                config.set("type.rewards.reward_" + i + ".bypassDuplicationSystem", reward.isBypassDuplicationSystem());

                List<String> commands = new ArrayList<>();
                for (CommandObject command : reward.getCommands())
                    commands.add(command.getCommand());
                config.set("type.rewards.reward_" + i + ".command", commands);

                List<String> permissions = new ArrayList<>();
                for (PermissionObject permission : reward.getPermissions())
                    permissions.add(permission.getPermission());
                config.set("type.rewards.reward_" + i + ".permission", permissions);


                List<ItemObject> itemObjects = new ArrayList<>(reward.getItems());
                config.set("type.rewards.reward_" + i + ".item", new ArrayList<>());
                for (int j = 0; j < itemObjects.size(); j++) {
                    if (!main.isSetting("SerializeBase64")) ComponentItems.serialize(itemObjects.get(j)
                            .getItemStack(), Utils.getConfigurationSection(config, "type.rewards.reward_" + i + ".item.item_" + j));
                    else
                        config.set("type.rewards.reward_" + i + ".item.item_" + j, ItemStack64.itemStackToBase64(itemObjects.get(j)
                                .getItemStack()));
                }

                if (!main.isSetting("SerializeBase64"))
                    ComponentItems.serialize(new ItemBuilder(reward.getIcon()).hideAttributes().toItemStack(), Utils.getConfigurationSection(config, "type.rewards.reward_" + i + ".icon"));
                else
                    config.set("type.rewards.reward_" + i + ".icon", ItemStack64.itemStackToBase64(new ItemBuilder(reward.getIcon()).hideAttributes().toItemStack()));

            }

        }

        main.getCubeletTypesHandler().saveConfig(id);

    }

}
