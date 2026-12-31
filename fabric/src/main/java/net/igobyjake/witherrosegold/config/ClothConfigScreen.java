package net.igobyjake.witherrosegold.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The in-game settings screen on Fabric, drawn by Cloth Config. Only loaded when Cloth Config is installed. */
public final class ClothConfigScreen {
    private ClothConfigScreen() {}

    private static Component name(String key) {
        return Component.translatable("witherrosegold.configuration." + key);
    }

    private static Component tip(String key) {
        return Component.translatable("witherrosegold.configuration." + key + ".tooltip");
    }

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("witherrosegold.configuration.title"))
                .setSavingRunnable(ConfigFile::save);
        ConfigEntryBuilder e = builder.entryBuilder();

        ConfigCategory armor = builder.getOrCreateCategory(name("armor"));
        armor.addEntry(e.startDoubleField(name("zap_chance"), WrgConfig.zapChance).setDefaultValue(WrgConfig.DEFAULT_ZAP_CHANCE)
                .setMin(0).setMax(1).setTooltip(tip("zap_chance")).setSaveConsumer(v -> WrgConfig.zapChance = v).build());
        armor.addEntry(e.startDoubleField(name("zap_damage"), WrgConfig.zapDamage).setDefaultValue(WrgConfig.DEFAULT_ZAP_DAMAGE)
                .setMin(0).setMax(100).setTooltip(tip("zap_damage")).setSaveConsumer(v -> WrgConfig.zapDamage = v).build());
        armor.addEntry(e.startDoubleField(name("blast_protection"), WrgConfig.blastProtection).setDefaultValue(WrgConfig.DEFAULT_BLAST_PROTECTION)
                .setMin(0).setMax(1).setTooltip(tip("blast_protection")).setSaveConsumer(v -> WrgConfig.blastProtection = v).build());
        armor.addEntry(e.startBooleanToggle(name("set_bonus_effect"), WrgConfig.setBonusEffect).setDefaultValue(true)
                .setTooltip(tip("set_bonus_effect")).setSaveConsumer(v -> WrgConfig.setBonusEffect = v).build());

        ConfigCategory tools = builder.getOrCreateCategory(name("tools"));
        tools.addEntry(e.startBooleanToggle(name("blast_mining"), WrgConfig.blastMining).setDefaultValue(true)
                .setTooltip(tip("blast_mining")).setSaveConsumer(v -> WrgConfig.blastMining = v).build());
        tools.addEntry(e.startIntField(name("blast_mining_cooldown"), WrgConfig.blastMiningCooldown).setDefaultValue(WrgConfig.DEFAULT_BLAST_MINING_COOLDOWN)
                .setMin(0).setMax(1200).setTooltip(tip("blast_mining_cooldown")).setSaveConsumer(v -> WrgConfig.blastMiningCooldown = v).build());

        ConfigCategory shard = builder.getOrCreateCategory(name("piezoshard"));
        shard.addEntry(e.startDoubleField(name("piezoshard_max_damage"), WrgConfig.piezoshardMaxDamage).setDefaultValue(WrgConfig.DEFAULT_PIEZOSHARD_MAX_DAMAGE)
                .setMin(0).setMax(200).setTooltip(tip("piezoshard_max_damage")).setSaveConsumer(v -> WrgConfig.piezoshardMaxDamage = v).build());
        shard.addEntry(e.startBooleanToggle(name("piezoshard_breaks_blocks"), WrgConfig.piezoshardBreaksBlocks).setDefaultValue(true)
                .setTooltip(tip("piezoshard_breaks_blocks")).setSaveConsumer(v -> WrgConfig.piezoshardBreaksBlocks = v).build());
        shard.addEntry(e.startIntField(name("piezoshard_cooldown"), WrgConfig.piezoshardCooldown).setDefaultValue(WrgConfig.DEFAULT_PIEZOSHARD_COOLDOWN)
                .setMin(0).setMax(1200).setTooltip(tip("piezoshard_cooldown")).setSaveConsumer(v -> WrgConfig.piezoshardCooldown = v).build());

        ConfigCategory deep = builder.getOrCreateCategory(name("deep"));
        deep.addEntry(e.startDoubleField(name("sonic_counter_chance"), WrgConfig.sonicCounterChance).setDefaultValue(0.25)
                .setMin(0.0).setMax(1.0).setTooltip(tip("sonic_counter_chance")).setSaveConsumer(v -> WrgConfig.sonicCounterChance = v).build());
        deep.addEntry(e.startDoubleField(name("sonic_counter_damage"), WrgConfig.sonicCounterDamage).setDefaultValue(6.0)
                .setMin(0.0).setMax(100.0).setTooltip(tip("sonic_counter_damage")).setSaveConsumer(v -> WrgConfig.sonicCounterDamage = v).build());
        deep.addEntry(e.startIntField(name("sonic_counter_cooldown"), WrgConfig.sonicCounterCooldown).setDefaultValue(60)
                .setMin(0).setMax(1200).setTooltip(tip("sonic_counter_cooldown")).setSaveConsumer(v -> WrgConfig.sonicCounterCooldown = v).build());
        deep.addEntry(e.startBooleanToggle(name("echolocation"), WrgConfig.echolocation).setDefaultValue(true)
                .setTooltip(tip("echolocation")).setSaveConsumer(v -> WrgConfig.echolocation = v).build());
        deep.addEntry(e.startBooleanToggle(name("echolocation_sneak_only"), WrgConfig.echolocationSneakOnly).setDefaultValue(false)
                .setTooltip(tip("echolocation_sneak_only")).setSaveConsumer(v -> WrgConfig.echolocationSneakOnly = v).build());
        deep.addEntry(e.startDoubleField(name("echolocation_range"), WrgConfig.echolocationRange).setDefaultValue(32.0)
                .setMin(4.0).setMax(64.0).setTooltip(tip("echolocation_range")).setSaveConsumer(v -> WrgConfig.echolocationRange = v).build());
        deep.addEntry(e.startDoubleField(name("echolocation_full_glow"), WrgConfig.echolocationFullGlow).setDefaultValue(8.0)
                .setMin(0.0).setMax(64.0).setTooltip(tip("echolocation_full_glow")).setSaveConsumer(v -> WrgConfig.echolocationFullGlow = v).build());
        deep.addEntry(e.startIntField(name("heartbeat_interval"), WrgConfig.heartbeatInterval).setDefaultValue(100)
                .setMin(20).setMax(1200).setTooltip(tip("heartbeat_interval")).setSaveConsumer(v -> WrgConfig.heartbeatInterval = v).build());
        deep.addEntry(e.startBooleanToggle(name("deepsight_effect"), WrgConfig.deepsightEffect).setDefaultValue(true)
                .setTooltip(tip("deepsight_effect")).setSaveConsumer(v -> WrgConfig.deepsightEffect = v).build());

        ConfigCategory creaky = builder.getOrCreateCategory(name("creaky"));
        creaky.addEntry(e.startDoubleField(name("deflect_chance"), WrgConfig.deflectChance).setDefaultValue(0.25)
                .setMin(0.0).setMax(1.0).setTooltip(tip("deflect_chance")).setSaveConsumer(v -> WrgConfig.deflectChance = v).build());
        creaky.addEntry(e.startDoubleField(name("sneak_deflect_multiplier"), WrgConfig.sneakDeflectMultiplier).setDefaultValue(2.0)
                .setMin(0.0).setMax(10.0).setTooltip(tip("sneak_deflect_multiplier")).setSaveConsumer(v -> WrgConfig.sneakDeflectMultiplier = v).build());
        creaky.addEntry(e.startBooleanToggle(name("creaky_effect"), WrgConfig.creakyEffect).setDefaultValue(true)
                .setTooltip(tip("creaky_effect")).setSaveConsumer(v -> WrgConfig.creakyEffect = v).build());

        return builder.build();
    }
}
