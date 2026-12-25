package me.davidml16.acubelets.tasks;

import me.davidml16.acubelets.utils.RegionTasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;

public class HologramTask {
	
	private ScheduledTask scheduledTask;

	private Main main;
	public HologramTask(Main main) {
		this.main = main;
	}

	class Task implements Runnable {
		@Override
		public void run() {
			if(!Bukkit.getOnlinePlayers().isEmpty()) {
				main.getHologramImplementation().reloadHolograms();
			}
		}
	}
	
	public ScheduledTask getTask() { return scheduledTask; }

	@SuppressWarnings("deprecation")
	public void start() {
		scheduledTask = RegionTasks.globalTimer(main, new Task(), 20, main.getConfig().getInt("Holograms.UpdateInterval"));
	}
	
	public void stop() {
		if (scheduledTask != null) scheduledTask.cancel();
	}
	
}
