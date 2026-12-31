package net.igobyjake.witherrosegold.config;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge side of the settings: config/witherrosegold-local.toml (26.3 calls this type "local"; it was "common"), also editable in game from
 * Mods -> Wither Rose Gold -> Config (NeoForge draws that screen for us). Whenever the file is
 * loaded or changed, the values are copied into WrgConfig.
 */
public final class ModConfigs {
    public static final ModConfigSpec COMMON_SPEC;
    private static final ModConfigSpec.DoubleValue ZAP_CHANCE;
    private static final ModConfigSpec.DoubleValue ZAP_DAMAGE;
    private static final ModConfigSpec.DoubleValue BLAST_PROTECTION;
    private static final ModConfigSpec.BooleanValue SET_BONUS_EFFECT;
    private static final ModConfigSpec.BooleanValue BLAST_MINING;
    private static final ModConfigSpec.IntValue BLAST_MINING_COOLDOWN;
    private static final ModConfigSpec.DoubleValue PIEZOSHARD_MAX_DAMAGE;
    private static final ModConfigSpec.BooleanValue PIEZOSHARD_BREAKS_BLOCKS;
    private static final ModConfigSpec.IntValue PIEZOSHARD_COOLDOWN;
    private static final ModConfigSpec.DoubleValue SONIC_COUNTER_CHANCE;
    private static final ModConfigSpec.DoubleValue SONIC_COUNTER_DAMAGE;
    private static final ModConfigSpec.IntValue SONIC_COUNTER_COOLDOWN;
    private static final ModConfigSpec.BooleanValue ECHOLOCATION;
    private static final ModConfigSpec.BooleanValue ECHOLOCATION_SNEAK_ONLY;
    private static final ModConfigSpec.DoubleValue ECHOLOCATION_RANGE;
    private static final ModConfigSpec.DoubleValue ECHOLOCATION_FULL_GLOW;
    private static final ModConfigSpec.IntValue HEARTBEAT_INTERVAL;
    private static final ModConfigSpec.BooleanValue DEEPSIGHT_EFFECT;
    private static final ModConfigSpec.DoubleValue DEFLECT_CHANCE;
    private static final ModConfigSpec.DoubleValue SNEAK_DEFLECT_MULTIPLIER;
    private static final ModConfigSpec.BooleanValue CREAKY_EFFECT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Full armor set").translation("witherrosegold.configuration.armor").push("armor");
        ZAP_CHANCE = builder.comment("Chance (0-1) that something hitting you in melee gets zapped.")
                .translation("witherrosegold.configuration.zap_chance")
                .defineInRange("zap_chance", WrgConfig.DEFAULT_ZAP_CHANCE, 0.0, 1.0);
        ZAP_DAMAGE = builder.comment("Zap damage (ignores armor).")
                .translation("witherrosegold.configuration.zap_damage")
                .defineInRange("zap_damage", WrgConfig.DEFAULT_ZAP_DAMAGE, 0.0, 100.0);
        BLAST_PROTECTION = builder.comment("Fraction (0-1) of explosion damage the full set removes.")
                .translation("witherrosegold.configuration.blast_protection")
                .defineInRange("blast_protection", WrgConfig.DEFAULT_BLAST_PROTECTION, 0.0, 1.0);
        SET_BONUS_EFFECT = builder.comment("Show the 'Wither Rosey' effect while the full set is worn.")
                .translation("witherrosegold.configuration.set_bonus_effect")
                .define("set_bonus_effect", true);
        builder.pop();

        builder.comment("Tools").translation("witherrosegold.configuration.tools").push("tools");
        BLAST_MINING = builder.comment("Right-clicking a block with a wither rose golden pickaxe, shovel or axe blasts a 3x3.")
                .translation("witherrosegold.configuration.blast_mining")
                .define("blast_mining", true);
        BLAST_MINING_COOLDOWN = builder.comment("Ticks between blasts (20 = 1 second).")
                .translation("witherrosegold.configuration.blast_mining_cooldown")
                .defineInRange("blast_mining_cooldown", WrgConfig.DEFAULT_BLAST_MINING_COOLDOWN, 0, 1200);
        builder.pop();

        builder.comment("Piezoshard").translation("witherrosegold.configuration.piezoshard").push("piezoshard");
        PIEZOSHARD_MAX_DAMAGE = builder.comment("Damage at the centre of a piezoshard explosion (before armor). TNT would be 57.")
                .translation("witherrosegold.configuration.piezoshard_max_damage")
                .defineInRange("piezoshard_max_damage", WrgConfig.DEFAULT_PIEZOSHARD_MAX_DAMAGE, 0.0, 200.0);
        PIEZOSHARD_BREAKS_BLOCKS = builder.comment("Piezoshard explosions break blocks.")
                .translation("witherrosegold.configuration.piezoshard_breaks_blocks")
                .define("piezoshard_breaks_blocks", true);
        PIEZOSHARD_COOLDOWN = builder.comment("Ticks between throws (20 = 1 second).")
                .translation("witherrosegold.configuration.piezoshard_cooldown")
                .defineInRange("piezoshard_cooldown", WrgConfig.DEFAULT_PIEZOSHARD_COOLDOWN, 0, 1200);
        builder.pop();

