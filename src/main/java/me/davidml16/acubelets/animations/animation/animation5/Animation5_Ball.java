package me.davidml16.acubelets.animations.animation.animation5;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.ASSpawner;
import me.davidml16.acubelets.utils.SkullUtils;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;
import org.bukkit.util.Vector;

@Slf4j
public class Animation5_Ball extends RegionRunnable {

	private final Location spawnLoc;
	@Getter
    private final VisualActor armorStand;

	public Animation5_Ball(Main main, Location spawnLoc) {
		this.spawnLoc = spawnLoc;

		if (spawnLoc == null || spawnLoc.getWorld() == null) {
			log.warn("Spawn location is null or world is null. Cannot spawn the ball.");
			this.armorStand = null;
			return;
		}

		VisualActor armorStand = VisualActor.spawn(spawnLoc.clone().add(0, -1.5, 0), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStand.setSilent(true);
		armorStand.setVisible(false);
		armorStand.setGravity(true);
		armorStand.setHelmet(SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWE1YWIwNWVhMjU0YzMyZTNjNDhmM2ZkY2Y5ZmQ5ZDc3ZDNjYmEwNGU2YjVlYzJlNjhiM2NiZGNmYWMzZmQifX19"));
		armorStand.setSmall(false);
		armorStand.setBasePlate(false);

		armorStand.setCustomNameVisible(false);

		

		AnimationMotion.move(armorStand, spawnLoc.clone().add(0, -2.5, 0));

		main.getAnimationHandler().getEntities().add(armorStand);

		Sounds.playSound(spawnLoc, Sounds.MySound.CHICKEN_EGG_POP, 1F, 0);

		this.armorStand = armorStand;
	}

    public void run() {
		armorStand.setHeadPose(armorStand.getHeadPose().add(0, 0.05, 0.15));

		if (armorStand.isOnGround() || AnimationMotion.location(armorStand).getY() <= (spawnLoc.getY() - 1.25)) {
			armorStand.setVelocity(new Vector(0, 0.5, 0));
			 Sounds.playSound(AnimationMotion.location(armorStand), Sounds.MySound.CHICKEN_EGG_POP, 0.5F, 1.5F);
		}
	}
}
