package me.davidml16.acubelets.animations;

import me.davidml16.acubelets.utils.RegionTasks;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.Cuboid;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.*;

public abstract class AnimationBlocks extends RegionRunnable {

    private Set<Location> blockStates;
    private Location[] locations;

    private Map<Integer, FakeBlock[]> fakeBlocks;

    private Location boxLocation;

    private int step;
    private volatile boolean restored;
    private record BlockKey(UUID world,int x,int y,int z){
        static BlockKey of(Location l){return new BlockKey(l.getWorld().getUID(),l.getBlockX(),l.getBlockY(),l.getBlockZ());}
    }
    // Per-viewer overlay ownership prevents an old scene's delayed restore from
    // overwriting another animation at the same coordinates. Only the viewer's
    // entity owner sends blocks or changes that viewer's entries.
    private static final Map<UUID,java.util.concurrent.ConcurrentMap<BlockKey,AnimationBlocks>> overlays=new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<BlockKey,Location> shown=new HashMap<>();
    public static void forgetViewer(UUID id){overlays.remove(id);}
    public static void clearOverlays(){overlays.clear();}

    public AnimationBlocks(Location boxLocation) {

        this.boxLocation = boxLocation;

        this.step = 1;

        this.blockStates = new HashSet<>();

        for(int x=-2;x<=2;x++)for(int y=-1;y<=3;y++)for(int z=-2;z<=2;z++)
            blockStates.add(boxLocation.clone().add(x,y,z));

        this.fakeBlocks = new HashMap<>();

        this.locations = new Location[] {

                this.boxLocation.clone().add(0, -1, 0), // 0 - CENTER

                this.boxLocation.clone().add(1, -1, 0), // 1 - LEFT CROSS
                this.boxLocation.clone().add(-1, -1, 0), // 2 - RIGHT CROSS
                this.boxLocation.clone().add(0, -1, 1), // 3 - UP CROSS
                this.boxLocation.clone().add(0, -1, -1), // 4 - DOWN CROSS

                this.boxLocation.clone().add(1, -1, 1), // 5 - UP LEFT BOX CORNER
                this.boxLocation.clone().add(1, -1, -1), // 6 - UP RIGHT BOX CORNER
                this.boxLocation.clone().add(-1, -1, 1), // 7 - DOWN LEFT BOX CORNER
                this.boxLocation.clone().add(-1, -1, -1), // 8 - DOWN LEFT BOX CORNER

                this.boxLocation.clone().add(2, -1, 0), // 9 - LEFT STAIR
                this.boxLocation.clone().add(-2, -1, 0), // 10 - RIGHT STAIR
                this.boxLocation.clone().add(0, -1, 2), // 11 - UP STAIR
                this.boxLocation.clone().add(0, -1,-2), // 12 - DOWN STAIR

                this.boxLocation.clone().add(2, -1, 1), // 13 - LEFT UP SLAB
                this.boxLocation.clone().add(2, -1, -1), // 14 - LEFT DOWN SLAB
                this.boxLocation.clone().add(-2, -1, 1), // 15 - RIGHT UP SLAB
                this.boxLocation.clone().add(-2, -1, -1), // 16 - RIGHT DOWN SLAB
                this.boxLocation.clone().add(1, -1, 2), // 17 - UP LEFT SLAB
                this.boxLocation.clone().add(-1, -1, 2), // 18 - UP RIGHT SLAB
                this.boxLocation.clone().add(1, -1, -2), // 19 - DOWN LEFT SLAB
                this.boxLocation.clone().add(-1, -1, -2), // 20 - DOWN RIGHT SLAB

                this.boxLocation.clone().add(2, -1, 2), // 21 - UP LEFT CORNER LEVEL 0
                this.boxLocation.clone().add(2, -1, -2), // 22 - UP RIGHT CORNER LEVEL 0
                this.boxLocation.clone().add(-2, -1, 2), // 23 - DOWN LEFT CORNER LEVEL 0
                this.boxLocation.clone().add(-2, -1, -2), // 24 - DOWN RIGHT CORNER LEVEL 0

                this.boxLocation.clone().add(2, 0, 2), // 25 - UP LEFT CORNER LEVEL 1
                this.boxLocation.clone().add(2, 0, -2), // 26 - UP RIGHT CORNER LEVEL 1
                this.boxLocation.clone().add(-2, 0, 2), // 27 - DOWN LEFT CORNER LEVEL 1
                this.boxLocation.clone().add(-2, 0, -2), // 28 - DOWN RIGHT CORNER LEVEL 1

                this.boxLocation.clone().add(2, 1, 2), // 29 - UP LEFT CORNER LEVEL 2
                this.boxLocation.clone().add(2, 1, -2), // 30 - UP RIGHT CORNER LEVEL 2
                this.boxLocation.clone().add(-2, 1, 2), // 31 - DOWN LEFT CORNER LEVEL 2
                this.boxLocation.clone().add(-2, 1, -2) // 32 - DOWN RIGHT CORNER LEVEL 2

        };

    }

