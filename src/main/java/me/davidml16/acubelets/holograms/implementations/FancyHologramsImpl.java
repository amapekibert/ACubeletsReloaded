package me.davidml16.acubelets.holograms.implementations;

import de.oliver.fancyholograms.api.FancyHologramsPlugin;
import de.oliver.fancyholograms.api.data.TextHologramData;
import de.oliver.fancyholograms.api.data.ItemHologramData;
import de.oliver.fancyholograms.api.data.property.Visibility;
import de.oliver.fancyholograms.api.hologram.Hologram;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.enums.CubeletBoxState;
import me.davidml16.acubelets.holograms.*;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.RepeatingTask;
import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.animations.AnimationMotion;
import org.bukkit.Location;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.*;

/** Per-viewer nonpersistent packet holograms. Render data is captured on viewer owner; manager mutations are serialized. */
public final class FancyHologramsImpl implements HologramImplementation {
    private final Main main;
    private final HologramHandler handler;
    private final Map<CubeletMachine,Map<UUID,Entry>> entries=new java.util.concurrent.ConcurrentHashMap<>();
    private record Entry(Hologram text,Hologram icon) {}
    private record Viewer(CubeletMachine box,UUID uuid) {}
    private record Visual(java.util.function.Function<Player,List<String>> lines,ItemStack icon,boolean openerOnly) {}
    private final Map<CubeletMachine,Visual> visuals=new ConcurrentHashMap<>();
    private final Map<Viewer,Long> revisions=new ConcurrentHashMap<>();
    private final AtomicLong revision=new AtomicLong();
    private void manager(Runnable task){
        if(!AnimationMotion.isFolia() && Bukkit.isPrimaryThread()) task.run();
        else if(Bukkit.isGlobalTickThread() || !main.isEnabled()) task.run();
        else if(main.isEnabled()) RegionTasks.global(main,task);
    }
    private void request(Player player,CubeletMachine box,Supplier<List<String>> lines,ItemStack icon){
        UUID uuid=player.getUniqueId(); Viewer key=new Viewer(box,uuid); long rev=revision.incrementAndGet();revisions.put(key,rev);
        Location position=box.getLocation();double height=box.getBlockHeight();ItemStack copy=icon==null?null:icon.clone();
        RegionTasks.entity(main,player,()->{
            if(!Objects.equals(revisions.get(key),rev)) return;
            boolean visible=main.getCubeletBoxHandler().getMachineByLocation(box.getOriginalLocation())==box&&player.getWorld().equals(position.getWorld());
            List<String> result=visible?lines.get().stream().map(l->me.davidml16.acubelets.localization.Text.resolvedMarkup(player,l)).toList():List.of();
            manager(()->{
                if(!Objects.equals(revisions.get(key),rev))return;
                if(visible)render(uuid,box,position,height,result,copy);
                else {var map=entries.get(box);if(map!=null)remove(map.remove(uuid));}
            });
        });
    }
    public FancyHologramsImpl(Main main,HologramHandler handler){this.main=main;this.handler=handler;}
    private void remove(Hologram h){if(h==null)return;Visibility.ManualVisibility.remove(h);FancyHologramsPlugin.get().getHologramManager().removeHologram(h);}
    private void remove(Entry e){if(e!=null){remove(e.text());remove(e.icon());}}
    private void render(UUID viewer,CubeletMachine box,Location position,double height,List<String> lines,ItemStack icon){
        var map=entries.computeIfAbsent(box,b->new java.util.concurrent.ConcurrentHashMap<>());
        var old=map.get(viewer);
        var manager=FancyHologramsPlugin.get().getHologramManager();
        var loc=position.clone().add(.5,height+.45+Math.max(0,lines.size()-1)*.13,.5);
        var text=lines.stream().filter(l->!l.contains("%reward_icon%")).toList();
        Hologram h;
        if(old==null){
            var data=new TextHologramData("acubelets_"+UUID.randomUUID(),loc);
            data.setPersistent(false);data.setVisibility(Visibility.MANUAL);data.setVisibilityDistance(main.getConfig().getInt("Holograms.VisibilityDistance"));data.setText(new ArrayList<>(text));
            h=manager.create(data);manager.addHologram(h);Visibility.ManualVisibility.addDistantViewer(h,viewer);
        }else{h=old.text();h.getData().setLocation(loc);((TextHologramData)h.getData()).setText(new ArrayList<>(text));h.queueUpdate();}
        Hologram item=old==null?null:old.icon();
        if(icon!=null&&lines.stream().anyMatch(l->l.contains("%reward_icon%"))){
            var iconLocation=position.clone().add(.5,height+.35,.5);
            if(item==null){
                var data=new ItemHologramData("acubelets_icon_"+UUID.randomUUID(),iconLocation);
                data.setItemStack(icon.clone());data.setPersistent(false);data.setVisibility(Visibility.MANUAL);data.setVisibilityDistance(main.getConfig().getInt("Holograms.VisibilityDistance"));
                item=manager.create(data);manager.addHologram(item);Visibility.ManualVisibility.addDistantViewer(item,viewer);
            }else{
                var data=(ItemHologramData)item.getData();data.setLocation(iconLocation);data.setItemStack(icon.clone());item.queueUpdate();
            }
        }else if(item!=null){remove(item);item=null;}
        map.put(viewer,new Entry(h,item));
    }
    @Override public void loadHolograms(){for(Player p:Bukkit.getOnlinePlayers())loadHolograms(p);}
    @Override public void loadHolograms(Player p){for(var b:main.getCubeletBoxHandler().getMachines().values())loadHolograms(p,b);}
    @Override public void loadHolograms(CubeletMachine b){for(Player p:Bukkit.getOnlinePlayers())loadHolograms(p,b);}
    @Override public void loadHolograms(Player p,CubeletMachine b){reloadHologram(p,b);}
    @Override public void removeHolograms(){visuals.clear();revisions.clear();manager(()->{for(var map:entries.values())map.values().forEach(this::remove);entries.clear();});}
    @Override public void removeHolograms(Player p){UUID uuid=p.getUniqueId();revisions.keySet().removeIf(k->k.uuid().equals(uuid));manager(()->{for(var map:entries.values())remove(map.remove(uuid));});}
    @Override public void removeHolograms(CubeletMachine b){visuals.remove(b);revisions.keySet().removeIf(k->k.box()==b);manager(()->{var map=entries.remove(b);if(map!=null)map.values().forEach(this::remove);});}
    @Override public void reloadHolograms(){handler.setActualColor(handler.getColorAnimation().nextColor());for(Player p:Bukkit.getOnlinePlayers())reloadHolograms(p);}
    @Override public void reloadHolograms(Player p){for(var b:main.getCubeletBoxHandler().getMachines().values())reloadHologram(p,b);}
    @Override public void reloadHologram(CubeletMachine b){if(b.isWaiting())visuals.remove(b);for(Player p:Bukkit.getOnlinePlayers())reloadHologram(p,b);}
    @Override public void reloadHologram(Player p,CubeletMachine b){
        var visual=visuals.get(b);var opener=b.getPlayerOpening();
        if(b.isWaiting())request(p,b,()->handler.getLines(p),null);
        else if(visual!=null&&(!visual.openerOnly()||(opener!=null&&opener.getUuid().equals(p.getUniqueId()))))request(p,b,()->visual.lines().apply(p),visual.icon());
        else {UUID uuid=p.getUniqueId();Viewer key=new Viewer(b,uuid);long rev=revision.incrementAndGet();revisions.put(key,rev);manager(()->{if(!Objects.equals(revisions.get(key),rev))return;var map=entries.get(b);if(map!=null)remove(map.remove(uuid));revisions.remove(key,rev);});}
    }
    @Override public void clearLines(CubeletMachine b){removeHolograms(b);}
    @Override public void clearHolograms(CubeletMachine b){removeHolograms(b);}
    @Override public void moveHologram(CubeletMachine b){reloadHologram(b);}
    @Override public void rewardHologram(CubeletMachine b,Reward r){var opener=b.getPlayerOpening();if(opener==null)return;visuals.put(b,new Visual(p->handler.getLinesReward(p,opener,r),r.getIcon().clone(),false));reloadHologram(b);}
    @Override public void showTextAndIcon(CubeletMachine b,java.util.function.Function<Player,List<String>> lines,ItemStack item){visuals.put(b,new Visual(lines,item==null?null:item.clone(),false));reloadHologram(b);}
    @Override public void moveHologramShowTextAndIcon(CubeletMachine b,List<String> lines){reloadHologram(b);}
    @Override public RepeatingTask duplicationRewardHologram(CubeletMachine b,Reward r){return new RepeatingTask(main,b.getOriginalLocation(),0,1){int points;public void run(){int max=b.getLastDuplicationPoints();points=Math.min(max,points+Math.max(1,max/40));int value=points;visuals.put(b,new Visual(p->handler.getLinesRewardDuplicated(p,r,value),r.getIcon().clone(),!main.isSetting("HDVisibleToAllPlayers")));reloadHologram(b);}};}
}
