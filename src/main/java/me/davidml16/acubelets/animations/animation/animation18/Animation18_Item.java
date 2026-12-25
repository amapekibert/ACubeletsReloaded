package me.davidml16.acubelets.animations.animation.animation18;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.objects.rewards.Reward;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.Sounds;
import me.davidml16.acubelets.utils.Utils;
import org.bukkit.Location;
import org.bukkit.metadata.FixedMetadataValue;
import me.davidml16.acubelets.utils.RegionRunnable;
import org.bukkit.util.EulerAngle;

import java.util.List;

public class Animation18_Item extends RegionRunnable {

	private final VisualActor armorStandItem;
	private final VisualActor armorStandName;

	private final Location center;
	private final Reward reward;

	private int step = 0;
	private int circleStep = 0;
	private double circleSize = 0.0D;

	public Animation18_Item(Main main, Reward reward, Location center) {
		this.center = center;
		this.reward = reward;

		VisualActor armorStandItem = VisualActor.spawn(center, org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStandItem.setSilent(true);
		armorStandItem.setVisible(false);
		armorStandItem.setGravity(false);
		armorStandItem.setItemInHand(reward.getIcon());
		armorStandItem.setRightArmPose(new EulerAngle(Math.toRadians(-95f), Math.toRadians(-90f), Math.toRadians(80f)));
		armorStandItem.setSmall(false);
		armorStandItem.setMarker(false);

		armorStandItem.setCustomNameVisible(false);

		AnimationMotion.move(armorStandItem, center);
		main.getAnimationHandler().getEntities().add(armorStandItem);

		VisualActor armorStandName = VisualActor.spawn(center.clone().add(0, 0.45, 0), org.bukkit.entity.EntityType.ARMOR_STAND);
		armorStandName.setSilent(true);
		armorStandName.setVisible(false);
		armorStandName.setGravity(false);
		armorStandName.setHelmet(null);
		armorStandName.setSmall(true);
		armorStandName.setMarker(false);

		me.davidml16.acubelets.localization.AnimationNames.show(main,armorStandName,reward);

		AnimationMotion.move(armorStandName, center.clone().add(0, 0.45, 0));
		main.getAnimationHandler().getEntities().add(armorStandName);

		Sounds.playSound(AnimationMotion.location(armorStandItem), Sounds.MySound.ORB_PICKUP, 0.5F, 3);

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

	public int getStep() {
		return step;
	}

	public void setStep(int step) {
		this.step = step;
	}

	public void run() {

		if (step <= 20) {
			this.circleSize += 0.125D;
		}

		List<Location> teleportLocs = LocationUtils.getCircle(center.clone(), circleSize, 73);
		Location teleportLoc = teleportLocs.get(circleStep).clone();

		if (circleStep + 1 >= teleportLocs.size())
			teleportLoc.setDirection(teleportLocs.get(0).clone().toVector().subtract(teleportLoc.toVector()));
		else teleportLoc.setDirection(teleportLocs.get(circleStep + 1)
				.clone()
				.toVector()
				.subtract(teleportLoc.toVector()));

		AnimationMotion.move(armorStandItem, teleportLoc);
		AnimationMotion.move(armorStandName, teleportLoc.clone().add(0, 0.45, 0));

		this.circleStep++;
		if (circleStep >= teleportLocs.size()) circleStep = 0;

		this.step++;

	}

}
