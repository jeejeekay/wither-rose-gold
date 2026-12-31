package net.igobyjake.witherrosegold.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * An effect that does nothing by itself: the set-bonus labels, and Deep Vision / Creaking, which other code checks for
 * (client/Echolocation and effect/Deflect).
 */
public class PlainEffect extends MobEffect {
    public PlainEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
