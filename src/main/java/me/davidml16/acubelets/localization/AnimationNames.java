package me.davidml16.acubelets.localization;

import me.davidml16.acubelets.Main;
import me.davidml16.acubelets.animations.VisualActor;
import me.davidml16.acubelets.objects.rewards.Reward;

/** Names are rendered on each viewer's entity scheduler by the animation renderer. */
public final class AnimationNames {
    private AnimationNames() {}
    public static void show(Main main, VisualActor actor, Reward reward) {
        actor.setRewardName(reward);
        actor.setCustomNameVisible(true);
    }
}
