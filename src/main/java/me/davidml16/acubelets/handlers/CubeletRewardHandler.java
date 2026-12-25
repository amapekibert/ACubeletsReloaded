package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.utils.ComponentItems;
import com.cryptomorin.xseries.XMaterial;
import io.github.bananapuncher714.nbteditor.NBTEditor;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.LootHistoryMenu;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Profile;
import me.davidml16.acubelets.objects.Rarity;
import me.davidml16.acubelets.objects.loothistory.LootHistory;
import me.davidml16.acubelets.objects.loothistory.RewardHistory;
import me.davidml16.acubelets.objects.rewards.CommandObject;
import me.davidml16.acubelets.objects.rewards.ItemObject;
import me.davidml16.acubelets.objects.rewards.PermissionObject;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import me.davidml16.acubelets.database.DatabaseHandler.RewardEffect;

public class CubeletRewardHandler {

    private final Main main;
    private final Set<Runnable> awaitingDispatch=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private volatile boolean stopping;
    /** An action not yet entered is safe to defer during disable. Never cancel an
     * action which already entered Bukkit or a third-party command. */
    public void stopEffects(){stopping=true;for(Runnable cancel:List.copyOf(awaitingDispatch))cancel.run();}
    private Runnable trackDispatch(CompletableFuture<EffectResult> done,java.util.concurrent.atomic.AtomicBoolean started){
        Runnable cancel=()->{if(started.compareAndSet(false,true))done.complete(EffectResult.DEFERRED);};
        awaitingDispatch.add(cancel);done.whenComplete((v,e)->awaitingDispatch.remove(cancel));
        if(stopping||!main.isEnabled())cancel.run();return cancel;
    }

    public CubeletRewardHandler(Main main) {
        this.main = main;
    }

    public void loadRewards() {
        for (CubeletType cubeletType : main.getCubeletTypesHandler()
                .getTypes()
                .values()) {
            loadReward(cubeletType);
        }
    }

