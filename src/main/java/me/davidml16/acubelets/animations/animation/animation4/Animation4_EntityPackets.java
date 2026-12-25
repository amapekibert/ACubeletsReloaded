package me.davidml16.acubelets.animations.animation.animation4;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import me.davidml16.acubelets.utils.RegionRunnable;

import java.util.Random;

public class Animation4_EntityPackets extends RegionRunnable {

	private final VisualActor entity;
	private final VisualActor armorStand;
	private final CubeletMachine box;

	private final Random random;

	public Animation4_EntityPackets(VisualActor entity, VisualActor armorStand, CubeletMachine box) {
		this.entity = entity;
		this.armorStand = armorStand;
		this.random = new Random();
		this.box = box;
	}

	public void run() {

		entity.swingMainHand();
		entity.swingOffHand();

		Sounds.playSound(this.entity.getLocation(), Sounds.MySound.DIG_STONE, 0.5F, 1F);
		Location l = AnimationMotion.location(armorStand);
		l.setYaw(box.getRotation().value + random.nextInt(15 + 15) - 15);
		AnimationMotion.move(armorStand, l);
	}

}
