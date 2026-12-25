package me.davidml16.acubelets.animations.animation.animation23;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.List;

public class Animation23_Item {

	private final VisualActor armorStand;

	private final Reward reward;

	private boolean active;
	private int speedRate;
	private int circleStep;

	private final List<Location> locations;

	public Animation23_Item(Main main, Reward reward, Location center, List<Location> locations, int initialStep, boolean headChecker) {
		this.reward = reward;
		this.active = false;
		this.circleStep = initialStep;
		this.locations = locations;
		this.speedRate = 0;

		VisualActor armorStandItem = VisualActor.spawn(locations.get(initialStep), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStandItem.setSilent(true);
		armorStandItem.setVisible(false);
		armorStandItem.setGravity(false);
		armorStandItem.setHelmet(headChecker ? XMaterial.RED_CONCRETE.parseItem() : XMaterial.BLACK_CONCRETE.parseItem());
		armorStandItem.setSmall(false);
		armorStandItem.setMarker(false);

		armorStandItem.setCustomNameVisible(false);

		main.getAnimationHandler().getEntities().add(armorStandItem);

		Sounds.playSound(armorStandItem.getLocation(), Sounds.MySound.CHICKEN_EGG_POP, 0.5F, 3);

		this.armorStand = armorStandItem;
	}

	public VisualActor getArmorStand() {
		return armorStand;
	}

	public Reward getReward() {
		return reward;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public int getSpeedRate() {
		return speedRate;
	}

	public void setSpeedRate(int speedRate) {
		this.speedRate = speedRate;
	}

	public void Tick() {
		AnimationMotion.move(armorStand, locations.get(circleStep));

		if (!active) return;
		if (speedRate <= 0) return;

		UtilParticles.display(Particles.CLOUD, AnimationMotion.location(armorStand).add(0, 1.70, 0), 1);

		this.circleStep += speedRate;
		if (circleStep >= locations.size()) {
			circleStep = circleStep - locations.size();
		}
	}

}
