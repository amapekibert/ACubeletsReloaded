package me.davidml16.acubelets.animations.animation.animation17;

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

public class Animation17_Snowball extends RegionRunnable {

	private final VisualActor armorStand;

	private final List<Location> locations;

	private int step;

	private double yDif;

	public Animation17_Snowball(Main main, Location center, float radius, int points, boolean small, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;
		this.yDif = 0.0;

		VisualActor armorStand = VisualActor.spawn(locations.get(step), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStand.setSilent(true);
		armorStand.setVisible(false);
		armorStand.setHelmet(SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWRmZDc3MjRjNjlhMDI0ZGNmYzYwYjE2ZTAwMzM0YWI1NzM4ZjRhOTJiYWZiOGZiYzc2Y2YxNTMyMmVhMDI5MyJ9fX0="));
		armorStand.setGravity(false);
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
		Location loc2 = loc.clone().add(0, yDif, 0);

		if (step + 1 >= locations.size())
			loc2.setDirection(locations.get(0).clone().add(0, yDif, 0).toVector().subtract(loc2.toVector()));
		else loc2.setDirection(locations.get(step + 1).clone().add(0, yDif, 0).toVector().subtract(loc2.toVector()));

		AnimationMotion.move(armorStand, loc2);

		UtilParticles.display(Particles.FIREWORKS_SPARK, AnimationMotion.location(armorStand)
				.add(AnimationMotion.location(armorStand).getDirection().normalize().multiply(-1).multiply(1))
				.add(0, 1, 0), 3);

		this.step++;
		if (step >= locations.size()) step = 0;

		if (yDif < 4) yDif += 0.095;

	}
}
