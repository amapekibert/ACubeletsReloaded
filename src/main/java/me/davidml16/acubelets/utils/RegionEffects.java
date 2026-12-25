package me.davidml16.acubelets.utils;

import me.davidml16.acubelets.Main;
import org.bukkit.Location;
import org.bukkit.Particle;

/** Route effects at their actual coordinates, not the animation's anchor. */
public final class RegionEffects {
    private RegionEffects(){}
    public static void lightning(Location location){Location copy=location.clone();RegionTasks.region(Main.get(),copy,()->copy.getWorld().strikeLightningEffect(copy));}
    public static <T> void particle(Particle type,Location location,int count,double x,double y,double z,double speed,T data){Location copy=location.clone();RegionTasks.region(Main.get(),copy,()->copy.getWorld().spawnParticle(type,copy,count,x,y,z,speed,data));}
}
