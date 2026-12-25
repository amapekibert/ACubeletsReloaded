package me.davidml16.acubelets.localization;

import io.github.bananapuncher714.nbteditor.NBTEditor;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemLore;
import net.kyori.adventure.text.Component;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Build immutable viewer appearances on the entity owner. Packet threads only read
 * snapshots and copy protocol items; shared inventories remain authoritative. */
public final class KeyLocalization {
    private record Appearance(Component name,List<Component> lore){}
    private static final Map<UUID,Map<String,Appearance>> APPEARANCES=new ConcurrentHashMap<>();
    private KeyLocalization(){}
    public static boolean isKey(ItemStack item){return item!=null&&!item.getType().isAir()&&NBTEditor.contains(item,NBTEditor.CUSTOM_DATA,"keyType");}
    public static ItemStack render(Player viewer,ItemStack item){
        if(!isKey(item))return item;
        String id=NBTEditor.getString(item,NBTEditor.CUSTOM_DATA,"keyType");
        var type=Main.get().getCubeletTypesHandler().getTypeBydId(id);if(type==null)return item;
        return type.localizeKey(viewer,item);
    }
    public static void forget(UUID id){APPEARANCES.remove(id);}
    public static void clear(){APPEARANCES.clear();}
    public static void refresh(Player player){
        if(!Bukkit.isOwnedByCurrentRegion(player))throw new IllegalStateException("Key refresh requires player owner");
        var map=new HashMap<String,Appearance>();
        for(var type:Main.get().getCubeletTypesHandler().getTypes().values()){
            var key=type.getKey();if(key==null)continue;
            var meta=type.localizeKey(player,key).getItemMeta();if(meta==null)continue;
            var lore=meta.lore();map.put(type.getId(),new Appearance(meta.displayName(),lore==null?null:List.copyOf(lore)));
        }
        var previous=APPEARANCES.put(player.getUniqueId(),Map.copyOf(map));
        if(!map.equals(previous))player.updateInventory();
    }
    public static com.github.retrooper.packetevents.protocol.item.ItemStack packet(UUID viewer,com.github.retrooper.packetevents.protocol.item.ItemStack original){
        if(original==null||original.isEmpty())return original;
        var map=APPEARANCES.get(viewer);if(map==null)return original;
        String id=original.getComponent(ComponentTypes.CUSTOM_DATA).map(nbt->nbt.getStringTagValueOrNull("keyType")).orElse(null);
        if(id==null)return original;
        var appearance=map.get(id);if(appearance==null)return original;
        var copy=original.copy();
        if(appearance.name()==null)copy.unsetComponent(ComponentTypes.CUSTOM_NAME);else copy.setComponent(ComponentTypes.CUSTOM_NAME,appearance.name());
        if(appearance.lore()==null)copy.unsetComponent(ComponentTypes.LORE);else copy.setComponent(ComponentTypes.LORE,new ItemLore(appearance.lore()));
        return copy;
    }
}
