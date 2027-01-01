package net.igobyjake.witherrosegold.mixin;

import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Anything a projectile strikes, before it has done anything there (a raised shield counts too): the Deep Rose Bow's echo. */
@Mixin(Projectile.class)
public class ProjectileHitMixin {
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"))
    private void witherrosegold$echo(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
        EchoBowItem.strikes((Projectile) (Object) this, hit);
    }
}
