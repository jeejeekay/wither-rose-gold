package net.igobyjake.witherrosegold.client;

import net.igobyjake.witherrosegold.effect.FullSetEffects;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Client only: the crystal look of the worn armor.
 *  - Shine: the armor has two extra layers (equipment/wither_rose_gold.json) holding only sparkle pixels, made by
 *    tools/make_shine_frames.py. "glint": a band sweeps across the crystal facets over 2.4 s, once every 8 s.
 *    "twinkle": scattered pixels slowly brighten and fade (16 frames, 0.15 s each).
 *  - Shifting colour: the armor's tint drifts slowly between white (as painted), pink and violet.
 *  - Glints: players wearing the full set give off the odd white end-rod glint.
 * Worn armor textures aren't on a texture atlas, so .mcmeta animation doesn't work for them; the frame is
 * picked here instead (NeoForge: IClientItemExtensions, Fabric: mixin/EquipmentLayerRendererMixin).
 */
public final class CrystalArmor {
    private static final int GLINT_FRAMES = 24;               // + frame 24 = empty, between sweeps
    private static final long GLINT_FRAME_MS = 100;            // 2.4 s sweep
    private static final long GLINT_CYCLE_MS = 8000;           // one sweep every 8 s
    private static final int TWINKLE_FRAMES = 16;
    private static final long TWINKLE_FRAME_MS = 150;
    private static final double COLOR_CYCLE_MS = 8000.0;       // white -> pink -> white -> violet -> white

    private CrystalArmor() {}

    public static boolean ours(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(witherrosegold.MOD_ID);
    }

    /** The glint / twinkle layer's texture for the current frame; any other texture is returned unchanged. */
    public static Identifier texture(Identifier tex) {
        String path = tex.getPath();
        long now = System.currentTimeMillis();
        int frame;
        String layer;
        if (path.endsWith("wither_rose_gold_glint.png")) {
            long t = now % GLINT_CYCLE_MS;
            frame = t < GLINT_FRAMES * GLINT_FRAME_MS ? (int) (t / GLINT_FRAME_MS) : GLINT_FRAMES;
            layer = "_glint";
        } else if (path.endsWith("wither_rose_gold_twinkle.png")) {
            frame = (int) ((now / TWINKLE_FRAME_MS) % TWINKLE_FRAMES);
            layer = "_twinkle";
        } else {
            return tex;
        }
        return Identifier.fromNamespaceAndPath(tex.getNamespace(), path.replace(layer + ".png", layer + "_" + frame + ".png"));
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

    /** Every client tick: the odd white glint around players (you included) wearing the full set within 32 blocks. */
    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        RandomSource rnd = mc.level.getRandom();
        for (Player p : mc.level.players()) {
            if (p.distanceToSqr(mc.player) > 32 * 32 || p.isInvisible() || !FullSetEffects.hasFullSet(p)) continue;
            if (rnd.nextFloat() < 0.02F) {
                mc.level.addParticle(ParticleTypes.END_ROD, p.getX() + (rnd.nextDouble() - 0.5) * 0.6,
                        p.getY() + 0.4 + rnd.nextDouble() * 1.2, p.getZ() + (rnd.nextDouble() - 0.5) * 0.6, 0, 0.005, 0);
            }
        }
    }
}
