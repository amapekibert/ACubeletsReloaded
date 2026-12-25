package me.davidml16.acubelets.events;

import me.davidml16.acubelets.utils.RegionTasks;
import io.github.bananapuncher714.nbteditor.NBTEditor;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.inventory.ItemStack;

public class Event_Block implements Listener {

	private final Main main;

	public Event_Block(Main main) {
		this.main = main;
	}

	@EventHandler( ignoreCancelled = true, priority = EventPriority.HIGHEST )
	public void onBlockPlace(BlockPlaceEvent event) {

		ItemStack item = event.getItemInHand();

		if (item == null) return;

		if (!NBTEditor.contains(item, NBTEditor.CUSTOM_DATA, "keyType")) return;

		event.setCancelled(true);

		Player player = event.getPlayer();

		if (player == null) return;

		RegionTasks.entityLater(main, player, () -> player.updateInventory(), 20L);

	}

	@EventHandler
	public void onEntityBlockForm(EntityBlockFormEvent paramEntityBlockFormEvent) {
		if (paramEntityBlockFormEvent.getEntity().hasMetadata("ACUBELETS")) {
			paramEntityBlockFormEvent.setCancelled(true);
		}
	}

}
