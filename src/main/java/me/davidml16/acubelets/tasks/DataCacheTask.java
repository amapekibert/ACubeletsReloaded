package me.davidml16.acubelets.tasks;

import me.davidml16.acubelets.utils.RegionTasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DataCacheTask {

	private ScheduledTask scheduledTask;

	private Main main;
	public DataCacheTask(Main main) {
		this.main = main;
	}

	class Task implements Runnable {
		@Override
		public void run() {

			

			long currentTime = System.currentTimeMillis();

			List<UUID> removedUUIDs = new ArrayList<>();

			for(UUID uuid : main.getPlayerDataHandler().getDisconnectCacheTime().keySet()) {

				Long playerDisconnectTime = main.getPlayerDataHandler().getDisconnectTime(uuid);
                if (playerDisconnectTime == null) continue;

				if((currentTime - playerDisconnectTime) < 60000) continue;

				removedUUIDs.add(uuid);

			}

			for(UUID uuid : removedUUIDs) {

				main.getPlayerDataHandler().expireDisconnected(uuid, currentTime);

			}

		}
	}
	
	public ScheduledTask getTask() { return scheduledTask; }

	@SuppressWarnings("deprecation")
	public void start() {
		scheduledTask = RegionTasks.globalTimer(main, new Task(), 600, 600);
	}
	
	public void stop() {
		if (scheduledTask != null) scheduledTask.cancel();
	}
	
}
