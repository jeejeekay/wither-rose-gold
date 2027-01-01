package net.igobyjake.witherrosegold.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * What counts as an ore, and its color in a ping: the colors of Quicreate's Star Nose, and for other mods' ores one worked
 * out from the name (always the same for the same ore). An ore is anything tagged c:ores or named "..._ore".
 */
final class OreColors {
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores"));
    private static final Map<String, Integer> KNOWN = Map.ofEntries(
            Map.entry("coal", 0xA79BB8), Map.entry("iron", 0xF2C3A0), Map.entry("copper", 0xF07A32), Map.entry("gold", 0xFFD21F),
            Map.entry("redstone", 0xFF1E1E), Map.entry("lapis", 0x5C7CFF), Map.entry("diamond", 0x45F7F0), Map.entry("emerald", 0x25E552),
            Map.entry("quartz", 0xFFF4EA), Map.entry("debris", 0xB8644A), Map.entry("zinc", 0xA9E8C0), Map.entry("uranium", 0x9CFF2E),
            Map.entry("tin", 0xC9DCE8), Map.entry("silver", 0xDCEBFF), Map.entry("lead", 0x8C86C8), Map.entry("osmium", 0x9CC8E8),
            Map.entry("nickel", 0xE6DFA0), Map.entry("aluminum", 0xE8D8E8), Map.entry("platinum", 0xB8F0F0), Map.entry("sulfur", 0xF4F03A));
    private static final Map<Block, Integer> COLORS = new IdentityHashMap<>();

    private OreColors() {}

    /** 0 = not an ore. */
    static int of(BlockState state) {
        Integer color = COLORS.get(state.getBlock());
        if (color == null) COLORS.put(state.getBlock(), color = find(state));
        return color;
    }

    /** Tags can change when a world is joined. */
    static void forget() {
        COLORS.clear();
    }

    private static int find(BlockState state) {
        String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (!name.endsWith("_ore") && !name.equals("ancient_debris") && !state.is(ORES)) return 0;
        String kind = name.endsWith("_ore") ? name.substring(0, name.length() - 4) : name;
        kind = kind.substring(kind.lastIndexOf('_') + 1);
        Integer known = KNOWN.get(kind);
        int hash = kind.hashCode() * 0x9E3779B9 >>> 8;
        return known != null ? known : Mth.hsvToRgb(hash % 360 / 360.0F, 0.45F + hash / 360 % 40 / 100.0F, 1.0F) & 0xFFFFFF;
    }
}
