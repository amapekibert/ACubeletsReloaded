package me.davidml16.acubelets.localization;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.RegionTasks;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** World-item presentation only. The authoritative stack is never modified by this listener. */
public final class GroundKeyLocalization implements Listener {
    private final Main main;
    private final Set<UUID> watched=ConcurrentHashMap.newKeySet();
    public GroundKeyLocalization(Main main){this.main=main;}
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void spawned(ItemSpawnEvent event){watch(event.getEntity());}
    @EventHandler(priority=EventPriority.MONITOR)
    public void loaded(EntitiesLoadEvent event){for(var entity:event.getEntities())if(entity instanceof Item item)RegionTasks.entity(main,item,()->watch(item));}
    private void watch(Item item){
        if(!KeyLocalization.isKey(item.getItemStack()))return;
        UUID uuid=item.getUniqueId();if(!watched.add(uuid))return;
        Runnable retired=()->watched.remove(uuid);
        try{
            if(item.getScheduler().runAtFixedRate(main,task->{
                if(!item.isValid()||!KeyLocalization.isKey(item.getItemStack())){task.cancel();retired.run();return;}
                var snapshot=item.getItemStack().clone();int entityId=item.getEntityId();var world=item.getWorld();
                for(var viewer:item.getTrackedBy())RegionTasks.entity(main,viewer,()->{
                    if(!viewer.isOnline()||viewer.getWorld()!=world)return;
                    var localized=KeyLocalization.render(viewer,snapshot.clone());
                    // Item metadata index 8 is the carried item on the targeted 1.21.11 protocol.
                    PacketEvents.getAPI().getPlayerManager().sendPacket(viewer,new WrapperPlayServerEntityMetadata(entityId,List.of(new EntityData<>(8,EntityDataTypes.ITEMSTACK,SpigotConversionUtil.fromBukkitItemStack(localized)))));
                });
            },retired,1L,10L)==null)retired.run();
        }catch(RuntimeException error){retired.run();main.getLogger().warning("Could not localize ground key: "+error);}
    }
}
