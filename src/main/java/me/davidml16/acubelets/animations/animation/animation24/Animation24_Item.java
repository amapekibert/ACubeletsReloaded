package me.davidml16.acubelets.animations.animation.animation24;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.List;

public class Animation24_Item {

	private final VisualActor armorStandItem;
	private final VisualActor armorStandName;

	private final Reward reward;

	private boolean active;
	private int speedRate;
	private int circleStep;

	private final List<Location> locations;

	public Animation24_Item(Main main, Reward reward, Location center, List<Location> locations, int initialStep) {
		this.reward = reward;
		this.active = false;
		this.circleStep = initialStep;
		this.locations = locations;
		this.speedRate = 0;

		Location targetLocation = locations.get(initialStep);

		VisualActor armorStandItem = VisualActor.spawn(locations.get(initialStep), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStandItem.setSilent(true);
		armorStandItem.setVisible(false);
		armorStandItem.setGravity(false);
		armorStandItem.setHelmet(reward.getIcon());
		armorStandItem.setSmall(true);
		armorStandItem.setMarker(false);

		armorStandItem.setCustomNameVisible(false);

		main.getAnimationHandler().getEntities().add(armorStandItem);

		VisualActor armorStandName = VisualActor.spawn(targetLocation.clone().add(0, 0.35, 0), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStandName.setSilent(true);
		armorStandName.setVisible(false);
		armorStandName.setGravity(false);
		armorStandName.setHelmet(null);
		armorStandName.setSmall(true);
		armorStandName.setMarker(false);

		me.davidml16.acubelets.localization.AnimationNames.show(main,armorStandName,reward);

		AnimationMotion.move(armorStandName, center.clone().add(0, 0.45, 0));
		main.getAnimationHandler().getEntities().add(armorStandName);

		Sounds.playSound(AnimationMotion.location(armorStandItem), Sounds.MySound.PISTON_EXTEND, 0.5F, 3);

		this.armorStandItem = armorStandItem;
		this.armorStandName = armorStandName;
	}

	public VisualActor getArmorStandItem() {
		return armorStandItem;
	}

	public VisualActor getArmorStandName() {
		return armorStandName;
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
		Location targetLocation = locations.get(circleStep);

		AnimationMotion.move(armorStandItem, targetLocation);
		AnimationMotion.move(armorStandName, targetLocation.clone().add(0, 0.35, 0));

		if (!active) return;
		if (speedRate <= 0) return;

		this.circleStep += speedRate;
		if (circleStep >= locations.size()) {
			circleStep = circleStep - locations.size();
		}
	}

}
