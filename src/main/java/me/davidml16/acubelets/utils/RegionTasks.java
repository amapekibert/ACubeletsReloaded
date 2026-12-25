package me.davidml16.acubelets.utils;

import me.davidml16.acubelets.animations.AnimationMotion;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public final class RegionTasks {
    private RegionTasks() {}
    public static ScheduledTask global(Plugin plugin, Runnable action) {
        if (!plugin.isEnabled()) { if (!AnimationMotion.isFolia() && Bukkit.isPrimaryThread()) action.run(); return null; }
        return Bukkit.getGlobalRegionScheduler().run(plugin, task -> action.run());
    }
    public static ScheduledTask globalTimer(Plugin plugin, Runnable action, long delay, long period) {
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> action.run(), Math.max(1, delay), Math.max(1, period));
    }
    public static ScheduledTask regionTimer(Plugin plugin, Location location, Runnable action, long delay, long period) {
        var scope=AnimationMotion.current();
        if(scope!=null)return scope.schedule(plugin,action,delay,Math.max(1,period));
        return Bukkit.getRegionScheduler().runAtFixedRate(plugin,location.clone(),task->action.run(),Math.max(1,delay),Math.max(1,period));
    }
    public static ScheduledTask regionLater(Plugin plugin, Location location, Runnable action, long delay) {
        var scope=AnimationMotion.current();
        if(scope!=null)return scope.schedule(plugin,action,delay,0);
        return Bukkit.getRegionScheduler().runDelayed(plugin,location.clone(),task->action.run(),Math.max(1,delay));
    }
    public static void region(Plugin plugin, Location location, Runnable action) {
        if (Bukkit.isOwnedByCurrentRegion(location)) action.run();
        else if (plugin.isEnabled()) Bukkit.getRegionScheduler().execute(plugin, location.clone(), action);
    }
    public static void entity(Plugin plugin, Entity entity, Runnable action) {
        if (entity == null) return;
        if (Bukkit.isOwnedByCurrentRegion(entity)) action.run();
        else if (plugin.isEnabled()) entity.getScheduler().run(plugin, task -> action.run(), null);
    }
    public static ScheduledTask entityLater(Plugin plugin, Entity entity, Runnable action, long delay) {
        return entity.getScheduler().runDelayed(plugin, task -> action.run(), null, Math.max(1, delay));
    }
    public static ScheduledTask async(Plugin plugin, Runnable action) {
        return Bukkit.getAsyncScheduler().runNow(plugin, task -> action.run());
    }
}