    @Override
    public void run() {

        if(restored)return;
        int actualStep = step / 6;

        FakeBlock[] fakeBlocks = getStepFakeBlocks(actualStep);

        if(fakeBlocks.length == 0) {
            step++;
            return;
        }

        for(Player player : Bukkit.getOnlinePlayers()) {

            RegionTasks.entity(Main.get(), player, () -> {
                if (restored || !player.getWorld().equals(fakeBlocks[0].getLocation().getWorld())) return;
                for (FakeBlock fakeBlock : fakeBlocks) sendBlock(player, fakeBlock);
            });

        }

        step++;

    }

    public void addBlockState(BlockState blockState) {

        blockStates.add(blockState.getLocation());

    }

    public Location getLocation(int index) {

        if(index<0 || locations.length <= index)
            return null;

        return locations[index];

    }

    public Map<Integer, FakeBlock[]> getFakeBlocks() {
        return fakeBlocks;
    }

    public void setFakeBlocks(Map<Integer, FakeBlock[]> fakeBlocks) {
        this.fakeBlocks = fakeBlocks;
    }

    public FakeBlock[] getStepFakeBlocks(int step) {

        List<FakeBlock> list = new ArrayList<>();

        if(step > fakeBlocks.keySet().size())
            step = fakeBlocks.keySet().size() + 1;

        for(int i = 1; i <= step; i++) {

            if (!fakeBlocks.containsKey(i))
                continue;

            list.addAll(Arrays.asList(fakeBlocks.get(i)));

        }

        FakeBlock[] fakeBlocks = new FakeBlock[list.size()];
        list.toArray(fakeBlocks);

        return fakeBlocks;

    }

    public void setStepFakeBlocks(int step, FakeBlock[] fakeBlocks) {

        this.fakeBlocks.put(step, fakeBlocks);

    }

    public void restore() {
        final Map<BlockKey,Location> positions;
        synchronized(this){if(restored)return;restored=true;positions=Map.copyOf(shown);shown.clear();}
        for(var entry:positions.entrySet()){
            var key=entry.getKey();var location=entry.getValue();
            RegionTasks.region(Main.get(),location,()->{
                // Reading real block data is restricted to its region. Never
                // load an unrelated chunk just to restore a client decoration.
                BlockData data=location.getWorld().isChunkLoaded(location.getBlockX()>>4,location.getBlockZ()>>4)?location.getBlock().getBlockData().clone():null;
                for(Player player:Bukkit.getOnlinePlayers())RegionTasks.entity(Main.get(),player,()->{
                    var owned=overlays.get(player.getUniqueId());
                    if(owned==null||!owned.remove(key,this))return;
                    if(data!=null&&player.getWorld().equals(location.getWorld()))player.sendBlockChange(location,data);
                });
            });
        }
    }
    /** Shutdown: no live world reads or new scheduler tasks. Fake blocks are
     * client-only and are discarded when the player receives its next chunk. */
    public synchronized void discard(){restored=true;shown.clear();cancel();}

    public void sendBlock(Player player, FakeBlock fakeBlock) {

        if(fakeBlock.getLocation() == null || restored)return;
        Location location=fakeBlock.getLocation().clone();
        BlockKey key=BlockKey.of(location);
        BlockData blockData = Bukkit.createBlockData(fakeBlock.getXMaterial().parseMaterial());

        if(fakeBlock.hasBlockFace())
            ((Directional) blockData).setFacing(fakeBlock.getBlockFace());

        synchronized(this){
            if(restored)return;
            shown.putIfAbsent(key,location);
            overlays.computeIfAbsent(player.getUniqueId(),id->new java.util.concurrent.ConcurrentHashMap<>()).put(key,this);
        }
        player.sendBlockChange(location, blockData);

    }



}
