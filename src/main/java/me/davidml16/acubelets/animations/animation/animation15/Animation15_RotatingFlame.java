package me.davidml16.acubelets.animations.animation.animation15;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.SkullUtils;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.List;

public class Animation15_RotatingFlame extends RegionRunnable {

	private final VisualActor armorStand;

	private final List<Location> locations;

	private int step;

	public Animation15_RotatingFlame(Main main, Location center, float radius, int points, boolean small, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;

		VisualActor armorStand = VisualActor.spawn(locations.get(step), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStand.setSilent(true);
		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjI2YmRlNDUwNDljN2I3ZDM0NjA1ZDgwNmEwNjgyOWI2Zjk1NWI4NTZhNTk5MWZkMzNlN2VhYmNlNDRjMDgzNCJ9fX0="));
		armorStand.setSmall(small);
		armorStand.setMarker(false);

		armorStand.setCustomNameVisible(false);

		AnimationMotion.move(armorStand, locations.get(step));

		main.getAnimationHandler().getEntities().add(armorStand);

		this.armorStand = armorStand;
	}

	public VisualActor getArmorStand() {
		return armorStand;
	}

	public int getStep() {
		return step;
	}

	public void setStep(int step) {
		this.step = step;
	}

	public void run() {

		Location loc = locations.get(step);
		if (step + 1 >= locations.size())
			loc.setDirection(locations.get(0).clone().toVector().subtract(loc.toVector()));
		else loc.setDirection(locations.get(step + 1).clone().toVector().subtract(loc.toVector()));

		UtilParticles.display(Particles.FLAME, AnimationMotion.location(armorStand).add(0, 1, 0), 1);

		AnimationMotion.move(armorStand, loc);

		this.step++;
		if (step >= locations.size()) step = 0;

	}
}
