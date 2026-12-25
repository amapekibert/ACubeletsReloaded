package me.davidml16.acubelets.animations;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.*;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** One timeline per machine, immutable scene snapshots per viewer. No animation
 * frame waits for ownership of a neighboring region or teleports a real entity. */
public final class AnimationMotion {
    private static final boolean FOLIA=detectFolia();
    private static final ThreadLocal<Scope> ACTIVE=new ThreadLocal<>();
    private AnimationMotion(){}
    private static boolean detectFolia(){try{Class.forName("io.papermc.paper.threadedregions.RegionizedServer");return true;}catch(ClassNotFoundException ignored){return false;}}
    public static boolean isFolia(){return FOLIA;}
    public static Scope current(){return ACTIVE.get();}
    public static void move(VisualActor actor,Location position){if(actor!=null)actor.move(position);}
    public static Location location(VisualActor actor){return actor.getLocation();}
    public static void remove(VisualActor actor){if(actor!=null)actor.remove();}
    public static final class Scope {
        private final Main main;
        private final Location anchor;
        private final Runnable failure;
        private final Set<VisualActor> actors=new LinkedHashSet<>();
        private final List<AnimationFrameTask> tasks=new ArrayList<>();
        private final Map<Player,Viewer> viewers=new ConcurrentHashMap<>();
        private volatile List<VisualActor.Snapshot> scene=List.of();
        private long frameNumber;
        private volatile boolean closed,paused;
        public Scope(Main main,Location anchor,Runnable failure){this.main=main;this.anchor=anchor.clone();this.failure=failure;}
        public boolean isClosed(){return closed;}
        public Location anchor(){return anchor.clone();}
        synchronized void add(VisualActor actor){if(closed)throw new IllegalStateException("Closed animation");actors.add(actor);}
        synchronized void remove(VisualActor actor){actors.remove(actor);main.getAnimationHandler().getEntities().remove(actor);}
        public synchronized ScheduledTask schedule(Plugin plugin,Runnable action,long delay,long period){var task=new AnimationFrameTask(plugin,action,frameNumber+Math.max(1,delay),period);if(closed||paused)task.cancel();else tasks.add(task);return task;}
        public synchronized boolean frame(Runnable action){
            if(closed||paused)return false;
            if(!Bukkit.isOwnedByCurrentRegion(anchor))throw new IllegalStateException("Wrong animation owner");
            Scope previous=ACTIVE.get();ACTIVE.set(this);
            try{
                frameNumber++;
                for(var actor:actors)actor.advance();
                for(var task:List.copyOf(tasks)){if(closed||paused)break;task.tick(frameNumber);if(task.terminal())tasks.remove(task);}
                if(!closed&&!paused)action.run();
                if(!closed)publish();
                return true;
            }catch(RuntimeException error){main.getLogger().warning("Animation frame failed: "+error);failure.run();return false;}
            finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}
        }
        private void publish(){scene=actors.stream().filter(VisualActor::isValid).map(VisualActor::snapshot).toList();
            var online=Set.copyOf(Bukkit.getOnlinePlayers());
            viewers.keySet().removeIf(p->!online.contains(p));
            for(Player player:online)viewers.computeIfAbsent(player,Viewer::new).request();
        }
        public synchronized void pauseTasks(){paused=true;for(var task:tasks)task.cancel();tasks.clear();}
        public synchronized void close(){
            if(closed)return;closed=true;pauseTasks();
            for(var actor:List.copyOf(actors))actor.remove();actors.clear();scene=List.of();
            for(var viewer:viewers.values())viewer.request();
        }
        private final class Viewer {
            private final Player player;
            private final AtomicBoolean queued=new AtomicBoolean();
            // Viewer-owned state. No access from the machine scheduler except requesting a refresh.
            private final Map<Integer,VisualActor.Snapshot> sent=new HashMap<>();
            private Viewer(Player p){player=p;}
            private void send(PacketWrapper<?> packet){PacketEvents.getAPI().getPlayerManager().sendPacket(player,packet);}
            private void request(){
                if(!queued.compareAndSet(false,true))return;
                if(!main.isEnabled()){
                    // Packet-only cleanup; never touch player/world state after disable.
                    try{clearSent();}catch(RuntimeException ignored){}finally{queued.set(false);viewers.remove(player,this);}return;
                }
                Runnable retired=()->{queued.set(false);viewers.remove(player,this);};
                try{
                    if(player.getScheduler().run(main,t->{
                        try{render();}catch(RuntimeException e){main.getLogger().warning("Animation viewer: "+e);try{clearSent();}catch(RuntimeException ignored){}}
                        finally{
                            queued.set(false);
                            // Recheck after releasing the queue flag: close() may have
                            // published an empty scene while the previous render was running.
                            if(closed){try{clearSent();}catch(RuntimeException ignored){}finally{viewers.remove(player,this);}}
                        }
                    },retired)==null)retired.run();
                }catch(RuntimeException error){retired.run();}
            }
            private Vector3d vector(Location l){return new Vector3d(l.getX(),l.getY(),l.getZ());}
            private synchronized void clearSent(){
                try{if(!sent.isEmpty())send(new WrapperPlayServerDestroyEntities(sent.keySet().stream().mapToInt(Integer::intValue).toArray()));}finally{sent.clear();}
            }
            private synchronized void render(){
                if(!player.isOnline()){sent.clear();return;}
                var frame=scene;
                if(!player.getWorld().equals(anchor.getWorld())||player.getLocation().distanceSquared(anchor)>64*64)frame=List.of();
                var current=new LinkedHashMap<Integer,VisualActor.Snapshot>();for(var actor:frame)current.put(actor.id(),actor);
                int[] removed=sent.keySet().stream().filter(id->!current.containsKey(id)).mapToInt(Integer::intValue).toArray();
                if(removed.length>0){send(new WrapperPlayServerDestroyEntities(removed));for(int id:removed)sent.remove(id);}
                for(var actor:current.values()){
                    var old=sent.get(actor.id());var l=actor.position();
                    if(old==null){
                        var type=Objects.requireNonNull(EntityTypes.getByName(actor.type().getKey().toString()),"Unknown visual entity type "+actor.type());
                        send(new WrapperPlayServerSpawnEntity(actor.id(),Optional.of(actor.uuid()),type,vector(l),l.getPitch(),l.getYaw(),l.getYaw(),0,Optional.empty()));
                        // Track each successfully spawned actor immediately, even if
                        // a later metadata/equipment packet fails in this frame.
                        sent.put(actor.id(),actor);
                    }else if(!old.position().equals(l))send(new WrapperPlayServerEntityTeleport(actor.id(),vector(l),l.getYaw(),l.getPitch(),false));
                    if(old==null||!old.metadata().equals(actor.metadata())||actor.rewardName()!=null)send(new WrapperPlayServerEntityMetadata(actor.id(),actor.metadata(player)));
                    if(!actor.equipment().isEmpty()&&(old==null||!old.equipment().equals(actor.equipment())))send(new WrapperPlayServerEntityEquipment(actor.id(),actor.equipment()));
                    if(old!=null&&old.mainSwing()!=actor.mainSwing())send(new WrapperPlayServerEntityAnimation(actor.id(),WrapperPlayServerEntityAnimation.EntityAnimationType.SWING_MAIN_ARM));
                    if(old!=null&&old.offSwing()!=actor.offSwing())send(new WrapperPlayServerEntityAnimation(actor.id(),WrapperPlayServerEntityAnimation.EntityAnimationType.SWING_OFF_HAND));
                }
                // Mount only after both actors have been spawned on this connection.
                for(var actor:current.values()){var old=sent.get(actor.id());if((old==null&&actor.passenger()!=0)||(old!=null&&old.passenger()!=actor.passenger()))send(new WrapperPlayServerSetPassengers(actor.id(),actor.passenger()==0?new int[0]:new int[]{actor.passenger()}));}
                sent.clear();sent.putAll(current);if(closed)clearSent();
            }
        }
    }
}