    public void loadReward(CubeletType cubeletType) {
        FileConfiguration config = main.getCubeletTypesHandler()
                .getConfig(cubeletType.getId());

        Map<String, List<Reward>> rewards = new HashMap<>();
        int rewardsLoaded = 0;

        if (config.contains("type.rewards")) {

            if (config.getConfigurationSection("type.rewards") != null) {

                int iterator = 0;

                for (String rewardid : config.getConfigurationSection("type.rewards")
                        .getKeys(false)) {

                    if (validRewardData(config, rewardid)) {

                        String rarity = config.getString("type.rewards." + rewardid + ".rarity");

                        if (cubeletType.getRarities()
                                .containsKey(rarity)) {

                            String name = config.getString("type.rewards." + rewardid + ".name");

                            ItemStack rewardIcon = null;
                            if (config.get("type.rewards." + rewardid + ".icon") instanceof MemorySection) {
                                if (config.contains("type.rewards." + rewardid + ".icon.texture")) {
                                    String[] iconTexture = config.getString("type.rewards." + rewardid + ".icon.texture").split(":");
                                    switch (iconTexture[0].toLowerCase()) {
                                        case "base64":
                                            rewardIcon = SkullUtils.itemFromBase64(iconTexture[1]);
                                            break;
                                        case "uuid":
                                            rewardIcon = SkullUtils.itemFromUUID(UUID.fromString(iconTexture[1]));
                                            break;
                                        case "name":
                                            rewardIcon = SkullUtils.itemFromName(iconTexture[1]);
                                            break;
                                        default:
                                            try {
                                                rewardIcon = ComponentItems.deserialize(Utils.getConfigurationSection(config, "type.rewards." + rewardid + ".icon"));
                                            } catch (IllegalArgumentException e) {
                                                String material = config.getString("type.rewards." + rewardid + ".icon.material");
                                                if (material != null) {
                                                    rewardIcon = new ItemBuilder(XMaterial.matchXMaterial(material).orElse(XMaterial.STONE).parseMaterial())
                                                            .setName(config.getString("type.rewards." + rewardid + ".name", main.getLanguageHandler().getMessage(null,"TypeDefaults.UnknownReward")))
                                                            .toItemStack();
                                                } else {
                                                    throw e;
                                                }
                                            }
                                            break;
                                    }
                                } else {
                                    try {
                                        rewardIcon = ComponentItems.deserialize(Utils.getConfigurationSection(config, "type.rewards." + rewardid + ".icon"));
                                    } catch (IllegalArgumentException e) {
                                        String material = config.getString("type.rewards." + rewardid + ".icon.material");
                                        if (material != null) {
                                            rewardIcon = new ItemBuilder(XMaterial.matchXMaterial(material).orElse(XMaterial.STONE).parseMaterial())
                                                    .setName(config.getString("type.rewards." + rewardid + ".name", main.getLanguageHandler().getMessage(null,"TypeDefaults.UnknownReward")))
                                                    .toItemStack();
                                        } else {
                                            throw e;
                                        }
                                    }
                                }
                            } else {
                                try {
                                    rewardIcon = ItemStack64.itemStackFromBase64(config.getString("type.rewards." + rewardid + ".icon"));
                                } catch (
                                        IOException e) {
                                    e.printStackTrace();
                                }
                            }

                            try {
                                rewardIcon = NBTEditor.set(rewardIcon, "reward_" + iterator, NBTEditor.CUSTOM_DATA, "rewardID");
                            } catch (
                                    IllegalArgumentException exception) {
                                exception.printStackTrace();
                                continue;
                            }

                            List<Reward> rewardsRarity;
                            if (rewards.get(rarity) == null) {
                                rewardsRarity = new ArrayList<>();
                            } else {
                                rewardsRarity = rewards.get(rarity);
                            }

                            List<CommandObject> commands = new ArrayList<>();
                            List<PermissionObject> permissions = new ArrayList<>();
                            List<ItemObject> items = new ArrayList<>();

                            if (config.contains("type.rewards." + rewardid + ".command"))
                                getRewardCommands(config, commands, rewardid);

                            if (config.contains("type.rewards." + rewardid + ".permission"))
                                getRewardPermissions(config, permissions, rewardid);

                            if (config.contains("type.rewards." + rewardid + ".item"))
                                getRewardItems(config, items, rewardid);

                            Reward reward = new Reward("reward_" + iterator, name, cubeletType.getRarities()
                                    .get(rarity), rewardIcon, cubeletType);
                            reward.setCommands(commands);
                            reward.setPermissions(permissions);
                            reward.setItems(items);

                            if (config.contains("type.rewards." + rewardid + ".rewardUUID"))
                                reward.setRewardUUID(UUID.fromString(config.getString("type.rewards." + rewardid + ".rewardUUID")));

                            reward.setBypassDuplicationSystem(config.getBoolean("type.rewards." + rewardid + ".bypassDuplicationSystem", false));

                            rewardsRarity.add(reward);

                            rewards.put(rarity, rewardsRarity);

                            iterator++;
                            rewardsLoaded++;

                        }

                    }

                }

            }

        }

        cubeletType.setRewards(rewards);
        cubeletType.saveType();
    }

    private void getRewardCommands(FileConfiguration config, List<CommandObject> list, String rewardid) {

        int i = 0;
        if (config.get("type.rewards." + rewardid + ".command") instanceof ArrayList) {
            for (String cmd : config.getStringList("type.rewards." + rewardid + ".command")) {
                list.add(new CommandObject("command-" + i, cmd));
                i++;
            }
        } else {
            list.add(new CommandObject("command-" + i, config.getString("type.rewards." + rewardid + ".command")));
        }

    }

    private void getRewardPermissions(FileConfiguration config, List<PermissionObject> list, String rewardid) {

        int i = 0;
        if (config.get("type.rewards." + rewardid + ".permission") instanceof ArrayList) {
            for (String permission : config.getStringList("type.rewards." + rewardid + ".permission")) {
                list.add(new PermissionObject("permission-" + i, permission));
                i++;
            }
        } else {
            list.add(new PermissionObject("permission-" + i, config.getString("type.rewards." + rewardid + ".permission")));
        }

    }

