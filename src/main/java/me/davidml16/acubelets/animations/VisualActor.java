package me.davidml16.acubelets.animations;

import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.util.Vector3f;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.localization.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Rabbit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Animation-only model; it never creates, moves or reads a Bukkit entity. All
 * mutation is on the machine's frame clock, and rendering consumes snapshots. */
public final class VisualActor {
    private static final AtomicInteger IDS = new AtomicInteger(-10_000_000);
    private final int id = IDS.getAndDecrement();
    private final UUID uuid=UUID.randomUUID();
    private final AnimationMotion.Scope scope;
    private final EntityType type;
    private final Location origin;
    private Location position;
    private boolean valid=true, invisible, small, marker, basePlate=true, silent=true, gravity, nameVisible, baby, laser, onGround;
    private boolean arms;
    private EulerAngle head=EulerAngle.ZERO,rightArm=new EulerAngle(Math.toRadians(-15),0,Math.toRadians(10));
    private Vector velocity=new Vector();
    private int age, rabbitType, color, blockState, mainSwing, offSwing;
    private VisualActor target, passenger, vehicle;
    private Reward rewardName;
    private final EnumMap<EquipmentSlot,ItemStack> equipment=new EnumMap<>(EquipmentSlot.class);
    private List<Equipment> equipmentSnapshot=List.of();
    private boolean equipmentDirty;
    private final Map<String,MetadataValue> metadata=new HashMap<>();

