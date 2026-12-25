package me.davidml16.acubelets.animations.animation.animation4;

import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.utils.ParticlesAPI.Particles;
import me.davidml16.acubelets.utils.ParticlesAPI.UtilParticles;
import me.davidml16.acubelets.utils.RegionRunnable;

public class Animation4_3x3Particles extends RegionRunnable {

    private final VisualActor entity;


    public Animation4_3x3Particles(VisualActor entity) {
        this.entity = entity;
    }

    public void run() {
        UtilParticles.display(Particles.FLAME, 1D, 1D, 1D, this.entity.getLocation(), 5);
    }

}
