package me.davidml16.acubelets.animations;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.enums.Rotation;
import me.davidml16.acubelets.objects.CubeletMachine;
import me.davidml16.acubelets.objects.CubeletType;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

public class ASSpawner {

	public static VisualActor spawn(Main main, CubeletMachine box, CubeletType type, boolean opposite) {
		Location loc = box.getLocation().clone().add(0.5, -0.35, 0.5);
		loc.setYaw(getRotation(box, opposite).value);

		VisualActor armorStand = VisualActor.spawn(loc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(type.getIcon());
		armorStand.setSmall(true);
		armorStand.setMarker(true);

		armorStand.setCustomNameVisible(false);

		return armorStand;
	}

	public static VisualActor spawn(Main main, CubeletMachine box, CubeletType type, boolean opposite, boolean small, Location loc) {
		loc.setYaw(getRotation(box, opposite).value);

		VisualActor armorStand = VisualActor.spawn(loc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(type.getIcon());
		armorStand.setSmall(small);
		armorStand.setMarker(false);

		armorStand.setCustomNameVisible(false);

		return armorStand;
	}

	public static VisualActor spawn(Main main, CubeletMachine box, ItemStack head, boolean opposite, boolean small, Location loc) {
		loc.setYaw(getRotation(box, opposite).value);

		VisualActor armorStand = VisualActor.spawn(loc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(false);
		armorStand.setHelmet(head);
		armorStand.setSmall(small);
		armorStand.setMarker(true);

		armorStand.setCustomNameVisible(false);

		return armorStand;
	}

	public static VisualActor spawn(Main main, Location loc, ItemStack itemStack, boolean opposite, boolean gravity) {
		VisualActor armorStand = VisualActor.spawn(loc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(gravity);
		armorStand.setHelmet(itemStack);
		armorStand.setSmall(false);

		armorStand.setCustomNameVisible(false);

		


		return armorStand;
	}

	public static VisualActor spawn(Main main, Location loc, ItemStack itemStack, boolean opposite, boolean gravity, boolean small) {
		VisualActor armorStand = VisualActor.spawn(loc, org.bukkit.entity.EntityType.ARMOR_STAND);

		armorStand.setSilent(true);

		armorStand.setVisible(false);
		armorStand.setGravity(gravity);
		armorStand.setHelmet(itemStack);
		armorStand.setSmall(small);

		armorStand.setCustomNameVisible(false);

		


		return armorStand;
	}

	public static Rotation getRotation(CubeletMachine box, boolean opposite) {
		if (box.getRotation() == Rotation.NORTH) return opposite ? Rotation.SOUTH : Rotation.NORTH;
		else if (box.getRotation() == Rotation.SOUTH) return opposite ? Rotation.NORTH : Rotation.SOUTH;
		else if (box.getRotation() == Rotation.EAST) return opposite ? Rotation.WEST : Rotation.EAST;
		else if (box.getRotation() == Rotation.WEST) return opposite ? Rotation.EAST : Rotation.WEST;
		return null;
	}


}
