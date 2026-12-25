package me.davidml16.acubelets.utils;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

/** A cancellable task anchored to one machine, never to the global region. */
public abstract class RegionRunnable implements Runnable {
    private ScheduledTask task;
    private boolean cancelled;
    public synchronized ScheduledTask runTaskTimer(Plugin plugin, Location location, long delay, long period) {
        if (task != null || cancelled) throw new IllegalStateException("Task already scheduled or cancelled");
        task = RegionTasks.regionTimer(plugin, location, this, delay, period);
        return task;
    }
    public synchronized ScheduledTask runTaskLater(Plugin plugin, Location location, long delay) {
        if (task != null || cancelled) throw new IllegalStateException("Task already scheduled or cancelled");
        task = RegionTasks.regionLater(plugin, location, this, delay);
        return task;
    }
    public synchronized void cancel() {
        cancelled = true;
        if (task != null) task.cancel();
    }
}
