package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.Animation;
import me.davidml16.acubelets.utils.SkullUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;

public class PluginHandler {

    private final Main main;
    public PluginHandler(Main main) {
        this.main = main;
    }

    private final java.util.concurrent.atomic.AtomicBoolean reloading=new java.util.concurrent.atomic.AtomicBoolean();
    public boolean isReloading(){return reloading.get();}
    public void reloadAll(){requestReload(Bukkit.getConsoleSender());}
    public void requestReload(org.bukkit.command.CommandSender sender){
        if(!reloading.compareAndSet(false,true)){notify(sender,"Admin.ReloadBusy");return;}
        me.davidml16.acubelets.utils.RegionTasks.global(main,()->{
            if(busy()){reloading.set(false);notify(sender,"Admin.ReloadBusy");return;}
            main.getConversationHandler().close();
            var waits=new ArrayList<java.util.concurrent.CompletableFuture<Void>>();
            for(Player player:Bukkit.getOnlinePlayers()){
                var done=new java.util.concurrent.CompletableFuture<Void>();waits.add(done);
                Runnable close=()->{try{if(main.getMenuHandler().hasOpenedMenu(player))player.closeInventory();}finally{done.complete(null);}};
                if(player.getScheduler().run(main,t->close.run(),()->done.complete(null))==null)done.complete(null);
            }
            java.util.concurrent.CompletableFuture.allOf(waits.toArray(java.util.concurrent.CompletableFuture[]::new)).thenRun(()->
                me.davidml16.acubelets.utils.RegionTasks.global(main,()->{
                    try{if(busy()){notify(sender,"Admin.ReloadBusy");return;}reloadNow();notify(sender,"Commands.Reload");}
                    catch(RuntimeException ex){main.getLogger().severe("Reload failed: "+ex);notify(sender,"Admin.ReloadFailed");}
                    finally{reloading.set(false);for(Player p:Bukkit.getOnlinePlayers())me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->me.davidml16.acubelets.localization.LocalePackets.refresh(main,p));}
                }));
        });
    }
    private boolean busy(){return !main.getAnimationHandler().getTasks().isEmpty()||main.getCubeletCraftingHandler().hasPending()||main.getCubeletOpenHandler().hasPending();}
    private void notify(org.bukkit.command.CommandSender sender,String key){if(sender instanceof Player p)me.davidml16.acubelets.utils.RegionTasks.entity(main,p,()->main.getLanguageHandler().send(p,key));else main.getLanguageHandler().send(sender,key);}
    private void reloadNow(){
        main.getPlayerDataHandler().saveAllPlayerDataAsync();
        main.reloadConfig();

        main.registerSettings();

        main.getMenuHandler().setClickType(main.getConfig().getString("Rewards.Preview.ClickType"));
        main.getCubeletBoxHandler().setClickType(main.getConfig().getString("CubeletMachine.ClickType"));

        main.getLanguageHandler().setLanguage(main.getConfig().getString("Language","en"));

        main.getHologramTask().stop();
        main.getLiveGuiTask().stop();
        main.getMachineEffectsTask().stop();

        main.getHologramImplementation().removeHolograms();
        main.getLanguageHandler().pushMessages();
        main.getCubeletBoxHandler().loadMachines();
        main.getCubeletTypesHandler().loadTypes();
        main.getCubeletRarityHandler().loadRarities();
        main.getCubeletRewardHandler().loadRewards();
        main.getCubeletTypesHandler().printLog();
        main.getCubeletCraftingHandler().loadCrafting();
        main.getLayoutHandler().loadLayouts();
        main.getAnimationHandler().loadAnimations();
        main.getHologramHandler().getColorAnimation().setColors(main.getConfig().getStringList("Holograms.ColorAnimation"));

        int distance = main.getConfig().getInt("Holograms.VisibilityDistance");
        main.getHologramHandler().setVisibilityDistance(distance * distance);

        main.getHologramImplementation().loadHolograms();

        main.getHologramTask().start();
        main.getMachineEffectsTask().start();

        if(main.isSetting("LiveGuiUpdates"))
            main.getLiveGuiTask().start();

        SkullUtils.reload();
    }

}
