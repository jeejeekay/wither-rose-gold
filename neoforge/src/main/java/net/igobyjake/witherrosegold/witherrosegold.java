package net.igobyjake.witherrosegold;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.resources.Identifier;
import net.igobyjake.witherrosegold.item.SetShieldBannerRecipe;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.igobyjake.witherrosegold.item.SetShieldItem;
import net.igobyjake.witherrosegold.effect.ModParticles;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.igobyjake.witherrosegold.effect.Deflect;
import net.igobyjake.witherrosegold.effect.SonicCounter;
import net.igobyjake.witherrosegold.effect.SetBonus;
import net.igobyjake.witherrosegold.config.ModConfigs;
import com.mojang.logging.LogUtils;
import net.igobyjake.witherrosegold.effect.FullSetEffects;
import net.igobyjake.witherrosegold.effect.ModEffects;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.igobyjake.witherrosegold.item.ModCreativeModeTabs;
import net.igobyjake.witherrosegold.item.EchoBowItem;
import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.igobyjake.witherrosegold.item.ModComponents;
import net.igobyjake.witherrosegold.item.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

// Wither Rose Gold Supplements (Wither, Deep and Creaking Rose Gold): a sister mod of Rose Gold Equipment (which must be installed too).
// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(witherrosegold.MOD_ID)
public class witherrosegold {
    public static final String MOD_ID = "witherrosegold";
    public static final Logger LOGGER = LogUtils.getLogger();

    public witherrosegold(IEventBus modEventBus, ModContainer modContainer) {
        ModConfigs.register(modEventBus, modContainer);   // settings (config/witherrosegold-common.toml)
        ModComponents.register(modEventBus);
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModEffects.register(modEventBus);
        ModParticles.register(modEventBus);
        // Putting a banner on our shields.
        modEventBus.addListener(RegisterEvent.class, event -> event.register(Registries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath(MOD_ID, "shield_decoration"), () -> SetShieldBannerRecipe.SERIALIZER));
        ModCreativeModeTabs.register(modEventBus);

        // Full-set armor effects (shared code in effect/FullSetEffects).
        NeoForge.EVENT_BUS.addListener(witherrosegold::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(witherrosegold::afterDamage);
        NeoForge.EVENT_BUS.addListener(witherrosegold::playerTick);
        NeoForge.EVENT_BUS.addListener((LivingShieldBlockEvent event) -> {   // our shields
            if (event.getBlocked() && event.getBlockedDamage() > 0.0F) SetShieldItem.onBlocked(event.getEntity(), event.getDamageSource());
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {   // Deep Rose Bow and Sword
            EchoBowItem.tick();
            EchoCharge.tick();
        });
        NeoForge.EVENT_BUS.addListener(witherrosegold::brewing);
    }

    // Deflect and blast protection: run before armor is applied, like the enchantment would.
    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        // Creaky: a deflected hit is cancelled completely.
        if (Deflect.tryDeflect(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(FullSetEffects.modifyIncomingDamage(event.getEntity(), event.getSource(), event.getAmount()));
    }

    // The set-bonus effects while a full set is worn (checked twice a second).
    private static void playerTick(PlayerTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide() && event.getEntity().tickCount % SetBonus.CHECK_TICKS == 0) {
            SetBonus.updateAll(event.getEntity());
        }
    }

    // Zap thorns: after the hit landed (not when a shield blocked all of it).
    private static void afterDamage(LivingDamageEvent.Post event) {
        if (event.getOriginalDamage() > event.getBlockedDamage()) {
            FullSetEffects.afterHurt(event.getEntity(), event.getSource());
            SonicCounter.afterHurt(event.getEntity(), event.getSource());   // Deepsight
            EchoCharge.afterHit(event.getEntity(), event.getSource(), event.getNewDamage());   // Deep Rose Sword
        }
    }

    // Potions of Deep Vision and Creaking (splash and lingering versions come from the usual gunpowder / dragon's breath).
    private static void brewing(RegisterBrewingRecipesEvent event) {
        event.getBuilder().addMix(Potions.AWKWARD, Items.ECHO_SHARD, ModEffects.DEEP_VISION_POTION);
        event.getBuilder().addMix(ModEffects.DEEP_VISION_POTION, Items.REDSTONE, ModEffects.LONG_DEEP_VISION_POTION);
        event.getBuilder().addMix(Potions.AWKWARD, Items.RESIN_BRICK, ModEffects.CREAKING_POTION);
        event.getBuilder().addMix(ModEffects.CREAKING_POTION, Items.REDSTONE, ModEffects.LONG_CREAKING_POTION);
    }
}
