package me.davidml16.acubelets.animations;

import me.davidml16.acubelets.utils.RegionTasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.api.CubeletEndEvent;
import me.davidml16.acubelets.api.CubeletOpenEvent;
import me.davidml16.acubelets.enums.CubeletBoxState;
import me.davidml16.acubelets.enums.Rotation;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.CubeletType;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.RepeatingTask;
import me.davidml16.acubelets.utils.Utils;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.Color;
import org.bukkit.Location;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Animation {

    private Main main;

    private AnimationSettings animationSettings;

    private CubeletMachine cubeletMachine;
    private CubeletType cubeletType;
    private Reward reward;

    private List<Color> colors;
    private Utils.ColorSet<Integer, Integer, Integer> colorRarity;

    private Location corner1, corner2, corner3, corner4;
    private Location boxLocation;

    private int animationTick;
    private int animationRevealTick;

    private ScheduledTask animationTask;
    private AnimationMotion.Scope motionScope;
    private boolean visualFailure;
    private Runnable openRefund;
    public void setOpenRefund(Runnable refund){this.openRefund=refund;}

    private boolean rewardRevealed;
    private final java.util.concurrent.atomic.AtomicBoolean stopped = new java.util.concurrent.atomic.AtomicBoolean();
    private boolean rewardRevealInHologram;

    private boolean showOutlineParticles, showFloorParticles, showAroundParticles;

    private RepeatingTask hologramAnimation;

    private Map<String, RegionRunnable> bukkitRunnables;
    private AnimationBlocks animationBlocks;

    public Animation(Main main, AnimationSettings animationSettings) {

        this.main = main;
        this.animationSettings = animationSettings;

        this.animationTick = 0;
        this.animationRevealTick = 0;

        this.rewardRevealed = false;
        this.rewardRevealInHologram = true;

        this.showOutlineParticles = true;
        this.showFloorParticles = true;
        this.showAroundParticles = false;

        this.bukkitRunnables = new java.util.concurrent.ConcurrentHashMap<>();

        this.colors = main.getFireworkUtil().getRandomColors();

    }

    public void setCubeletBox(CubeletMachine box) {

        this.cubeletMachine = box;

        this.boxLocation = cubeletMachine.getOriginalLocation().clone().add(0.5, 0, 0.5);

        this.corner1 = cubeletMachine.getOriginalLocation().clone().add(0.05, box.getPermanentBlockHeight() - 0.325, 0.05);
        this.corner2 = cubeletMachine.getOriginalLocation().clone().add(0.95, box.getPermanentBlockHeight() - 0.325, 0.05);
        this.corner3 = cubeletMachine.getOriginalLocation().clone().add(0.95, box.getPermanentBlockHeight() - 0.325, 0.95);
        this.corner4 = cubeletMachine.getOriginalLocation().clone().add(0.05, box.getPermanentBlockHeight() - 0.325, 0.95);

    }

    public void setCubeletType(CubeletType cubeletType) {

        this.cubeletType = cubeletType;

        setReward(main.getCubeletRewardHandler().processReward(cubeletType));

    }

    public void start() {

        this.cubeletMachine.setState(CubeletBoxState.ANIMATION);

        motionScope = new AnimationMotion.Scope(main, cubeletMachine.getOriginalLocation(), this::abortVisual);
        Runnable tick = () -> {

            onTick(animationTick);
            animationTick++;

            if(rewardRevealed) {

                if(animationRevealTick == 2) {

                    doRewardReveal();

                } else if(animationRevealTick == 42) {

                    doRewardDuplication();

                } else if (animationRevealTick > 2 && animationRevealTick < 142) {

                    doShowBoxParticles();

                } else if(animationRevealTick >= 142) {

                    stop();

                }

                animationRevealTick++;

            }

        };
        final boolean[] initialized={false};
        animationTask = RegionTasks.regionTimer(main,cubeletMachine.getOriginalLocation(),()->{
            if(!initialized[0]){motionScope.frame(()->{onStart();initialized[0]=true;});return;}
            motionScope.frame(tick);
        },1L,1L);

        Bukkit.getPluginManager().callEvent(new CubeletOpenEvent(cubeletMachine.getPlayerOpening(), cubeletType));

        main.getAnimationHandler().getTasks().add(this);


    }

    private void abortVisual(){
        if(!stopped.compareAndSet(false,true))return;
        visualFailure=true;
        if(animationTask!=null)animationTask.cancel();
        if(hologramAnimation!=null)hologramAnimation.cancel();
        main.getLogger().warning("Animation could not complete safely: "+openOperation);
        try{finish(false);}finally{if(openRefund!=null)openRefund.run();else if(openOperation!=null)main.getDatabaseHandler().refundOpen(openOperation);}
    }

    public void cancelFailedStart() {
        if (animationTask != null) animationTask.cancel();
        if (motionScope != null) motionScope.close();
        cancelRunnables();
        getMain().getAnimationHandler().getTasks().remove(this);
    }

    private java.util.UUID openOperation;
    public void setOpenOperation(java.util.UUID operation){openOperation=operation;}
    public void abortShutdown(){
        // stop() may already be waiting on the asynchronous delivery claim.
        // Closing packet scenes is still required in that state. SQL CAS only
        // restores RESERVED rows, never a reward whose delivery was claimed.
        stopped.set(true);
        if(animationTask!=null)animationTask.cancel();
        if(hologramAnimation!=null)hologramAnimation.cancel();
        cancelRunnables();
        if(animationBlocks!=null)animationBlocks.discard();
        if(motionScope!=null)motionScope.close();
        if(openOperation!=null)main.getDatabaseHandler().refundOpen(openOperation);
    }
    public void stop() {
        if (AnimationMotion.isFolia() && !Bukkit.isOwnedByCurrentRegion(cubeletMachine.getOriginalLocation())) {
            if (main.isEnabled()) RegionTasks.region(main, cubeletMachine.getOriginalLocation(), this::stop);
            return;
        }
        if (!stopped.compareAndSet(false, true)) return;

        if(hologramAnimation != null) hologramAnimation.cancel();

        if (animationTask != null) animationTask.cancel();
        cancelRunnables();
        if(motionScope!=null)motionScope.pauseTasks();
        if(openOperation!=null){
            main.getDatabaseHandler().claimOpen(openOperation,reward.getRewardUUID()).whenComplete((ok,error)->{
                if(!main.isEnabled())return;
                RegionTasks.region(main,cubeletMachine.getOriginalLocation(),()->{
                    if(error!=null||!Boolean.TRUE.equals(ok)){main.getLogger().severe("Opening claim failed: "+openOperation+" "+error);try{finish(false);}finally{if(openRefund!=null)openRefund.run();}}
                    else finish(true);
                });
            });return;
        }
        finish(true);
    }
    private void finish(boolean deliver){
        java.util.UUID openerId=cubeletMachine.getPlayerOpening()==null?null:cubeletMachine.getPlayerOpening().getUuid();
        try {
        if(deliver){
        Bukkit.getPluginManager().callEvent(new CubeletEndEvent(cubeletMachine.getPlayerOpening(), cubeletType, cubeletMachine.getLastReward(), cubeletMachine.getLastDuplicationPoints()));

        main.getCubeletRewardHandler().giveReward(cubeletMachine,cubeletType,reward,openOperation).whenComplete((ok,error)->{
            if(error!=null||!Boolean.TRUE.equals(ok)){
                if(openOperation!=null){main.getDatabaseHandler().refundOpen(openOperation).whenComplete((restored,refundError)->{
                    if(Boolean.TRUE.equals(restored)){
                        main.getCubeletOpenHandler().release(openerId);
                        Player online=Bukkit.getPlayer(openerId);if(online!=null)RegionTasks.entity(main,online,()->main.getCubeletOpenHandler().deliverKeyRefunds(online));
                    }else main.getDatabaseHandler().isSafelyPendingReward(openOperation).whenComplete((pending,checkError)->{
                        main.getCubeletOpenHandler().release(openerId);
                        if(Boolean.TRUE.equals(pending)&&checkError==null){
                            Player online=Bukkit.getPlayer(openerId);if(online!=null)main.getLanguageHandler().send(online,"Cubelet.RewardPending");
                        }else main.getLogger().severe("Reward delivery needs reconciliation: "+openOperation+" "+error+" "+refundError+" "+checkError);
                    });
                });return;}
                main.getLogger().severe("Reward delivery failed: "+error);
            }
            main.getCubeletOpenHandler().release(openerId);
        });
        }else if(openRefund==null)main.getCubeletOpenHandler().release(openerId);
        } catch(RuntimeException error){if(openRefund!=null)openRefund.run();else main.getCubeletOpenHandler().release(openerId);main.getLogger().severe("Opening delivery failed: "+openOperation+" "+error);}
        finally {
        try {
            cancelRunnables();
            if (!visualFailure) onStop();
        } finally {
            try { if (motionScope != null) motionScope.close(); } catch(RuntimeException cleanup){main.getLogger().warning("Motion cleanup: "+cleanup);}
            try { if(animationBlocks!=null){animationBlocks.cancel();animationBlocks.restore();} } catch(RuntimeException cleanup){main.getLogger().warning("Block cleanup: "+cleanup);} finally {animationBlocks=null;}
            cubeletMachine.resetLocation();
            cubeletMachine.setPlayerOpening(null);
            cubeletMachine.setLastReward(null);
            cubeletMachine.setLastDuplicationPoints(0);
            cubeletMachine.setState(CubeletBoxState.EMPTY);
            main.getAnimationHandler().getTasks().remove(this);
            if (main.isEnabled()) main.getHologramImplementation().reloadHologram(cubeletMachine);
        }
        }

    }

    public void doPreRewardReveal() {

        rewardRevealed = true;

        onPreRewardReveal();

    }

    public void doRewardReveal() {

        if(rewardRevealInHologram) main.getHologramImplementation().rewardHologram(cubeletMachine, reward);

        cubeletMachine.setState(CubeletBoxState.REWARD);

        onRewardReveal();

    }

    public void doRewardDuplication() {

        if(!main.isSetting("Rewards.Duplication.Enabled"))
            return;

        onRewardDuplication();

        hologramAnimation = main.getCubeletRewardHandler().duplicationTask(cubeletMachine, reward);

    }

    public void doShowBoxParticles() {

        if(showOutlineParticles && animationSettings.isOutlineParticles()) {
            UtilParticles.drawParticleLine(corner1, corner2, Particles.REDSTONE, 10, colorRarity.getRed(), colorRarity.getGreen(), colorRarity.getBlue());
            UtilParticles.drawParticleLine(corner2, corner3, Particles.REDSTONE, 10, colorRarity.getRed(), colorRarity.getGreen(), colorRarity.getBlue());
            UtilParticles.drawParticleLine(corner3, corner4, Particles.REDSTONE, 10, colorRarity.getRed(), colorRarity.getGreen(), colorRarity.getBlue());
            UtilParticles.drawParticleLine(corner1, corner4, Particles.REDSTONE, 10, colorRarity.getRed(), colorRarity.getGreen(), colorRarity.getBlue());
        }

        if(showFloorParticles && animationSettings.isFloorParticles())
            UtilParticles.display(Particles.FLAME, 1f, 0f, 1f, boxLocation, 2);

        if(showAroundParticles && animationSettings.isAroundParticles())
            UtilParticles.display(Particles.FLAME, 0.45f, 0.25f, 0.45f, boxLocation, 10);

    }

    public abstract void onTick(int time);

    public abstract void onStart();

    public abstract void onStop();

    public abstract void onPreRewardReveal();

    public abstract void onRewardReveal();

    public abstract void onRewardDuplication();

    public ScheduledTask getAnimationTask() { return animationTask; }

    public Main getMain() {
        return main;
    }

    public void setMain(Main main) {
        this.main = main;
    }

    public AnimationSettings getAnimationSettings() {
        return animationSettings;
    }

    public void setAnimationSettings(AnimationSettings animationSettings) {
        this.animationSettings = animationSettings;
    }

    public boolean isRewardRevealInHologram() {
        return rewardRevealInHologram;
    }

    public void setRewardRevealInHologram(boolean rewardRevealInHologram) {
        this.rewardRevealInHologram = rewardRevealInHologram;
    }

    public CubeletMachine getCubeletBox() {
        return cubeletMachine;
    }

    public CubeletType getCubeletType() {
        return cubeletType;
    }

    public Reward getReward() {
        return reward;
    }

    public void setReward(Reward reward) {

        this.reward = reward;

        this.cubeletMachine.setLastReward(reward);

        String dpr = reward.getRarity().getDuplicatePointsRange();

        int randomPoints;

        if(!dpr.contains("-") && StringUtils.isNumeric(dpr)) {

            randomPoints = Integer.parseInt(dpr);

        } else {

            int num1 = Integer.parseInt(dpr.split("-")[0]);
            int num2 = Integer.parseInt(dpr.split("-")[1]);

            if(num1 < 1) num1 = 1;
            if(num2 < 1) num2 = 1;

            if(num1 != num2) {

                int min = Math.min(num1, num2);
                int max = Math.max(num1, num2);

                randomPoints = ThreadLocalRandom.current().nextInt(min, max);

            } else {

                randomPoints = num1;

            }

        }

        this.cubeletMachine.setLastDuplicationPoints(randomPoints);

        setColorRarity(Utils.getRGBbyColor(Utils.getColorByText(reward.getRarity().getName())));

    }

    public List<Color> getColors() {
        return colors;
    }

    public void setColors(List<Color> colors) {
        this.colors = colors;
    }

    public Utils.ColorSet<Integer, Integer, Integer> getColorRarity() {
        return colorRarity;
    }

    public void setColorRarity(Utils.ColorSet<Integer, Integer, Integer> colorRarity) {
        this.colorRarity = colorRarity;
    }

    public Location getCorner1() {
        return corner1;
    }

    public void setCorner1(Location corner1) {
        this.corner1 = corner1;
    }

    public Location getCorner2() {
        return corner2;
    }

    public void setCorner2(Location corner2) {
        this.corner2 = corner2;
    }

    public Location getCorner3() {
        return corner3;
    }

    public void setCorner3(Location corner3) {
        this.corner3 = corner3;
    }

    public Location getCorner4() {
        return corner4;
    }

    public void setCorner4(Location corner4) {
        this.corner4 = corner4;
    }

    public Location getBoxLocation() {
        return boxLocation;
    }

    public void setBoxLocation(Location boxLocation) {
        this.boxLocation = boxLocation;
    }

    public int getAnimationTick() {
        return animationTick;
    }

    public void setAnimationTick(int animationTick) {
        this.animationTick = animationTick;
    }

    public RepeatingTask getHologramAnimation() {
        return hologramAnimation;
    }

    public void setHologramAnimation(RepeatingTask hologramAnimation) {
        this.hologramAnimation = hologramAnimation;
    }

    public int getAnimationRevealTick() {
        return animationRevealTick;
    }

    public void setAnimationRevealTick(int animationRevealTick) {
        this.animationRevealTick = animationRevealTick;
    }

    public boolean isRewardRevealed() {
        return rewardRevealed;
    }

    public void setRewardRevealed(boolean rewardRevealed) {
        this.rewardRevealed = rewardRevealed;
    }

    public boolean isShowOutlineParticles() {
        return showOutlineParticles;
    }

    public void setShowOutlineParticles(boolean showOutlineParticles) {
        this.showOutlineParticles = showOutlineParticles;
    }

    public boolean isShowFloorParticles() {
        return showFloorParticles;
    }

    public void setShowFloorParticles(boolean showFloorParticles) {
        this.showFloorParticles = showFloorParticles;
    }

    public boolean isShowAroundParticles() {
        return showAroundParticles;
    }

    public void setShowAroundParticles(boolean showAroundParticles) {
        this.showAroundParticles = showAroundParticles;
    }

    public void addRunnable(String key, RegionRunnable bukkitRunnable) {
        this.bukkitRunnables.put(key, bukkitRunnable);
    }

    public RegionRunnable getRunnable(String key) {
        return this.bukkitRunnables.get(key);
    }

    public void startRunnable(String key, long delay, long period) {

        if(!bukkitRunnables.containsKey(key))
            return;

        RegionRunnable bukkitRunnable = bukkitRunnables.get(key);

        bukkitRunnable.runTaskTimer(main, cubeletMachine.getOriginalLocation(), delay, period);

    }

    public void cancelRunnable(String key) {

        if(!bukkitRunnables.containsKey(key))
            return;

        RegionRunnable bukkitRunnable = bukkitRunnables.get(key);

        try {
            bukkitRunnable.cancel();
        } catch(IllegalStateException | NullPointerException ignored) {}

    }

    public void cancelRunnables() {

        for(RegionRunnable bukkitRunnable : bukkitRunnables.values()) {

            try {
                bukkitRunnable.cancel();
            } catch(IllegalStateException | NullPointerException ignored) {}

        }

    }

    public void setAnimationBlocks(AnimationBlocks animationBlocks) {
        this.animationBlocks = animationBlocks;
    }

    public AnimationBlocks getAnimationBlocks() {
        return animationBlocks;
    }

    public void startAnimationBlocks(long delay) {

        if(!animationSettings.isChangeBlocks())
            return;

        if(animationBlocks == null)
            return;

        animationBlocks.runTaskTimer(main, cubeletMachine.getOriginalLocation(), delay, 1L);

    }

    public void stopAnimationBlocks() {

        if(!animationSettings.isChangeBlocks())
            return;

        if(animationBlocks == null)
            return;

        animationBlocks.cancel();
        animationBlocks.restore();
        animationBlocks=null;

    }

    public Location getLocationRotation(double y) {

        switch (cubeletMachine.getRotation()) {

            case SOUTH:

                Location s = cubeletMachine.getLocation().clone().add(0.5, y, -0.5);
                s.setYaw(Rotation.SOUTH.value);
                return s;

            case NORTH:

                Location n = cubeletMachine.getLocation().clone().add(0.5, y, 1.5);
                n.setYaw(Rotation.NORTH.value);
                return n;

            case EAST:

                Location e = cubeletMachine.getLocation().clone().add(-0.5, y, 0.5);
                e.setYaw(Rotation.EAST.value);
                return e;

            case WEST:

                Location w = cubeletMachine.getLocation().clone().add(1.5, y, 0.5);
                w.setYaw(Rotation.WEST.value);
                return w;

        }

        return null;

    }

    public Rotation getRotation(boolean opposite) {
        if(getCubeletBox().getRotation() == Rotation.NORTH)
            return opposite ? Rotation.SOUTH : Rotation.NORTH;
        else if(getCubeletBox().getRotation() == Rotation.SOUTH)
            return opposite ? Rotation.NORTH : Rotation.SOUTH;
        else if(getCubeletBox().getRotation() == Rotation.EAST)
            return opposite ? Rotation.WEST : Rotation.EAST;
        else if(getCubeletBox().getRotation() == Rotation.WEST)
            return opposite ? Rotation.EAST : Rotation.WEST;
        return null;
    }

}
