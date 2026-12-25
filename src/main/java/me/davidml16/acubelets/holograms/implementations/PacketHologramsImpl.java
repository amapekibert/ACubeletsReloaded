package me.davidml16.acubelets.holograms.implementations;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.enums.CubeletBoxState;
import me.davidml16.acubelets.holograms.*;
import me.davidml16.acubelets.localization.Text;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.*;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** Viewer-local virtual display entities; never accesses another region's world or entities. */
public final class PacketHologramsImpl implements HologramImplementation {
    private static final AtomicInteger IDS=new AtomicInteger(-1000000);
    private final Main main;
    private final HologramHandler handler;
    private record Visual(Function<Player,List<String>> lines, ItemStack icon, boolean openerOnly) {}
    private record Entry(int textId,int itemId,Location position,Component text,ItemStack icon) {}
    private final Map<CubeletMachine,Visual> visuals=new ConcurrentHashMap<>();
    private final Map<UUID,Map<CubeletMachine,Entry>> viewers=new ConcurrentHashMap<>();
    public PacketHologramsImpl(Main main,HologramHandler handler){this.main=main;this.handler=handler;}
    private void send(Player player,com.github.retrooper.packetevents.wrapper.PacketWrapper<?> packet){PacketEvents.getAPI().getPlayerManager().sendPacket(player,packet);}
    private int spawn(Player player,EntityType type,Location l,List<EntityData<?>> metadata){
        int id=IDS.getAndDecrement();
        send(player,new WrapperPlayServerSpawnEntity(id,Optional.of(UUID.randomUUID()),type,new Vector3d(l.getX(),l.getY(),l.getZ()),0,0,0,0,Optional.empty()));
        send(player,new WrapperPlayServerEntityMetadata(id,metadata));return id;
    }
    private void destroy(Player p,Entry e){if(e!=null){if(e.itemId()!=0)send(p,new WrapperPlayServerDestroyEntities(e.textId(),e.itemId()));else send(p,new WrapperPlayServerDestroyEntities(e.textId()));}}
    private void refresh(Player p,CubeletMachine b){RegionTasks.entity(main,p,()->render(p,b));}
    private void render(Player p,CubeletMachine b){
        var map=viewers.computeIfAbsent(p.getUniqueId(),k->new ConcurrentHashMap<>());
        Location position=b.getLocation(); Visual visual=visuals.get(b);
        if(!main.getCubeletBoxHandler().getMachines().containsValue(b)||!p.getWorld().equals(position.getWorld())||p.getLocation().distanceSquared(position)>handler.getVisibilityDistance()|| (visual==null&&b.getState()!=CubeletBoxState.EMPTY)|| (visual!=null&&visual.openerOnly()&&(!isOpener(b,p)))){
            destroy(p,map.remove(b));return;
        }
        List<String> lines=visual==null?handler.getLines(p):visual.lines().apply(p);
        ItemStack icon=visual==null||visual.icon()==null||lines.stream().noneMatch(l->l.contains("%reward_icon%"))?null:visual.icon().clone();
        Component text=Component.empty();boolean first=true;
        for(String line:lines){if(line.contains("%reward_icon%"))continue;if(!first)text=text.append(Component.newline());text=text.append(Text.component(p,line));first=false;}
        Location at=position.clone().add(.5,b.getBlockHeight()+.45+Math.max(0,lines.size()-1)*.13,.5);
        Entry old=map.get(b);
        if(old!=null&&old.position().equals(at)&&Objects.equals(old.icon(),icon)){
            if(!old.text().equals(text)){send(p,new WrapperPlayServerEntityMetadata(old.textId(),List.of(new EntityData<>(23,EntityDataTypes.ADV_COMPONENT,text))));map.put(b,new Entry(old.textId(),old.itemId(),at,text,icon));}return;
        }
        destroy(p,old);
        int textId=spawn(p,EntityTypes.TEXT_DISPLAY,at,List.of(new EntityData<>(15,EntityDataTypes.BYTE,(byte)3),new EntityData<>(23,EntityDataTypes.ADV_COMPONENT,text),new EntityData<>(27,EntityDataTypes.BYTE,(byte)1)));
        int itemId=icon==null?0:spawn(p,EntityTypes.ITEM_DISPLAY,position.clone().add(.5,b.getBlockHeight()+.35,.5),List.of(new EntityData<>(15,EntityDataTypes.BYTE,(byte)3),new EntityData<>(23,EntityDataTypes.ITEMSTACK,SpigotConversionUtil.fromBukkitItemStack(icon))));
        map.put(b,new Entry(textId,itemId,at,text,icon));
    }
    private boolean isOpener(CubeletMachine b,Player p){var opener=b.getPlayerOpening();return opener!=null&&opener.getUuid().equals(p.getUniqueId());}
    private void clear(Player p){var map=viewers.remove(p.getUniqueId());if(map!=null)map.values().forEach(e->destroy(p,e));}
    @Override public void loadHolograms(){for(Player p:Bukkit.getOnlinePlayers())loadHolograms(p);}
    @Override public void loadHolograms(Player p){reloadHolograms(p);}
    @Override public void loadHolograms(CubeletMachine b){reloadHologram(b);}
    @Override public void loadHolograms(Player p,CubeletMachine b){refresh(p,b);}
    @Override public void removeHolograms(){visuals.clear();for(Player p:Bukkit.getOnlinePlayers()){if(main.isEnabled())RegionTasks.entity(main,p,()->clear(p));else clear(p);}}
    @Override public void removeHolograms(Player p){RegionTasks.entity(main,p,()->clear(p));}
    @Override public void removeHolograms(CubeletMachine b){visuals.remove(b);for(Player p:Bukkit.getOnlinePlayers())RegionTasks.entity(main,p,()->{var map=viewers.get(p.getUniqueId());if(map!=null)destroy(p,map.remove(b));});}
    @Override public void reloadHolograms(){handler.setActualColor(handler.getColorAnimation().nextColor());for(Player p:Bukkit.getOnlinePlayers())reloadHolograms(p);}
    @Override public void reloadHolograms(Player p){RegionTasks.entity(main,p,()->{var map=viewers.get(p.getUniqueId());if(map!=null)for(var b:new ArrayList<>(map.keySet()))if(!main.getCubeletBoxHandler().getMachines().containsValue(b))destroy(p,map.remove(b));for(var b:main.getCubeletBoxHandler().getMachines().values())render(p,b);});}
    @Override public void reloadHologram(CubeletMachine b){if(b.isWaiting())visuals.remove(b);for(Player p:Bukkit.getOnlinePlayers())refresh(p,b);}
    @Override public void reloadHologram(Player p,CubeletMachine b){refresh(p,b);}
    @Override public void clearLines(CubeletMachine b){removeHolograms(b);}
    @Override public void clearHolograms(CubeletMachine b){removeHolograms(b);}
    @Override public void moveHologram(CubeletMachine b){reloadHologram(b);}
    @Override public void rewardHologram(CubeletMachine b,Reward r){var opener=b.getPlayerOpening();if(opener!=null){visuals.put(b,new Visual(p->handler.getLinesReward(p,opener,r),r.getIcon().clone(),false));for(Player p:Bukkit.getOnlinePlayers())refresh(p,b);}}
    @Override public void showTextAndIcon(CubeletMachine b,java.util.function.Function<Player,List<String>> lines,ItemStack item){visuals.put(b,new Visual(lines,item==null?null:item.clone(),false));for(Player p:Bukkit.getOnlinePlayers())refresh(p,b);}
    @Override public void moveHologramShowTextAndIcon(CubeletMachine b,List<String> lines){reloadHologram(b);}
    @Override public RepeatingTask duplicationRewardHologram(CubeletMachine b,Reward r){return new RepeatingTask(main,b.getOriginalLocation(),0,1){int points;public void run(){int max=b.getLastDuplicationPoints();points=Math.min(max,points+Math.max(1,max/40));int value=points;visuals.put(b,new Visual(p->handler.getLinesRewardDuplicated(p,r,value),r.getIcon().clone(),!main.isSetting("HDVisibleToAllPlayers")));for(Player p:Bukkit.getOnlinePlayers())refresh(p,b);}};}
}