    private VisualActor(AnimationMotion.Scope scope,Location location,EntityType type){
        this.scope=scope;this.position=location.clone();this.origin=location.clone();this.type=type;
        this.gravity=type==EntityType.RABBIT||type==EntityType.ARMOR_STAND;
    }
    public static VisualActor spawn(Location location,EntityType type){
        var scope=Objects.requireNonNull(AnimationMotion.current(),"Animation actor outside frame");
        var actor=new VisualActor(scope,location,type);scope.add(actor);return actor;
    }
    public static VisualActor spawnBlock(Location loc,BlockData data){var actor=spawn(loc,EntityType.BLOCK_DISPLAY);actor.blockState=SpigotConversionUtil.fromBukkitBlockData(data).getGlobalId();return actor;}
    public EntityType getType(){return type;}
    public World getWorld(){return position.getWorld();}
    public Location getLocation(){return position.clone();}
    public Location getEyeLocation(){return position.clone().add(0,small?.85:1.7,0);}
    public boolean isValid(){return valid;}
    public boolean isOnGround(){return onGround;}
    public VisualActor getPassenger(){return passenger;}
    public void setPassenger(VisualActor child){if(passenger!=null)passenger.vehicle=null;passenger=child;if(child!=null)child.vehicle=this;}
    public void setTarget(VisualActor actor){target=actor;}
    public void setLaser(boolean value){laser=value;}
    public void setBaby(){baby=true;}
    public void setBaby(boolean value){baby=value;}
    public void setRabbitType(Rabbit.Type value){rabbitType=switch(value.name()){case "BROWN"->0;case "WHITE"->1;case "BLACK"->2;case "BLACK_AND_WHITE"->3;case "GOLD"->4;case "SALT_AND_PEPPER"->5;case "THE_KILLER_BUNNY"->99;default->0;};}
    public void setColor(DyeColor value){color=value.getWoolData()&15;}
    public void setCarriedBlock(BlockData value){blockState=value.getMaterial().isAir()?0:SpigotConversionUtil.fromBukkitBlockData(value).getGlobalId();}
    public void setGravity(boolean value){gravity=value;}
    public void setVelocity(Vector value){velocity=value.clone();onGround=false;}
    public void setVisible(boolean value){invisible=!value;}
    public void setSmall(boolean value){small=value;}
    public void setMarker(boolean value){marker=value;}
    public void setBasePlate(boolean value){basePlate=value;}
    public void setSilent(boolean value){silent=value;}
    public void setCustomNameVisible(boolean value){nameVisible=value;}
    public void setRewardName(Reward value){rewardName=value;}
    public EulerAngle getHeadPose(){return head;}
    public void setHeadPose(EulerAngle value){head=value;}
    public void setRightArmPose(EulerAngle value){rightArm=value;arms=true;}
    private void equip(EquipmentSlot slot,ItemStack value){equipment.put(slot,value==null?new ItemStack(Material.AIR):value.clone());equipmentDirty=true;}
    public void setHelmet(ItemStack value){equip(EquipmentSlot.HELMET,value);}
    public void setChestplate(ItemStack value){equip(EquipmentSlot.CHEST_PLATE,value);}
    public void setItemInHand(ItemStack value){equip(EquipmentSlot.MAIN_HAND,value);arms=true;}
    public void setMetadata(String key,MetadataValue value){metadata.put(key,value);}
    public List<MetadataValue> getMetadata(String key){var value=metadata.get(key);return value==null?List.of():List.of(value);}
    public void addPotionEffect(PotionEffect value){if(value.getType().equals(PotionEffectType.INVISIBILITY))invisible=true;}
    public void swingMainHand(){mainSwing++;}
    public void swingOffHand(){offSwing++;}
    void move(Location value){if(valid)position=value.clone();}
    void remove(){if(!valid)return;valid=false;if(vehicle!=null)vehicle.passenger=null;if(passenger!=null)passenger.vehicle=null;scope.remove(this);}
    /** Simulated motion for the few legacy effects that used server physics. */
    void advance(){
        age++;
        if(vehicle!=null){position=vehicle.position.clone();return;}
        if(type==EntityType.BAT){double angle=age*.14+(id%17);position=origin.clone().add(Math.sin(angle)*1.4,.35+Math.sin(angle*.7)*.45,Math.cos(angle)*1.4);position.setYaw((float)Math.toDegrees(-angle));return;}
        if(gravity){velocity.setY((velocity.getY()-.08)*.98);}
        if(velocity.lengthSquared()>1e-10){position.add(velocity);if(gravity&&position.getY()<=origin.getY()){position.setY(origin.getY());velocity.setY(0);onGround=true;}if(gravity)velocity.multiply(.91);}
    }
    private static Vector3f rotation(EulerAngle a){return new Vector3f((float)Math.toDegrees(a.getX()),(float)Math.toDegrees(a.getY()),(float)Math.toDegrees(a.getZ()));}
    record Snapshot(int id,UUID uuid,EntityType type,Location position,List<EntityData<?>> metadata,List<Equipment> equipment,Reward rewardName,boolean nameVisible,int passenger,int mainSwing,int offSwing) {
        List<EntityData<?>> metadata(Player viewer){
            var result=new ArrayList<EntityData<?>>(metadata);
            if(rewardName!=null){Component text=Text.component(viewer,rewardName.getName(viewer));result.add(new EntityData<>(2,EntityDataTypes.OPTIONAL_ADV_COMPONENT,Optional.of(text)));}
            return result;
        }
    }
    Snapshot snapshot(){
        List<EntityData<?>> data=new ArrayList<>();
        data.add(new EntityData<>(0,EntityDataTypes.BYTE,(byte)(invisible?0x20:0)));
        data.add(new EntityData<>(3,EntityDataTypes.BOOLEAN,nameVisible));
        data.add(new EntityData<>(4,EntityDataTypes.BOOLEAN,silent));
        // Client physics is always disabled: the animation clock is authoritative.
        data.add(new EntityData<>(5,EntityDataTypes.BOOLEAN,true));
        if(type==EntityType.ARMOR_STAND){
            data.add(new EntityData<>(15,EntityDataTypes.BYTE,(byte)((small?1:0)|(arms?4:0)|(!basePlate?8:0)|(marker?16:0))));
            data.add(new EntityData<>(16,EntityDataTypes.ROTATION,rotation(head)));
            data.add(new EntityData<>(19,EntityDataTypes.ROTATION,rotation(rightArm)));
        }else if(type==EntityType.BLOCK_DISPLAY){data.add(new EntityData<>(23,EntityDataTypes.BLOCK_STATE,blockState));}
        else if(type==EntityType.SHEEP){data.add(new EntityData<>(16,EntityDataTypes.BOOLEAN,baby));data.add(new EntityData<>(17,EntityDataTypes.BYTE,(byte)color));}
        else if(type==EntityType.RABBIT){data.add(new EntityData<>(16,EntityDataTypes.BOOLEAN,baby));data.add(new EntityData<>(17,EntityDataTypes.INT,rabbitType));}
        else if(type==EntityType.GUARDIAN){data.add(new EntityData<>(16,EntityDataTypes.BOOLEAN,laser));data.add(new EntityData<>(17,EntityDataTypes.INT,laser&&target!=null&&target.valid?target.id:0));}
        else if(type==EntityType.ENDERMAN){data.add(new EntityData<>(16,EntityDataTypes.OPTIONAL_BLOCK_STATE,blockState));}
        else if(type==EntityType.ZOMBIFIED_PIGLIN){data.add(new EntityData<>(16,EntityDataTypes.BOOLEAN,baby));}
        else if(type==EntityType.BAT){data.add(new EntityData<>(16,EntityDataTypes.BYTE,(byte)0));}
        if(equipmentDirty){List<Equipment> items=new ArrayList<>();equipment.forEach((slot,item)->items.add(new Equipment(slot,SpigotConversionUtil.fromBukkitItemStack(item))));equipmentSnapshot=List.copyOf(items);equipmentDirty=false;}
        return new Snapshot(id,uuid,type,position.clone(),List.copyOf(data),equipmentSnapshot,rewardName,nameVisible,passenger==null||!passenger.valid?0:passenger.id,mainSwing,offSwing);
    }
}