    private void getRewardItems(FileConfiguration config, List<ItemObject> list, String rewardid) {

        int i = 0;
        if (config.contains("type.rewards." + rewardid + ".item")) {
            if (config.getConfigurationSection("type.rewards." + rewardid + ".item") != null) {
                for (String itemid : config.getConfigurationSection("type.rewards." + rewardid + ".item")
                        .getKeys(false)) {
                    if (config.get("type.rewards." + rewardid + ".item." + itemid) instanceof MemorySection) {
                        list.add(new ItemObject("item-" + i, ComponentItems.deserialize(Utils.getConfigurationSection(config, "type.rewards." + rewardid + ".item." + itemid))));
                    } else {
                        try {
                            list.add(new ItemObject("item-" + i, ItemStack64.itemStackFromBase64(config.getString("type.rewards." + rewardid + ".item." + itemid))));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    i++;
                }
            }
        }

    }

    private boolean validRewardData(FileConfiguration config, String rewardID) {
        return config.contains("type.rewards." + rewardID + ".name") && config.contains("type.rewards." + rewardID + ".rarity") && config.contains("type.rewards." + rewardID + ".icon");
    }

    public Reward processReward(CubeletType cubeletType) {
        // Snapshot each eligible reward list before weighting. Admin edits cannot invalidate an index.
        record Pool(Rarity rarity,List<Reward> rewards){}
        List<Pool> pools=new ArrayList<>();
        for(var entry:cubeletType.getRewards().entrySet()){
            Rarity rarity=cubeletType.getRarities().get(entry.getKey());
            List<Reward> rewards=List.copyOf(entry.getValue());
            if(rarity!=null&&!rewards.isEmpty()&&Double.isFinite(rarity.getChance())&&rarity.getChance()>0)pools.add(new Pool(rarity,rewards));
        }
        if(pools.isEmpty())throw new IllegalStateException("No eligible rewards for "+cubeletType.getId());
        Rarity chosen=chooseOnWeight(pools.stream().map(Pool::rarity).toList());
        List<Reward> rewards=pools.stream().filter(p->p.rarity()==chosen).findFirst().orElseThrow().rewards();
        return rewards.get(ThreadLocalRandom.current().nextInt(rewards.size()));
    }

    /** DEFERRED is returned only when no external mutation was attempted. */
    private enum EffectResult { APPLIED, DEFERRED, UNKNOWN }
    private record PlannedEffect(RewardEffect record,Supplier<CompletableFuture<EffectResult>> action){}
    private PlannedEffect commandEffect(UUID player,String command){
        String normalized=command.trim().replaceFirst("^/", "");
        return new PlannedEffect(new RewardEffect("COMMAND",normalized),()->dispatchRewardCommand(player,normalized));
    }
    public CompletableFuture<Boolean> giveReward(CubeletMachine cubeletMachine, CubeletType cubeletType, Reward reward, UUID operation) {
        List<PlannedEffect> effects=new ArrayList<>();
        List<String> notices=new ArrayList<>();
        UUID playerUUID=cubeletMachine.getPlayerOpening().getUuid();
        String opener=cubeletMachine.getPlayerOpening().getName();
        boolean duplicate=main.isSetting("Rewards.Duplication.Enabled")&&isDuplicated(cubeletMachine,reward);
        int duplicatePoints=Math.max(0,cubeletMachine.getLastDuplicationPoints());
        String pointsCommand=main.getSetting("Rewards.Duplication.PointsCommand");
        boolean nativeDuplicate=duplicate&&(pointsCommand==null||pointsCommand.isBlank()||pointsCommand.trim().replaceFirst("^/", "").equalsIgnoreCase("points give %player% %points%"));
        boolean announce=main.isSetting("Rewards.Broadcast");
        LootHistory history=new LootHistory(playerUUID,cubeletType.getName(),System.currentTimeMillis(),new RewardHistory(reward.getRewardUUID(),reward.getName(),reward.getIcon().clone()));
        if(duplicate){
            if(!nativeDuplicate)effects.add(commandEffect(playerUUID,pointsCommand.replace("%player%",opener).replace("%points%",String.valueOf(duplicatePoints))));
        }else{
            for(CommandObject command:reward.getCommands()){
                String raw=command.getCommand();
                if(raw==null||raw.isBlank())continue;
                if(raw.startsWith("acubelets-actionbar all "))notices.add(raw.substring("acubelets-actionbar all ".length()));
                else effects.add(commandEffect(playerUUID,raw.replace("%player%",opener)));
            }
            for(PermissionObject permission:reward.getPermissions()){
                if(permission.getPermission()==null||permission.getPermission().isBlank())continue;
                String template=main.getSetting("Rewards.PermissionCommand");
                if(template==null||template.isBlank())throw new IllegalStateException("Missing reward permission command");
                effects.add(commandEffect(playerUUID,template.replace("%player%",opener).replace("%permission%",permission.getPermission())));
            }
            for(var object:reward.getItems()){
                ItemStack item=object.getItemStack().clone();
                String payload=ItemStack64.itemStackToBase64(item);
                effects.add(new PlannedEffect(new RewardEffect("ITEM",payload),()->deliverResumedItem(playerUUID,payload)));
            }
        }
        var db=main.getDatabaseHandler();
        // Persist the complete immutable effect plan before starting any external effect.
        CompletableFuture<Boolean> chain=db.prepareReward(operation,playerUUID,history,nativeDuplicate?duplicatePoints:0,effects.stream().map(PlannedEffect::record).toList());
        for(int i=0;i<effects.size();i++){
            int step=i;PlannedEffect effect=effects.get(i);
            chain=chain.thenCompose(ok->Boolean.TRUE.equals(ok)?runEffect(operation,step,"PENDING",effect):CompletableFuture.completedFuture(false));
        }
        return chain.thenCompose(ok->Boolean.TRUE.equals(ok)?db.finishRewardPlan(operation):CompletableFuture.completedFuture(false)).thenApply(ok->{
            if(ok&&main.isEnabled())try{
                // Cosmetic notifications are not a condition of payment and are never replayed.
                if(announce)MessageUtils.sendBroadcastMessage(main,opener,cubeletType,reward);
                MessageUtils.sendLootMessage(playerUUID,cubeletType,reward,duplicate,duplicatePoints);
                for(String notice:notices)for(Player viewer:Bukkit.getOnlinePlayers())RegionTasks.entity(main,viewer,()->{
                    String template=main.getLanguageHandler().getMessage(viewer,"Admin.RankActionbar");
                    String msg=template.isEmpty()?notice.replace("%player%",opener):template.replace("%player%",opener).replace("%reward%",reward.getName(viewer));
                    viewer.sendActionBar(me.davidml16.acubelets.localization.Text.component(viewer,msg));
                });
                Player online=Bukkit.getPlayer(playerUUID);if(online!=null)RegionTasks.entity(main,online,()->{
                    main.getMenuHandler().reloadAllMenus(online,LootHistoryMenu.class);
                    if(nativeDuplicate){main.getMenuHandler().reloadAllMenus(online,me.davidml16.acubelets.menus.player.crafting.CraftingMenu.class);main.getHologramImplementation().reloadHolograms(online);}
                });
            }catch(RuntimeException error){main.getLogger().warning("Reward committed; notification failed: "+error);}return ok;
        });
    }
    private CompletableFuture<Boolean> runEffect(UUID operation,int step,String expected,PlannedEffect effect){
        var db=main.getDatabaseHandler();
        return db.rewardEffectState(operation,step,expected,"RUNNING",null).thenCompose(claimed->{
            if(!claimed)return CompletableFuture.completedFuture(false);
            CompletableFuture<EffectResult> execution;
            try{execution=Objects.requireNonNull(effect.action().get());}catch(RuntimeException ex){execution=CompletableFuture.failedFuture(ex);}
            // A Bukkit command returning false may still have had side effects; never treat it as a safe rejection.
            return execution.handle((ok,error)->{
                boolean applied=error==null&&ok==EffectResult.APPLIED;
                boolean deferred=error==null&&ok==EffectResult.DEFERRED;
                String detail=applied?null:deferred?"Not attempted; waiting for recipient or scheduler":error==null?"Effect not acknowledged":error.toString();
                // Restore the exact previously authorized state, including explicit NO_EFFECT.
                return db.rewardEffectState(operation,step,"RUNNING",applied?"APPLIED":deferred?expected:"UNKNOWN",detail).thenApply(saved->saved&&applied);
            }).thenCompose(f->f);
        });
    }
    private final java.util.concurrent.atomic.AtomicBoolean recoveryScan=new java.util.concurrent.atomic.AtomicBoolean();
    public void recoverSafeRewards(){
        if(!main.isEnabled()||main.getPluginHandler().isReloading()||!recoveryScan.compareAndSet(false,true))return;
        main.getDatabaseHandler().safeRewardResumes().thenCompose(ids->{
            // Avoid an unbounded burst of console commands or SQL work on startup.
            CompletableFuture<Void> chain=CompletableFuture.completedFuture(null);
            for(UUID id:ids)chain=chain.thenCompose(v->resumeReward(id).handle((ok,error)->{
                if(error!=null)main.getLogger().warning("Reward recovery "+id+": "+error);return (Void)null;
            }));return chain;
        }).whenComplete((v,error)->{recoveryScan.set(false);if(error!=null)main.getLogger().warning("Reward recovery scan: "+error);});
    }
    /** Resume only definitely unstarted or operator-verified no-effect steps. */
    public CompletableFuture<Boolean> resumeReward(UUID operation){
        var db=main.getDatabaseHandler();
        return db.claimRewardResume(operation).thenCompose(plan->{
            if(plan==null)return CompletableFuture.completedFuture(false);
            UUID player=plan.player();
            // Validate the entire plan before starting any future (thenCompose may run inline).
            List<PlannedEffect> actions=new ArrayList<>();
            try{
                for(var row:plan.effects()){
                    PlannedEffect effect=switch(row.kind()){
                        case "COMMAND" -> commandEffect(player,row.payload());
                        case "ITEM" -> new PlannedEffect(new RewardEffect("ITEM",row.payload()),()->deliverResumedItem(player,row.payload()));
                        default -> throw new IllegalArgumentException("Unknown reward effect: "+row.kind());
                    };
                    actions.add(effect);
                }
            }catch(RuntimeException ex){main.getCubeletOpenHandler().release(player);return CompletableFuture.failedFuture(ex);}
            CompletableFuture<Boolean> chain=CompletableFuture.completedFuture(true);
            for(int i=0;i<actions.size();i++){
                var row=plan.effects().get(i);var effect=actions.get(i);
                chain=chain.thenCompose(ok->Boolean.TRUE.equals(ok)?runEffect(operation,row.step(),row.state(),effect):CompletableFuture.completedFuture(false));
            }
            return chain.thenCompose(ok->Boolean.TRUE.equals(ok)?db.finishRewardPlan(operation):CompletableFuture.completedFuture(false)).whenComplete((ok,error)->{
                main.getCubeletOpenHandler().release(player);
                if(error==null&&Boolean.TRUE.equals(ok)&&main.isEnabled()){
                    Player online=Bukkit.getPlayer(player);
                    if(online!=null)RegionTasks.entity(main,online,()->{
                        main.getLanguageHandler().send(online,"Cubelet.RewardRecovered");
                        main.getMenuHandler().reloadAllMenus(online,LootHistoryMenu.class);
                        main.getMenuHandler().reloadAllMenus(online,me.davidml16.acubelets.menus.player.crafting.CraftingMenu.class);
                        main.getHologramImplementation().reloadHolograms(online);
                    });
                }
            });
        });
    }
    /** Whole item delivery only: do not drop offline rewards in the world or partially
     * fill an inventory. The immutable SQL effect doubles as a durable mailbox. */
    private CompletableFuture<EffectResult> deliverResumedItem(UUID player,String payload){
        var done=new CompletableFuture<EffectResult>();Player target=Bukkit.getPlayer(player);
        if(target==null||!main.isEnabled()){done.complete(EffectResult.DEFERRED);return done;}
        var started=new java.util.concurrent.atomic.AtomicBoolean();
        Runnable retired=trackDispatch(done,started);
        if(done.isDone())return done;
        try{if(target.getScheduler().run(main,task->{
            if(!started.compareAndSet(false,true))return;
            try{
                if(stopping||!main.isEnabled()||!target.isOnline()){done.complete(EffectResult.DEFERRED);return;}
                ItemStack item=ItemStack64.itemStackFromBase64(payload);
                if(item==null||item.getType().isAir()||item.getAmount()<1)throw new IllegalArgumentException("Invalid reward item");
                var inventory=target.getInventory();
                int max=Math.min(item.getMaxStackSize(),inventory.getMaxStackSize());
                long space=0;
                for(ItemStack slot:inventory.getStorageContents()){
                    if(slot==null||slot.getType().isAir())space+=max;
                    else if(slot.isSimilar(item))space+=Math.max(0,max-slot.getAmount());
                }
                if(space<item.getAmount()){done.complete(EffectResult.DEFERRED);return;}
                // If the inventory implementation unexpectedly only partially accepts it,
                // preserve UNKNOWN instead of ever replaying a possibly delivered item.
                var overflow=inventory.addItem(item.clone());
                if(!overflow.isEmpty()){done.complete(EffectResult.UNKNOWN);return;}
                done.complete(EffectResult.APPLIED);
            }catch(Exception ex){done.completeExceptionally(ex);}
        },retired)==null)retired.run();}catch(RuntimeException ex){if(started.compareAndSet(false,true))done.complete(EffectResult.DEFERRED);else done.completeExceptionally(ex);}
        return done;
    }
    private CompletableFuture<EffectResult> dispatchRewardCommand(UUID player,String command){
        var done=new CompletableFuture<EffectResult>();
        if(command.isBlank()){done.completeExceptionally(new IllegalArgumentException("Empty reward command"));return done;}
        var started=new java.util.concurrent.atomic.AtomicBoolean();
        Runnable cancelled=trackDispatch(done,started);
        if(done.isDone())return done;
        try{
            var scheduled=RegionTasks.global(main,()->{
                if(!started.compareAndSet(false,true))return;
                if(stopping||!main.isEnabled()||Bukkit.getPlayer(player)==null){done.complete(EffectResult.DEFERRED);return;}
                try{done.complete(Bukkit.dispatchCommand(Bukkit.getConsoleSender(),command)?EffectResult.APPLIED:EffectResult.UNKNOWN);}catch(RuntimeException ex){done.completeExceptionally(ex);}
            });
            if(scheduled==null)cancelled.run();
        }catch(RuntimeException ex){if(started.compareAndSet(false,true))done.complete(EffectResult.DEFERRED);else done.completeExceptionally(ex);}
        return done;
    }

    public RepeatingTask duplicationTask(CubeletMachine cubeletMachine, Reward reward) {

        if (isDuplicated(cubeletMachine, reward)) {

            return main.getHologramImplementation()
                    .duplicationRewardHologram(cubeletMachine, reward);

        }

        return null;

    }

    public boolean isDuplicated(CubeletMachine cubeletMachine, Reward reward) {

        Profile profile = main.getPlayerDataHandler()
                .getData(cubeletMachine.getPlayerOpening()
                        .getUuid());

        if (profile == null) return true;

        if (reward.isBypassDuplicationSystem())
            return false;

        LootHistory lootHistory = profile.getLootHistory()
                .stream()
                .filter(history -> history.getRewardHistory()
                        .getUUID()
                        .toString()
                        .equalsIgnoreCase(reward.getRewardUUID()
                                .toString()))
                .findFirst()
                .orElse(null);

        return lootHistory != null;

    }

    public List<Rarity> getAvailableRarities(CubeletType cubeletType) {
        List<Rarity> rarities = new ArrayList<>();
        for (String idRarity : cubeletType.getRewards()
                .keySet()) {
            rarities.add(cubeletType.getRarities()
                    .get(idRarity));
        }
        return rarities;
    }


    public Rarity chooseOnWeight(List<Rarity> items) {
        List<Rarity> eligible=items.stream().filter(java.util.Objects::nonNull).filter(r->Double.isFinite(r.getChance())&&r.getChance()>0).toList();
        double total=eligible.stream().mapToDouble(Rarity::getChance).sum();
        if(!Double.isFinite(total)||total<=0)throw new IllegalArgumentException("No positive rarity weights");
        double roll=ThreadLocalRandom.current().nextDouble(total);
        for(Rarity rarity:eligible){roll-=rarity.getChance();if(roll<0)return rarity;}
        return eligible.getLast();
    }

}