        builder.comment("Deep Rose Gold armor").translation("witherrosegold.configuration.deep").push("deep");
        SONIC_COUNTER_CHANCE = builder.comment("Chance (0-1) that something hitting you gets a sonic boom back.").translation("witherrosegold.configuration.sonic_counter_chance")
                .defineInRange("sonic_counter_chance", 0.25, 0.0, 1.0);
        SONIC_COUNTER_DAMAGE = builder.comment("Damage of the sonic boom (ignores armor and shields, like the warden's). 2 = one heart.").translation("witherrosegold.configuration.sonic_counter_damage")
                .defineInRange("sonic_counter_damage", 6.0, 0.0, 100.0);
        SONIC_COUNTER_COOLDOWN = builder.comment("Ticks between sonic booms (20 = 1 second).").translation("witherrosegold.configuration.sonic_counter_cooldown")
                .defineInRange("sonic_counter_cooldown", 60, 0, 1200);
        ECHOLOCATION = builder.comment("Wearing the full set lets you sense mobs through walls: a heartbeat sends out a ring, and noisy mobs glow.").translation("witherrosegold.configuration.echolocation")
                .define("echolocation", true);
        ECHOLOCATION_SNEAK_ONLY = builder.comment("Only sense mobs while sneaking.").translation("witherrosegold.configuration.echolocation_sneak_only")
                .define("echolocation_sneak_only", false);
        ECHOLOCATION_RANGE = builder.comment("How far (blocks) you sense mobs.").translation("witherrosegold.configuration.echolocation_range")
                .defineInRange("echolocation_range", 32.0, 4.0, 64.0);
        ECHOLOCATION_FULL_GLOW = builder.comment("Mobs this close (blocks) glow brightest; farther ones fade.").translation("witherrosegold.configuration.echolocation_full_glow")
                .defineInRange("echolocation_full_glow", 8.0, 0.0, 64.0);
        HEARTBEAT_INTERVAL = builder.comment("Ticks between heartbeats (20 = 1 second).").translation("witherrosegold.configuration.heartbeat_interval")
                .defineInRange("heartbeat_interval", 100, 20, 1200);
        DEEPSIGHT_EFFECT = builder.comment("Show the 'Deepsight' effect while the full set is worn. The bonus works either way.").translation("witherrosegold.configuration.deepsight_effect")
                .define("deepsight_effect", true);
        builder.pop();
        builder.comment("Creaking Rose Gold armor").translation("witherrosegold.configuration.creaky").push("creaky");
        DEFLECT_CHANCE = builder.comment("Chance (0-1) that a hit from a mob or player does no damage at all.").translation("witherrosegold.configuration.deflect_chance")
                .defineInRange("deflect_chance", 0.25, 0.0, 1.0);
        SNEAK_DEFLECT_MULTIPLIER = builder.comment("The deflect chance is multiplied by this while sneaking (2 = 25% becomes 50%).").translation("witherrosegold.configuration.sneak_deflect_multiplier")
                .defineInRange("sneak_deflect_multiplier", 2.0, 0.0, 10.0);
        CREAKY_EFFECT = builder.comment("Show the 'Creaky' effect while the full set is worn. The bonus works either way.").translation("witherrosegold.configuration.creaky_effect")
                .define("creaky_effect", true);
        builder.pop();
        COMMON_SPEC = builder.build();
    }

    private ModConfigs() {}

    public static void register(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.LOCAL, COMMON_SPEC);   // 26.3 renamed COMMON to LOCAL
        // These only fire for this mod's own config files (WRG has just this one).
        modEventBus.addListener(ModConfigEvent.Loading.class, event -> apply());
        modEventBus.addListener(ModConfigEvent.Reloading.class, event -> apply());
    }

    private static void apply() {
        WrgConfig.zapChance = ZAP_CHANCE.get();
        WrgConfig.zapDamage = ZAP_DAMAGE.get();
        WrgConfig.blastProtection = BLAST_PROTECTION.get();
        WrgConfig.setBonusEffect = SET_BONUS_EFFECT.get();
        WrgConfig.blastMining = BLAST_MINING.get();
        WrgConfig.blastMiningCooldown = BLAST_MINING_COOLDOWN.get();
        WrgConfig.piezoshardMaxDamage = PIEZOSHARD_MAX_DAMAGE.get();
        WrgConfig.piezoshardBreaksBlocks = PIEZOSHARD_BREAKS_BLOCKS.get();
        WrgConfig.piezoshardCooldown = PIEZOSHARD_COOLDOWN.get();
        WrgConfig.sonicCounterChance = SONIC_COUNTER_CHANCE.get();
        WrgConfig.sonicCounterDamage = SONIC_COUNTER_DAMAGE.get();
        WrgConfig.sonicCounterCooldown = SONIC_COUNTER_COOLDOWN.get();
        WrgConfig.echolocation = ECHOLOCATION.get();
        WrgConfig.echolocationSneakOnly = ECHOLOCATION_SNEAK_ONLY.get();
        WrgConfig.echolocationRange = ECHOLOCATION_RANGE.get();
        WrgConfig.echolocationFullGlow = ECHOLOCATION_FULL_GLOW.get();
        WrgConfig.heartbeatInterval = HEARTBEAT_INTERVAL.get();
        WrgConfig.deepsightEffect = DEEPSIGHT_EFFECT.get();
        WrgConfig.deflectChance = DEFLECT_CHANCE.get();
        WrgConfig.sneakDeflectMultiplier = SNEAK_DEFLECT_MULTIPLIER.get();
        WrgConfig.creakyEffect = CREAKY_EFFECT.get();
    }
}
