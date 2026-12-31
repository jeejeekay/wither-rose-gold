package net.igobyjake.witherrosegold.effect;

import net.igobyjake.witherrosegold.config.WrgConfig;
import net.igobyjake.witherrosegold.util.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * The three armor sets' full-set bonuses: who has one, and the effect that shows it in the inventory. What each bonus
 * does is in FullSetEffects (Wither Rosey), SonicCounter + client/Echolocation (Deepsight) and Deflect (Creaky).
 * The effect is only a label; the bonus depends on the armor. Vanilla-only (same file on Fabric and NeoForge).
 */
public final class SetBonus {
    public static final SetBonus WITHER = new SetBonus("wither_rosey", ModTags.Items.WITHER_ROSE_GOLD_ARMOR,
            ModTags.Items.WITHER_ROSE_GOLD_MOUNT_ARMOR, () -> WrgConfig.setBonusEffect);
    public static final SetBonus DEEP = new SetBonus("deep_rosey", ModTags.Items.DEEP_ROSE_GOLD_ARMOR,
            ModTags.Items.DEEP_ROSE_GOLD_MOUNT_ARMOR, () -> WrgConfig.deepsightEffect);
    public static final SetBonus CREAKY = new SetBonus("creaking_rosey", ModTags.Items.CREAKING_ROSE_GOLD_ARMOR,
            ModTags.Items.CREAKING_ROSE_GOLD_MOUNT_ARMOR, () -> WrgConfig.creakyEffect);
    private static final List<SetBonus> ALL = List.of(WITHER, DEEP, CREAKY);

    /** How often (in ticks) players are checked for the set-bonus effects. */
    public static final int CHECK_TICKS = 10;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public final Identifier effectId;
    private final TagKey<Item> armor;
    private final TagKey<Item> mountArmor;
    private final BooleanSupplier showEffect;

    private SetBonus(String effect, TagKey<Item> armor, TagKey<Item> mountArmor, BooleanSupplier showEffect) {
        this.effectId = Identifier.fromNamespaceAndPath("witherrosegold", effect);
        this.armor = armor;
        this.mountArmor = mountArmor;
        this.showEffect = showEffect;
    }

    public boolean hasFullSet(LivingEntity entity) {
        for (EquipmentSlot slot : SLOTS) {
            if (!entity.getItemBySlot(slot).is(armor)) return false;
        }
        return true;
    }

    /** A horse or nautilus wearing this set's mount armor (that one piece is its whole set). */
    public boolean wearsMountArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.BODY).is(mountArmor);
    }

    /** The bonus is on: the full set, an armored mount, or someone riding an armored mount. */
    public boolean hasBonus(LivingEntity entity) {
        return hasFullSet(entity) || wearsMountArmor(entity)
                || (entity.getVehicle() instanceof LivingEntity mount && wearsMountArmor(mount));
    }

    /** Gives the effect while the bonus is on, and takes it away when it isn't. */
    public void update(LivingEntity entity) {
        Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT.get(effectId).orElse(null);
        if (effect == null) return;
        boolean wearing = showEffect.getAsBoolean() && hasBonus(entity);
        MobEffectInstance current = entity.getEffect(effect);
        if (wearing && current == null) {
            // Infinite, no particles, icon shown in the inventory and HUD.
            entity.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, true, false, true));
        } else if (!wearing && current != null) {
            entity.removeEffect(effect);
        }
    }

    public static void updateAll(LivingEntity entity) {
        for (SetBonus bonus : ALL) bonus.update(entity);
    }
}
