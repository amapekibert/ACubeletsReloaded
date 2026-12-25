package me.davidml16.acubelets.animations.animation.animation8;

import me.davidml16.acubelets.utils.Sounds;
import org.bukkit.Location;
import me.davidml16.acubelets.utils.RegionRunnable;

public class Animation8_PlaceSound extends RegionRunnable {

    private final Location musicLoc;

    public Animation8_PlaceSound(Location musicLoc) {
        this.musicLoc = musicLoc;
    }

    public void run() {
        Sounds.playSound(musicLoc, Sounds.MySound.LAVA_POP, 1F, 0.25F);
    }
}
