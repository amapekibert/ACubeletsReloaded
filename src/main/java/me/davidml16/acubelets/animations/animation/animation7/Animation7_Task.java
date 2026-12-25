package me.davidml16.acubelets.animations.animation.animation7;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.ASSpawner;
import me.davidml16.acubelets.animations.Animation;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.utils.ItemBuilder;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.SkullUtils;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class Animation7_Task extends Animation {

	private final Set<Animation7_Pumpkin> pumpkins = new HashSet<>();
	private final Set<VisualActor> ghosts = new HashSet<>();
	private VisualActor armorStand;
	private Location armorStandLocation;
	private double rotSpeed = 0.1;

	public Animation7_Task(Main main, AnimationSettings animationSettings) {
		super(main, animationSettings);
	}

	@Override
	public void onTick(int time) {

		if (time == 35) {

			Animation7_Pumpkin pumpkin = new Animation7_Pumpkin(getMain(), getBoxLocation().clone()
					.add(2, 0, 2), getCubeletBox().getPlayerOpening().getUuid());
			pumpkin.runTaskTimer(getMain(), getCubeletBox().getOriginalLocation(), 0L, 1L);
			pumpkins.add(pumpkin);

		} else if (time == 45) {

			Animation7_Pumpkin pumpkin = new Animation7_Pumpkin(getMain(), getBoxLocation().clone()
					.add(-2, 0, 2), getCubeletBox().getPlayerOpening().getUuid());
			pumpkin.runTaskTimer(getMain(), getCubeletBox().getOriginalLocation(), 0L, 1L);
			pumpkins.add(pumpkin);

		} else if (time == 55) {

			Animation7_Pumpkin pumpkin = new Animation7_Pumpkin(getMain(), getBoxLocation().clone()
					.add(-2, 0, -2), getCubeletBox().getPlayerOpening().getUuid());
			pumpkin.runTaskTimer(getMain(), getCubeletBox().getOriginalLocation(), 0L, 1L);
			pumpkins.add(pumpkin);

		} else if (time == 65) {

			Animation7_Pumpkin pumpkin = new Animation7_Pumpkin(getMain(), getBoxLocation().clone()
					.add(2, 0, -2), getCubeletBox().getPlayerOpening().getUuid());
			pumpkin.runTaskTimer(getMain(), getCubeletBox().getOriginalLocation(), 0L, 1L);
			pumpkins.add(pumpkin);

		} else if (time == 75) {

			startRunnable("music", 0L, 4L);

			armorStand = ASSpawner.spawn(getMain(), getCubeletBox(), getCubeletType(), false);
			armorStandLocation = AnimationMotion.location(armorStand);
			getMain().getAnimationHandler().getEntities().add(armorStand);

			me.davidml16.acubelets.utils.RegionEffects.lightning(getCubeletBox().getLocation().clone().add(0.5, 1, 0.5));
			Sounds.playSound(armorStandLocation, Sounds.MySound.GHAST_SCREAM2, 1F, 1F);

		} else if (time > 75 && time < 175) {

			if (armorStand != null) {

				if (time <= 125) armorStandLocation.add(0, 0.02, 0);

				AnimationMotion.move(armorStand, armorStandLocation);
				armorStand.setHeadPose(armorStand.getHeadPose().add(0, rotSpeed, 0));
				rotSpeed += 0.0030;

			}

			for (VisualActor entity : ghosts) {
				if (entity.getType() == org.bukkit.entity.EntityType.BAT)
					UtilParticles.display(Particles.CLOUD, 0.05f, 0.05f, 0.05f, entity.getLocation().add(0, 1.5, 0), 1);
			}

		}

		ItemStack chestplate = new ItemBuilder(XMaterial.LEATHER_CHESTPLATE.parseItem()).setLeatherArmorColor(Color.WHITE)
				.toItemStack();

		if (time == 75) spawnGhost(chestplate);
		if (time == 78) spawnGhost(chestplate);
		if (time == 81) spawnGhost(chestplate);
		if (time == 84) spawnGhost(chestplate);
		if (time == 87) spawnGhost(chestplate);

		if (time == 115) removeRandomGhost();
		if (time == 125) removeRandomGhost();
		if (time == 135) removeRandomGhost();
		if (time == 145) removeRandomGhost();
		if (time == 155) removeRandomGhost();
		if (time == 165) removeRandomGhost();

		if (time == 173) {

			doPreRewardReveal();

		}

	}

	@Override
	public void onStart() {

		setAnimationBlocks(new Animation7_Blocks(getCubeletBox().getLocation()));
		startAnimationBlocks(0L);

		addRunnable("music", new Animation7_Music(getCubeletBox().getLocation()));

		setColors(Arrays.asList(Color.ORANGE, Color.BLACK));

	}

	@Override
	public void onStop() {

		cancelRunnables();

		try {
			for (Animation7_Pumpkin pumpkin : pumpkins) {
				pumpkin.cancel();
				if (getMain().getAnimationHandler().getEntities().contains(pumpkin.getArmorStand())) {
					VisualActor pumpkinArmorStand = pumpkin.getArmorStand();
					if (pumpkinArmorStand != null) AnimationMotion.remove(pumpkinArmorStand);
					getMain().getAnimationHandler().getEntities().remove(pumpkinArmorStand);
				}
			}
		} catch (IllegalStateException | NullPointerException ignored) {
		}

		try {
			for (VisualActor entity : ghosts) {
				if (entity != null) AnimationMotion.remove(entity);
				getMain().getAnimationHandler().getEntities().remove(entity);
			}
		} catch (IllegalStateException | NullPointerException ignored) {
		}

		stopAnimationBlocks();

		if (getMain().getAnimationHandler().getEntities().contains(armorStand)) {
			if (armorStand != null) AnimationMotion.remove(armorStand);
			getMain().getAnimationHandler().getEntities().remove(armorStand);
		}

	}

	@Override
	public void onPreRewardReveal() {

		getMain().getFireworkUtil()
				.spawn(getCubeletBox().getLocation()
						.clone()
						.add(0.5, 1.50, 0.5), FireworkEffect.Type.BALL_LARGE, getColors().get(0), getColors().get(1));

		for (VisualActor entity : ghosts) {
			if (entity != null) AnimationMotion.remove(entity);
			getMain().getAnimationHandler().getEntities().remove(entity);
		}

	}

	@Override
	public void onRewardReveal() {

		cancelRunnable("music");

		AnimationMotion.remove(armorStand);
		armorStand = null;

	}

	@Override
	public void onRewardDuplication() {
	}

	public void removeRandomGhost() {

		for (VisualActor bat : ghosts) {

			if (bat.getType() == org.bukkit.entity.EntityType.BAT) {

				VisualActor passenger = bat.getPassenger();

				UtilParticles.display(Particles.SNOW_SHOVEL, bat.getLocation(), 5);

				if (passenger != null) AnimationMotion.remove(passenger);
				getMain().getAnimationHandler().getEntities().remove(passenger);
				ghosts.remove(passenger);

				if (bat != null) AnimationMotion.remove(bat);
				getMain().getAnimationHandler().getEntities().remove(bat);
				ghosts.remove(bat);

				break;

			}

		}

	}

	public void spawnGhost(ItemStack chestplate) {

		VisualActor bat = VisualActor.spawn(getCubeletBox().getLocation().clone().add(0.5, 1, 0.5), org.bukkit.entity.EntityType.BAT);
		VisualActor ghost = VisualActor.spawn(bat.getLocation(), org.bukkit.entity.EntityType.ARMOR_STAND);
		ghost.setSmall(true);
		ghost.setGravity(false);
		ghost.setVisible(false);
		ghost.setHelmet(SkullUtils.itemFromBase64("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjhkMjE4MzY0MDIxOGFiMzMwYWM1NmQyYWFiN2UyOWE5NzkwYTU0NWY2OTE2MTllMzg1NzhlYTRhNjlhZTBiNiJ9fX0"));
		ghost.setChestplate(chestplate);
		ghost.setItemInHand(new ItemStack(XMaterial.GOLDEN_HOE.parseItem()));

		bat.setPassenger(ghost);
		bat.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 160, 1));

		bat.setSilent(true);

		Sounds.playSound(bat.getLocation(), Sounds.MySound.BAT_TAKEOFF, 1F, 1F);

		ghosts.add(bat);
		ghosts.add(ghost);

	}

}
