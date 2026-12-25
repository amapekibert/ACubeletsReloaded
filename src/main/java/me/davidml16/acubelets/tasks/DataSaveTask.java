package me.davidml16.acubelets.tasks;

import me.davidml16.acubelets.utils.RegionTasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.davidml16.acubelets.Main;
import org.bukkit.Bukkit;

public class DataSaveTask {

	private ScheduledTask scheduledTask;

	private Main main;
	public DataSaveTask(Main main) {
		this.main = main;
	}

	class Task implements Runnable {
		@Override
		public void run() {
			if(!Bukkit.getOnlinePlayers().isEmpty())
				main.getPlayerDataHandler().saveAllPlayerDataAsync();
		}
	}
	
	public ScheduledTask getTask() { return scheduledTask; }

	@SuppressWarnings("deprecation")
	public void start() {
		scheduledTask = RegionTasks.globalTimer(main, new Task(), 6000, 6000);
	}
	
	public void stop() {
		if (scheduledTask != null) scheduledTask.cancel();
	}
	
}
