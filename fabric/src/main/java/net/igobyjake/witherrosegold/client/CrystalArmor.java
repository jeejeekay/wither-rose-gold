package net.igobyjake.witherrosegold.client;

import net.igobyjake.witherrosegold.effect.FullSetEffects;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Client only: the crystal look of the worn armor.
 *  - Shine: the armor has a second layer (equipment/wither_rose_gold.json, texture wither_rose_gold_shine) holding
 *    only sparkle pixels; it's swapped through 16 frames (wither_rose_gold_shine_0..15.png, made by
 *    tools/make_shine_frames.py), so a glint sweeps across the crystal and pixels twinkle.
 *  - Shifting colour: the armor's tint drifts slowly between white (as painted), pink and violet.
 *  - Sparkles: players wearing the full set give off a few light magenta dust sparkles and the odd white glint.
 * Worn armor textures aren't on a texture atlas, so .mcmeta animation doesn't work for them; the frame is
 * picked here instead (NeoForge: IClientItemExtensions, Fabric: mixin/EquipmentLayerRendererMixin).
 */
public final class CrystalArmor {
    public static final int FRAMES = 16;
    private static final double MS_PER_FRAME = 100.0;          // 1.6 s per sweep
    private static final double COLOR_CYCLE_MS = 8000.0;       // white -> pink -> white -> violet -> white
    private static final int SPARKLE = 0xF5A9F0;

    private CrystalArmor() {}

    public static boolean ours(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(witherrosegold.MOD_ID);
    }

    /** The shine layer's texture for the current frame; any other texture is returned unchanged. */
    public static Identifier texture(Identifier tex) {
        String path = tex.getPath();
        if (!path.endsWith("wither_rose_gold_shine.png")) return tex;
        int frame = (int) ((System.currentTimeMillis() / MS_PER_FRAME) % FRAMES);
        return Identifier.fromNamespaceAndPath(tex.getNamespace(), path.replace("_shine.png", "_shine_" + frame + ".png"));
    }

    /** Multiplies the layer colour by a slowly drifting tint (colour -1 = untinted white). */
    public static int tint(ItemStack stack, int color) {
        if (color == 0 || !ours(stack)) return color;
        double t = (System.currentTimeMillis() % (long) COLOR_CYCLE_MS) / COLOR_CYCLE_MS * Math.PI * 2;
        float pink = (float) Math.max(0, Math.sin(t)), violet = (float) Math.max(0, -Math.sin(t));
        int r = (int) (255 - 10 * violet), g = (int) (255 - 40 * pink - 38 * violet), b = (int) (255 - 18 * pink);
        int base = color == -1 ? 0xFFFFFFFF : color;
        int a = base >>> 24;
        int rr = ((base >> 16) & 0xFF) * r / 255, gg = ((base >> 8) & 0xFF) * g / 255, bb = (base & 0xFF) * b / 255;
        return a << 24 | rr << 16 | gg << 8 | bb;
    }

    /** Every client tick: sparkles around players (you included) wearing the full set within 32 blocks. */
    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        RandomSource rnd = mc.level.getRandom();
        for (Player p : mc.level.players()) {
            if (p.distanceToSqr(mc.player) > 32 * 32 || p.isInvisible() || !FullSetEffects.hasFullSet(p)) continue;
            if (p == mc.player && mc.options.getCameraType().isFirstPerson() && rnd.nextFloat() < 0.6F) continue;   // fewer in your face
            if (rnd.nextFloat() < 0.3F) {
                double x = p.getX() + (rnd.nextDouble() - 0.5) * p.getBbWidth() * 1.3;
                double y = p.getY() + rnd.nextDouble() * p.getBbHeight();
                double z = p.getZ() + (rnd.nextDouble() - 0.5) * p.getBbWidth() * 1.3;
                mc.level.addParticle(new DustParticleOptions(SPARKLE, Mth.randomBetween(rnd, 0.35F, 0.7F)), x, y, z, 0, 0.01, 0);
            }
            if (rnd.nextFloat() < 0.02F) {
                mc.level.addParticle(ParticleTypes.END_ROD, p.getX() + (rnd.nextDouble() - 0.5) * 0.6,
                        p.getY() + 0.4 + rnd.nextDouble() * 1.2, p.getZ() + (rnd.nextDouble() - 0.5) * 0.6, 0, 0.005, 0);
            }
        }
    }
}
