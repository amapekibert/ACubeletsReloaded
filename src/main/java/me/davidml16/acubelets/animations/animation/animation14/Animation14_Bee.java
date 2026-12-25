package me.davidml16.acubelets.animations.animation.animation14;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.List;

public class Animation14_Bee extends RegionRunnable {

	private final VisualActor armorStand;

	private final List<Location> locations;

	private int step;

	public Animation14_Bee(Main main, ItemStack planet, Location center, float radius, int points, boolean small, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;

		VisualActor armorStand = VisualActor.spawn(locations.get(step), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStand.setSilent(true);
		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(planet);
		armorStand.setSmall(small);
		armorStand.setMarker(false);

		armorStand.setCustomNameVisible(false);

		AnimationMotion.move(armorStand, locations.get(step));

		main.getAnimationHandler().getEntities().add(armorStand);
		Sounds.playSound(AnimationMotion.location(armorStand), Sounds.MySound.ORB_PICKUP, 0.5F, 3);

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

		AnimationMotion.move(armorStand, loc);

		if (step % 3 == 0) UtilParticles.display(Particles.FIREWORKS_SPARK, AnimationMotion.location(armorStand).add(0, 1, 0), 1);

		this.step++;
		if (step >= locations.size()) step = 0;

	}
}
