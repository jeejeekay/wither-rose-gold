package net.igobyjake.witherrosegold.effect;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public class ModEffects {
    // Shown while wearing the full set (icon: textures/mob_effect/wither_rosey.png).
    public static final Holder<MobEffect> WITHER_ROSEY =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, SetBonus.WITHER.effectId, new PlainEffect(0xB04A5A));

    // ---- Deep Rose Gold ---- the set-bonus label, the potion's effect, and the potion
    public static final Holder<MobEffect> DEEPSIGHT =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, SetBonus.DEEP.effectId, new PlainEffect(0x6FC9C0));

    // Deep Vision: the set bonus without the armor.
    public static final Holder<MobEffect> DEEP_VISION =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "deep_vision"), new PlainEffect(0x2F8F8A));

    // Potion of Deep Vision: awkward potion + echo shard; redstone makes it last longer (times like night vision).
    public static final Holder<Potion> DEEP_VISION_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "deep_vision"), new Potion("deep_vision", new MobEffectInstance(DEEP_VISION, 3600)));
    public static final Holder<Potion> LONG_DEEP_VISION_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "long_deep_vision"), new Potion("deep_vision", new MobEffectInstance(DEEP_VISION, 9600)));

    // ---- Creaking Rose Gold ---- the set-bonus label, the potion's effect, and the potion
    public static final Holder<MobEffect> CREAKY =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, SetBonus.CREAKY.effectId, new PlainEffect(0xF0A487));

    // Creaking: the set bonus without the armor.
    public static final Holder<MobEffect> CREAKING =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "creaking"), new PlainEffect(0xE8885E));

    // Potion of Creaking: awkward potion + resin brick; redstone makes it last longer (times like night vision).
    public static final Holder<Potion> CREAKING_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "creaking"), new Potion("creaking", new MobEffectInstance(CREAKING, 3600)));
    public static final Holder<Potion> LONG_CREAKING_POTION = Registry.registerForHolder(BuiltInRegistries.POTION,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "long_creaking"), new Potion("creaking", new MobEffectInstance(CREAKING, 9600)));

    public static void registerModEffects() {
        witherrosegold.LOGGER.info("Registering effects for " + witherrosegold.MOD_ID);
    }
}
