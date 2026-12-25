package me.davidml16.acubelets.handlers;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.api.CubeletReceivedEvent;
import me.davidml16.acubelets.database.DatabaseHandler;
import me.davidml16.acubelets.menus.player.CubeletsMenu;
import me.davidml16.acubelets.menus.player.crafting.CraftingMenu;
import me.davidml16.acubelets.menus.player.gifts.GiftCubeletMenu;
import me.davidml16.acubelets.menus.player.gifts.GiftMenu;
import me.davidml16.acubelets.objects.Cubelet;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.Profile;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.*;

public class TransactionHandler {

    private Main main;

    public TransactionHandler(Main main) {
        this.main = main;
    }

    public void giveCubelet(String player,String type,int amount,DatabaseHandler.Callback<CubeletType> callback) throws SQLException {
        var sender=me.davidml16.acubelets.localization.Text.viewer();
        java.util.function.Consumer<UUID> action=id->{var selected=selectType(type);giveCommitted(id,selected,amount).whenComplete((given,error)->{
            if(error!=null){main.getLogger().severe("Case grant failed: "+error);if(sender!=null)main.getLanguageHandler().send(sender,"Admin.TransactionFailed");return;}
            if(given==null){if(sender!=null)main.getLanguageHandler().send(sender,"Admin.TransactionFailed");return;}
            Runnable notify=()->me.davidml16.acubelets.localization.Text.withViewer(sender,()->callback.done(given));
            if(sender instanceof Player p)RegionTasks.entity(main,p,notify);else if(sender!=null)RegionTasks.global(main,notify);else notify.run();
        });};
        Player online=Bukkit.getPlayer(player);if(online!=null)action.accept(online.getUniqueId());
        else main.getDatabaseHandler().getPlayerUUID(player,value->action.accept(UUID.fromString(value)));
    }
    public CubeletType giveCubelet(UUID uuid,String type,int amount) throws SQLException {
        CubeletType chosen=selectType(type);
        if(chosen==null||amount<=0)return null;
        giveCommitted(uuid,chosen,amount).exceptionally(error->{main.getLogger().severe("Case grant failed for "+uuid+": "+error);return null;});
        return chosen;
    }
    private CubeletType selectType(String id){
        if(!"random".equalsIgnoreCase(id))return main.getCubeletTypesHandler().getTypeBydId(id);
        var choices=new ArrayList<>(main.getCubeletTypesHandler().getTypes().values());
        return choices.isEmpty()?null:choices.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(choices.size()));
    }
    private java.util.concurrent.CompletableFuture<CubeletType> giveCommitted(UUID uuid,CubeletType type,int amount){
        if(type==null||amount<=0)return java.util.concurrent.CompletableFuture.completedFuture(null);
        List<Cubelet> cases=new ArrayList<>();for(int i=0;i<amount;i++)cases.add(new Cubelet(type));
        return main.getDatabaseHandler().insertCases(uuid,cases).thenApply(v->{

            Player p=Bukkit.getPlayer(uuid);if(p!=null)RegionTasks.entity(main,p,()->{
                refresh(uuid);Bukkit.getPluginManager().callEvent(new CubeletReceivedEvent(p,type,amount));
            });return type;
        });
    }
    private void refresh(UUID uuid){Player p=Bukkit.getPlayer(uuid);if(p!=null)RegionTasks.entity(main,p,()->{
        main.getMenuHandler().reloadAllMenus(p,CubeletsMenu.class);main.getMenuHandler().reloadAllMenus(p,CraftingMenu.class);
        main.getMenuHandler().reloadAllMenus(p,GiftMenu.class);main.getMenuHandler().reloadAllMenus(p,GiftCubeletMenu.class);
        main.getHologramImplementation().reloadHolograms(p);
    });}
    public void removeCubelet(String player, String type, int amount) throws SQLException {

        Player online=Bukkit.getPlayer(player);
        if(online != null) {

            UUID uuid = online.getUniqueId();

            removeCubelet(uuid, type, amount);

        } else {

            try {

                main.getDatabaseHandler().getPlayerUUID(player, result -> {

                    UUID uuid = UUID.fromString(result);

                    try {

                        removeCubelet(uuid, type, amount);

                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                });

            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }

        }

    }

    public void removeCubelet(UUID uuid,String type,int amount)throws SQLException{
        if(amount<=0||!main.getCubeletTypesHandler().getTypes().containsKey(type))return;
        main.getDatabaseHandler().deleteCases(uuid,type,amount).thenAccept(ids->{

            refresh(uuid);
        }).exceptionally(e->{main.getLogger().severe("Case removal failed: "+e);return null;});
    }
    public java.util.concurrent.CompletableFuture<Boolean> transferCubelets(UUID player,UUID target,CubeletType type,int amount){
        if(player.equals(target)||amount<=0||type==null||main.getCubeletCraftingHandler().isPending(player)||main.getCubeletCraftingHandler().isPending(target))return java.util.concurrent.CompletableFuture.completedFuture(false);
        Profile source=main.getPlayerDataHandler().getData(player);if(source==null)return java.util.concurrent.CompletableFuture.completedFuture(false);
        List<Cubelet> selected;
        synchronized(source){
            selected=source.getCubelets().stream().filter(c->c.getType().equalsIgnoreCase(type.getId())&&(c.getExpire()==-1||c.getExpire()>System.currentTimeMillis())).limit(amount).toList();
            if(selected.size()!=amount)return java.util.concurrent.CompletableFuture.completedFuture(false);
        }
        return main.getDatabaseHandler().transferCases(player,target,selected).thenApply(ok->{
            if(!ok)return false;
            for(UUID id:List.of(player,target)){
                Player online=Bukkit.getPlayer(id);if(online!=null)RegionTasks.entity(main,online,()->{main.getHologramImplementation().reloadHolograms(online);main.getMenuHandler().reloadAllMenus(online,CubeletsMenu.class);});
            }
            return true;
        }).exceptionally(error->{main.getLogger().severe("Gift outcome uncertain, verify source="+player+" target="+target+" items="+selected+": "+error);return false;});
    }

    public void givePoints(String player, int amount) throws SQLException {

        Player online=Bukkit.getPlayer(player);
        if(online != null) {

            UUID uuid = online.getUniqueId();

            givePoints(uuid, amount);

        } else {

            try {

                main.getDatabaseHandler().getPlayerUUID(player, result -> {

                    UUID uuid = UUID.fromString(result);

                    try {

                        givePoints(uuid, amount);

                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                });

            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }

        }

    }

    public void givePoints(UUID uuid,int amount)throws SQLException{
        if(amount<0)return;
        main.getDatabaseHandler().changePoints(uuid,amount,false).thenAccept(balance->{

            refresh(uuid);
        }).exceptionally(e->{main.getLogger().severe("Points update failed: "+e);return null;});
    }

    public void removePoints(String player, int amount) throws SQLException {

        Player online=Bukkit.getPlayer(player);
        if(online != null) {

            UUID uuid = online.getUniqueId();

            removePoints(uuid, amount);

        } else {

            try {

                main.getDatabaseHandler().getPlayerUUID(player, result -> {

                    UUID uuid = UUID.fromString(result);

                    try {

                        removePoints(uuid, amount);

                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                });

            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }

        }

    }

    public void removePoints(UUID uuid,int amount)throws SQLException{
        if(amount<0)return;
        main.getDatabaseHandler().changePoints(uuid,-((long)amount),false).thenAccept(balance->{

            refresh(uuid);
        }).exceptionally(e->{main.getLogger().severe("Points update failed: "+e);return null;});
    }

    public void setPoints(String player, int amount) throws SQLException {

        Player online=Bukkit.getPlayer(player);
        if(online != null) {

            UUID uuid = online.getUniqueId();

            setPoints(uuid, amount);

        } else {

            try {

                main.getDatabaseHandler().getPlayerUUID(player, result -> {

                    UUID uuid = UUID.fromString(result);

                    try {

                        setPoints(uuid, amount);

                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                });

            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }

        }

    }

    public void setPoints(UUID uuid,int amount)throws SQLException{
        if(amount<0)return;
        main.getDatabaseHandler().changePoints(uuid,amount,true).thenAccept(balance->{

            refresh(uuid);
        }).exceptionally(e->{main.getLogger().severe("Points update failed: "+e);return null;});
    }

}
