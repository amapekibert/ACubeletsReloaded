package me.davidml16.acubelets.animations.animation.animation12;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.List;

public class Animation12_Orbit extends RegionRunnable {

	private final VisualActor armorStand;

	private final List<Location> locations;

	private int step;

	public Animation12_Orbit(Main main, Location center, float radius, int points, boolean small, int step) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;

		VisualActor armorStand = VisualActor.spawn(locations.get(step), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStand.setSilent(true);
		armorStand.setVisible(false);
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

		AnimationMotion.move(armorStand, locations.get(step));

		if (step % 3 == 0) UtilParticles.display(Particles.SPELL_WITCH, AnimationMotion.location(armorStand).add(0, 1, 0), 10);

		this.step++;
		if (step >= locations.size()) step = 0;

	}
}
