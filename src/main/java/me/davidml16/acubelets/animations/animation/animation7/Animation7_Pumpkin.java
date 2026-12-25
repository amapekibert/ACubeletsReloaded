package me.davidml16.acubelets.animations.animation.animation7;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.UUID;

public class Animation7_Pumpkin extends RegionRunnable {

	private final Location spawnLoc;
	private final VisualActor armorStand;
	private final UUID playerUUID;
    private final Main main;
    private final java.util.concurrent.atomic.AtomicReference<Location> targetLocation = new java.util.concurrent.atomic.AtomicReference<>();
    private final java.util.concurrent.atomic.AtomicBoolean sampling = new java.util.concurrent.atomic.AtomicBoolean();

    private void sampleTarget() {
        Player player=Bukkit.getPlayer(playerUUID);
        if(player==null){targetLocation.set(null);return;}
        if(!sampling.compareAndSet(false,true))return;
        Runnable sample=()->{try{targetLocation.set(player.getLocation().clone());}finally{sampling.set(false);}};
        Runnable retired=()->{targetLocation.set(null);sampling.set(false);};
        if(Bukkit.isOwnedByCurrentRegion(player))sample.run();
        else try{if(player.getScheduler().run(main,t->sample.run(),retired)==null)retired.run();}catch(RuntimeException ex){retired.run();}
    }

	public Animation7_Pumpkin(Main main, Location spawnLoc, UUID playerUUID) {
		this.spawnLoc = spawnLoc;
		this.playerUUID = playerUUID;
        this.main=main;

		sampleTarget();
        Location target=targetLocation.get();
        if(target!=null&&target.getWorld().equals(spawnLoc.getWorld()))spawnLoc.setDirection(target.clone().subtract(spawnLoc).toVector());
		spawnLoc.add(0, -0.87, 0);

		VisualActor armorStand = VisualActor.spawn(spawnLoc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(XMaterial.CARVED_PUMPKIN.parseItem());
		armorStand.setSmall(false);
		armorStand.setBasePlate(false);

		armorStand.setCustomNameVisible(false);

		UtilParticles.display(Particles.EXPLOSION_LARGE, spawnLoc.clone().add(0, 0.5, 0), 2);
		Sounds.playSound(spawnLoc, Sounds.MySound.EXPLODE, 0.5F, 1f);

		main.getAnimationHandler().getEntities().add(armorStand);

		this.armorStand = armorStand;
	}

	public VisualActor getArmorStand() {
		return armorStand;
	}

	public void run() {
		sampleTarget();
        Location target=targetLocation.get();
        if (target != null && target.getWorld().equals(spawnLoc.getWorld())) {
            spawnLoc.setDirection(target.clone().subtract(AnimationMotion.location(armorStand)).toVector());
			AnimationMotion.move(armorStand, spawnLoc);
		}
	}
}
