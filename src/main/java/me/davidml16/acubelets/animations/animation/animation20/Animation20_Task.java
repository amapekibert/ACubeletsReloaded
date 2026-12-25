package me.davidml16.acubelets.animations.animation.animation20;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.animations.AnimationMotion;
import com.cryptomorin.xseries.XMaterial;
import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.Animation;
import me.davidml16.acubelets.animations.AnimationSettings;
import me.davidml16.acubelets.animations.FakeBlock;
import me.davidml16.acubelets.utils.LocationUtils;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class Animation20_Task extends Animation {

	private Location rotationLocation;
	private VisualActor enderman;
	public Animation20_Task(Main main, AnimationSettings animationSettings) {
		super(main, animationSettings);
	}

	@Override
	public void onTick(int time) {

		if (time == 50) {

			enderman = VisualActor.spawn(rotationLocation, EntityType.ENDERMAN);

			UtilParticles.display(Particles.FIREWORKS_SPARK, 0.35, 0.1, 0.35, AnimationMotion.location(enderman), 10);

			Sounds.playSound(getCubeletBox().getLocation(), Sounds.MySound.ENDERMAN_TELEPORT, 0.5F, 2F);

			(enderman).setCarriedBlock(Bukkit.createBlockData(XMaterial.CHEST.parseMaterial()));

			enderman.setSilent(true);

		}

		if (time > 50 && time < 90) {

			if (enderman != null) AnimationMotion.move(enderman, rotationLocation);

		}

		if (time == 70) {

			if (enderman != null)
				(enderman).setCarriedBlock(Bukkit.createBlockData(XMaterial.AIR.parseMaterial()));

			Location eye = getBoxLocation().clone().add(0.0D, 0.4D, 0.0D);
			for (Location location2 : LocationUtils.getCircle(getBoxLocation().clone().add(0, 0.75, 0), 0.25D, 50)) {
				Vector direction = location2.toVector()
						.subtract(getBoxLocation().clone().add(0, 0.75, 0).toVector())
						.normalize();
				UtilParticles.display(Particles.CLOUD, direction, eye, 0.3F);
			}

			placeOrientedChest(getBoxLocation());
			Sounds.playSound(getCubeletBox().getLocation(), Sounds.MySound.CHICKEN_EGG_POP, 0.5F, 0F);

		}

		if (time == 90) {

			if (enderman != null) {

				UtilParticles.display(Particles.FIREWORKS_SPARK, 0.35, 0.1, 0.35, AnimationMotion.location(enderman), 10);
				AnimationMotion.remove(enderman);

			}

			Sounds.playSound(getCubeletBox().getLocation(), Sounds.MySound.ENDERMAN_TELEPORT, 0.5F, 2F);

		}


		if (time == 120) {

			setChestOpened(getBoxLocation(), true);
			Sounds.playSound(getCubeletBox().getLocation(), Sounds.MySound.CHEST_OPEN, 0.5F, 1F);

		} else if (time == 123) {

			doPreRewardReveal();

		}

	}

	@Override
	public void onStart() {

		rotationLocation = getLocationRotation(0);

		setAnimationBlocks(new Animation20_Blocks(getCubeletBox().getLocation()));
		startAnimationBlocks(6L);

		setColors(Arrays.asList(Color.BLACK, Color.PURPLE));

	}

	@Override
	public void onStop() {

		stopAnimationBlocks();

	}

	@Override
	public void onPreRewardReveal() {

		getMain().getFireworkUtil()
				.spawn(getCubeletBox().getLocation()
						.clone()
						.add(0.5, 0.35, 0.5), FireworkEffect.Type.BALL_LARGE, getColors().get(0), getColors().get(1));

	}

	@Override
	public void onRewardReveal() {

	}

	@Override
	public void onRewardDuplication() {
	}

	public void placeOrientedChest(Location loc) {

		BlockFace blockFace = switch (getCubeletBox().getRotation()) {
            case SOUTH -> BlockFace.SOUTH;
            case EAST -> BlockFace.EAST;
            case WEST -> BlockFace.WEST;
            default -> BlockFace.NORTH;
        };

        getAnimationBlocks().setStepFakeBlocks(1, new FakeBlock[]{ new FakeBlock(loc, XMaterial.CHEST, blockFace) });

	}

	public void setChestOpened(Location location, boolean opened) {
        Location loc=location.clone();
        int chestId=com.github.retrooper.packetevents.protocol.world.states.type.StateTypes.CHEST.getMapped().getId(com.github.retrooper.packetevents.PacketEvents.getAPI().getServerManager().getVersion().toClientVersion());
        for(Player player:org.bukkit.Bukkit.getOnlinePlayers()){
            player.getScheduler().run(getMain(),task->{
                if(!player.getWorld().equals(loc.getWorld())||player.getLocation().distanceSquared(loc)>=4096)return;
                var packet=new com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerBlockAction(new com.github.retrooper.packetevents.util.Vector3i(loc.getBlockX(),loc.getBlockY(),loc.getBlockZ()),1,opened?1:0,chestId);
                com.github.retrooper.packetevents.PacketEvents.getAPI().getPlayerManager().sendPacket(player,packet);
            },null);
        }
    }
}
