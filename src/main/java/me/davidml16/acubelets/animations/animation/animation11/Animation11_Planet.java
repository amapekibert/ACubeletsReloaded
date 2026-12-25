package me.davidml16.acubelets.animations.animation.animation11;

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

public class Animation11_Planet extends RegionRunnable {

	private final VisualActor armorStand;

	private final List<Location> locations;

	private int step;
	private final double rotSpeed;

	public Animation11_Planet(Main main, ItemStack planet, Location center, float radius, int points, boolean small, double rotSpeed, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.rotSpeed = rotSpeed;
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

		AnimationMotion.move(armorStand, locations.get(step));
		armorStand.setHeadPose(armorStand.getHeadPose().add(0, rotSpeed, 0));

		if (step % 3 == 0) UtilParticles.display(Particles.FIREWORKS_SPARK, AnimationMotion.location(armorStand).add(0, 1, 0), 1);

		this.step++;
		if (step >= locations.size()) step = 0;

	}
}
