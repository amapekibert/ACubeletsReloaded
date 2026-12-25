package me.davidml16.acubelets.animations.animation.animation13;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Version;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class Animation13_Gwen extends RegionRunnable {

	private final VisualActor entity;

	private final List<Location> locations;

	private final VisualActor target;

	private int step;

	public Animation13_Gwen(Main main, VisualActor target, Location center, float radius, int points, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;
		this.target = target;

		Location location = locations.get(step);
		location.setDirection(target.getLocation().clone().toVector().subtract(location.toVector()));

		VisualActor guardian = VisualActor.spawn(location, EntityType.GUARDIAN);
		guardian.setTarget(target);

		guardian.setSilent(true);
		guardian.setGravity(false);
		guardian.setVelocity(new Vector(0, 0, 0));
		guardian.setCustomNameVisible(false);

		AnimationMotion.move(guardian, location);
		main.getAnimationHandler().getEntities().add(guardian);

		Sounds.playSound(AnimationMotion.location(guardian), Sounds.MySound.ORB_PICKUP, 0.5F, 3);

		this.entity = guardian;
	}

	public VisualActor getEntity() {
		return entity;
	}

	public int getStep() {
		return step;
	}

	public void setStep(int step) {
		this.step = step;
	}

	public void run() {

		Location location = locations.get(step);

		entity.setTarget(null);
		entity.setTarget(target);

		if (Version.atLeast(Version.V.v1_18)) {
			entity.setLaser(true);
		}

		entity.setVelocity(new Vector(0, 0, 0));
		location.setDirection(target.getLocation().clone().toVector().subtract(location.toVector()));
		AnimationMotion.move(entity, locations.get(step));

		if (step % 3 == 0) UtilParticles.display(Particles.DRIP_WATER, AnimationMotion.location(entity).add(0, 1, 0), 10);

		this.step++;
		if (step >= locations.size()) step = 0;

	}
}
