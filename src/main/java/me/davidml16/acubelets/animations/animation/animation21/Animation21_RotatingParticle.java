package me.davidml16.acubelets.animations.animation.animation21;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.animations.AnimationMotion;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.awt.*;
import java.util.List;

public class Animation21_RotatingParticle extends RegionRunnable {

	private final VisualActor armorStand;

	private List<Location> locations;

	private int step;

	private double yDif;

	private final boolean isWhite;

	private final Location center;
	private double radius;
	private final int points;

	public Animation21_RotatingParticle(Main main, Location center, double radius, int points, boolean small, int step, boolean isWhite) {
		this.locations = LocationUtils.getCircle(center, radius, points);
		this.step = step;
		this.yDif = 0.0;
		this.isWhite = isWhite;

		this.center = center;
		this.radius = radius;
		this.points = points;

		VisualActor armorStand = VisualActor.spawn(locations.get(step), org.bukkit.entity.EntityType.ARMOR_STAND);
		if (isWhite) armorStand.setHelmet(XMaterial.WHITE_CONCRETE.parseItem());
		else armorStand.setHelmet(XMaterial.BLACK_CONCRETE.parseItem());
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

		Location loc = locations.get(step);
		Location loc2 = loc.clone().add(0, yDif, 0);

		if (step + 1 >= locations.size())
			loc2.setDirection(locations.get(0).clone().add(0, yDif, 0).toVector().subtract(loc2.toVector()));
		else loc2.setDirection(locations.get(step + 1).clone().add(0, yDif, 0).toVector().subtract(loc2.toVector()));

		AnimationMotion.move(armorStand, loc2);

		if (isWhite) UtilParticles.display(Particles.REDSTONE, 255,255,255, AnimationMotion.location(armorStand)
				.add(AnimationMotion.location(armorStand).getDirection().normalize().multiply(-1).multiply(1))
				.add(0, 1, 0), 3);
		else UtilParticles.display(Particles.REDSTONE, 0,0,0, AnimationMotion.location(armorStand)
				.add(AnimationMotion.location(armorStand).getDirection().normalize().multiply(-1).multiply(1))
				.add(0, 1, 0), 3);

		this.step++;
		if (step >= locations.size()) step = 0;

		if (yDif < 4) yDif += 0.095;

		if (radius < 2.25) {
			radius += 0.05;
			locations = LocationUtils.getCircle(center, radius, points);
		}

	}
}
