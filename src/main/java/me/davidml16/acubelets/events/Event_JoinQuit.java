package me.davidml16.acubelets.events;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.menus.player.gifts.GiftPlayerMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class Event_JoinQuit implements Listener {

    private final Main main;

    public Event_JoinQuit(Main main) {
        this.main = main;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {

        Player player = e.getPlayer();
        main.getLanguageHandler().initializeClient(player.getUniqueId(),player.locale().toLanguageTag());

        player.getScheduler().runDelayed(main, task -> main.getHologramImplementation().loadHolograms(player), null, 20L);
        main.getPlayerDataHandler().loadPlayerData(player);
        me.davidml16.acubelets.localization.KeyLocalization.refresh(player);
        main.getCubeletOpenHandler().deliverKeyRefunds(player);

        main.getPlayerDataHandler().getDisconnectCacheTime().remove(player.getUniqueId());

        main.getMenuHandler().reloadAllMenus(GiftPlayerMenu.class);
    }

    @EventHandler
    public void localeChanged(org.bukkit.event.player.PlayerLocaleChangeEvent e){
        Player p=e.getPlayer();
        if(main.getLanguageHandler().setClient(p.getUniqueId(),e.locale().toLanguageTag()))me.davidml16.acubelets.localization.LocalePackets.languageChanged(main,p);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {

        Player player = e.getPlayer();

        main.getLanguageHandler().forget(player.getUniqueId());
        main.getEconomyHandler().forget(player.getUniqueId());
        me.davidml16.acubelets.animations.AnimationBlocks.forgetViewer(player.getUniqueId());
        me.davidml16.acubelets.localization.KeyLocalization.forget(player.getUniqueId());
        main.getConversationHandler().removeConversation(player);
        main.getMenuHandler().forceRemoveMenu(player);
        main.getHologramImplementation().removeHolograms(player);

        main.getDatabaseHandler().saveProfileAsync(main.getPlayerDataHandler().getData(player));


        main.getPlayerDataHandler().addDisconnectTime(player.getUniqueId(), System.currentTimeMillis());

        main.getDatabaseHandler().removeExpiredCubelets(player.getUniqueId());

        main.getMenuHandler().reloadAllMenus(GiftPlayerMenu.class);
    }

    @EventHandler(ignoreCancelled=true)
    public void inventoryOpened(org.bukkit.event.inventory.InventoryOpenEvent e){
        if(e.getPlayer() instanceof Player p)p.getScheduler().run(main,t->me.davidml16.acubelets.localization.KeyLocalization.refresh(p),null);
    }
    @EventHandler
    public void inventoryClosed(org.bukkit.event.inventory.InventoryCloseEvent e){
        if(e.getPlayer() instanceof Player p){
            p.getScheduler().run(main,t->{me.davidml16.acubelets.localization.KeyLocalization.refresh(p);main.getCubeletOpenHandler().deliverKeyRefunds(p);},null);
        }
    }
    @EventHandler(ignoreCancelled=true)
    public void inventoryClicked(org.bukkit.event.inventory.InventoryClickEvent e){if(e.getWhoClicked() instanceof Player p)p.getScheduler().run(main,t->me.davidml16.acubelets.localization.KeyLocalization.refresh(p),null);}
    @EventHandler(ignoreCancelled=true)
    public void inventoryDragged(org.bukkit.event.inventory.InventoryDragEvent e){if(e.getWhoClicked() instanceof Player p)p.getScheduler().run(main,t->me.davidml16.acubelets.localization.KeyLocalization.refresh(p),null);}
    @EventHandler(ignoreCancelled=true)
    public void pickedUp(org.bukkit.event.entity.EntityPickupItemEvent e){
        if(e.getEntity() instanceof Player p)p.getScheduler().run(main,t->me.davidml16.acubelets.localization.KeyLocalization.refresh(p),null);
    }
    @EventHandler
    public void worldLoaded(org.bukkit.event.world.WorldLoadEvent e){main.getCubeletBoxHandler().worldLoaded(e.getWorld());}
    @EventHandler
    public void worldChange(PlayerChangedWorldEvent e) {
        me.davidml16.acubelets.animations.AnimationBlocks.forgetViewer(e.getPlayer().getUniqueId());

        e.getPlayer().getScheduler().runDelayed(main, task -> {

            main.getHologramImplementation().removeHolograms(e.getPlayer());
            main.getHologramImplementation().loadHolograms(e.getPlayer());

        }, null, 40L);

    }

}
