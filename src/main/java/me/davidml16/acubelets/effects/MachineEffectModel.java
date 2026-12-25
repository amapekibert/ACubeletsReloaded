package me.davidml16.acubelets.effects;

import me.davidml16.acubelets.effects.implementations.*;
import org.jetbrains.annotations.NotNull;

public enum MachineEffectModel {

    HELIX(MachineHelixEffect::new),
    SPIRAL(MachineSpiralEffect::new),
    SPHERE(MachineSphereEffect::new),
    HEART(MachineHeartEffect::new),
    PULSAR(MachinePulsarEffect::new),
    BEACON(MachineBeaconEffect::new),
    VORTEX(MachineVortexEffect::new),
    RINGS(MachineRingsEffect::new),
    SIMPLE(MachineSimpleEffect::new),
    NONE(MachineSimpleEffect::new);

    private final java.util.function.Supplier<MachineEffect> factory;

    MachineEffectModel(@NotNull java.util.function.Supplier<MachineEffect> factory) {
        this.factory = factory;
    }

    @NotNull
    public MachineEffect newEffect() {
        return factory.get();
    }
}
