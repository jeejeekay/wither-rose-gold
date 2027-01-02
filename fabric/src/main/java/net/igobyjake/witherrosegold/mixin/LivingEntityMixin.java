package net.igobyjake.witherrosegold.mixin;

import java.util.Optional;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.server.level.ServerLevel;
import net.igobyjake.witherrosegold.item.SetShieldItem;
import com.llamalad7.mixinextras.sugar.Local;
import net.igobyjake.witherrosegold.effect.FullSetEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Full-set blast protection. Changes the damage amount as it enters LivingEntity#hurtServer,
 * before armor is applied - the same point NeoForge's LivingIncomingDamageEvent uses.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float witherrosegold$blastProtection(float damage, @Local(argsOnly = true) DamageSource source) {
        return FullSetEffects.modifyIncomingDamage((LivingEntity) (Object) this, source, damage);
    }

    /** Our shields. Not Fabric API's AFTER_DAMAGE: that misses hits during the blocker's own hit cooldown. */
    @Inject(method = "applyItemBlocking", at = @At("RETURN"))
    private void witherrosegold$shieldBlocked(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Optional<Float>> blocked) {
        if (blocked.getReturnValue().orElse(0.0F) > 0.0F) SetShieldItem.onBlocked((LivingEntity) (Object) this, source);
    }
}
