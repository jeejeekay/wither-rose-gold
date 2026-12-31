package net.igobyjake.witherrosegold.effect;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, witherrosegold.MOD_ID);

    // Shown while wearing the full set (icon: textures/mob_effect/wither_rosey.png).
    public static final DeferredHolder<MobEffect, MobEffect> WITHER_ROSEY = MOB_EFFECTS.register("wither_rosey", () -> new PlainEffect(0xB04A5A));

    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, witherrosegold.MOD_ID);

    // ---- Deep Rose Gold ---- the set-bonus label, the potion's effect, and the potion
    public static final DeferredHolder<MobEffect, MobEffect> DEEPSIGHT = MOB_EFFECTS.register(SetBonus.DEEP.effectId.getPath(), () -> new PlainEffect(0x6FC9C0));

    // Deep Vision: the set bonus without the armor.
    public static final DeferredHolder<MobEffect, MobEffect> DEEP_VISION = MOB_EFFECTS.register("deep_vision", () -> new PlainEffect(0x2F8F8A));

    // Potion of Deep Vision: awkward potion + echo shard; redstone makes it last longer (times like night vision).
    public static final DeferredHolder<Potion, Potion> DEEP_VISION_POTION = POTIONS.register("deep_vision",
            () -> new Potion("deep_vision", new MobEffectInstance(DEEP_VISION, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_DEEP_VISION_POTION = POTIONS.register("long_deep_vision",
            () -> new Potion("deep_vision", new MobEffectInstance(DEEP_VISION, 9600)));

    // ---- Creaking Rose Gold ---- the set-bonus label, the potion's effect, and the potion
    public static final DeferredHolder<MobEffect, MobEffect> CREAKY = MOB_EFFECTS.register(SetBonus.CREAKY.effectId.getPath(), () -> new PlainEffect(0xF0A487));

    // Creaking: the set bonus without the armor.
    public static final DeferredHolder<MobEffect, MobEffect> CREAKING = MOB_EFFECTS.register("creaking", () -> new PlainEffect(0xE8885E));

    // Potion of Creaking: awkward potion + resin brick; redstone makes it last longer (times like night vision).
    public static final DeferredHolder<Potion, Potion> CREAKING_POTION = POTIONS.register("creaking",
            () -> new Potion("creaking", new MobEffectInstance(CREAKING, 3600)));
    public static final DeferredHolder<Potion, Potion> LONG_CREAKING_POTION = POTIONS.register("long_creaking",
            () -> new Potion("creaking", new MobEffectInstance(CREAKING, 9600)));

    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
        POTIONS.register(eventBus);
    }
}
