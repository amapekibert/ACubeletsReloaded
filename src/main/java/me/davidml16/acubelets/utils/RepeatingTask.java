package me.davidml16.acubelets.utils;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;
public abstract class RepeatingTask implements Runnable {
    private final ScheduledTask task;
    public RepeatingTask(JavaPlugin plugin, Location location, int delay, int period) {
        task = RegionTasks.regionTimer(plugin, location, this, delay, period);
    }
    public void cancel() { task.cancel(); }
}
