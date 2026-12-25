package me.davidml16.acubelets.animations.animation.animation6;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Rabbit;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import me.davidml16.acubelets.utils.RegionRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class Animation6_Rabbit extends RegionRunnable {

	private final Location spawnLoc;
	private final float yaw;
	private final VisualActor rabbit;

	private int tick;

	public Animation6_Rabbit(Main main, Location spawnLoc, float yaw) {
		this.spawnLoc = spawnLoc;
		this.yaw = yaw;
		this.tick = 0;

		this.spawnLoc.setYaw(this.yaw);

		rabbit = VisualActor.spawn(this.spawnLoc, EntityType.RABBIT);

		(rabbit).setRabbitType(Rabbit.Type.values()[new Random().nextInt(Rabbit.Type.values().length - 1)]);

		rabbit.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 99999, 10, true, false));

		rabbit.setSilent(true);

		AnimationMotion.move(rabbit, this.spawnLoc);

		UtilParticles.display(Particles.FIREWORKS_SPARK, 0.35, 0.1, 0.35, spawnLoc, 10);

		main.getAnimationHandler().getEntities().add(rabbit);

		Sounds.playSound(spawnLoc, Sounds.MySound.LAVA_POP, 1F, 1);
	}

	public VisualActor getEntity() {
		return rabbit;
	}

	public void run() {
		if (tick == 0) {
			rabbit.setVelocity(new Vector(0, 0.35, 0));
			tick = 15;
		} else tick--;

		Location loc = AnimationMotion.location(rabbit);
		loc.setX(spawnLoc.getX());
		loc.setZ(spawnLoc.getZ());
		loc.setYaw(yaw);
		AnimationMotion.move(rabbit, loc);
	}
}
