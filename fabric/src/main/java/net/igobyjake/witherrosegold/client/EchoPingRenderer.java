package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.igobyjake.witherrosegold.entity.EchoPingEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws a ping (client/EchoPing). The wave: squares of 4 by 4 pixels on the surfaces it is just running over, dense at
 * its front and crumbling away behind it. The ores: their outer faces, through everything (the same way the game draws
 * names through walls), farthest first. Pictures: textures/entity/echo_ping_wave.png and echo_ping_ore.png.
 */
public class EchoPingRenderer extends EntityRenderer<EchoPingEntity, EchoPingRenderer.State> {
    private static final Identifier WAVE = Identifier.fromNamespaceAndPath("witherrosegold", "textures/entity/echo_ping_wave.png");
    private static final Identifier ORE = Identifier.fromNamespaceAndPath("witherrosegold", "textures/entity/echo_ping_ore.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    /** How bright each side of an ore is: down, up, north, south, west, east (the game's own shading, softened). */
    private static final float[] SIDES = {0.66F, 1.0F, 0.86F, 0.86F, 0.76F, 0.76F};
    /** Each side's corner, and the directions across and along it. */
    private static final float[][] CORNER = {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 0, 0}, {1, 0, 0}};
    private static final float[][] ACROSS = {{1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {1, 0, 0}, {0, 0, 1}, {0, 0, 1}};
    private static final float[][] ALONG = {{0, 0, 1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}, {0, 1, 0}, {0, 1, 0}};

    public static class State extends EntityRenderState {
        EchoPing ping;
        float partial;
    }

    public EchoPingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected boolean affectedByCulling(EchoPingEntity entity) {
        return false;
    }

    @Override
    public void extractRenderState(EchoPingEntity entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.ping = EchoPing.current();
        state.partial = partial;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        EchoPing ping = state.ping;
        if (ping == null) return;
        float partial = state.partial;
        double front = Mth.lerp(partial, ping.frontBefore, ping.front);
        Vec3 eye = camera.pos.subtract(ping.center);
        if (front < ping.faces.length + 6) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(WAVE), (at, buffer) -> wave(ping, front, eye, at, buffer));
        if (!ping.ores.isEmpty()) collector.submitCustomGeometry(pose, RenderTypes.textSeeThrough(ORE), (at, buffer) -> ores(ping, ping.age + partial, eye, at, buffer));
    }

    // ---- The wave ----

    private static void wave(EchoPing ping, double front, Vec3 eye, PoseStack.Pose at, VertexConsumer buffer) {
        float wide = 1.0F + (float) front * 0.03F, back = 5.0F * wide, ends = 1.0F - Math.clamp(((float) front - 15.0F) / 8.0F, 0.0F, 1.0F);
        if (ends <= 0.0F) return;
        int from = Math.max(0, (int) (front - back) - 1), to = Math.min(ping.faces.length - 1, (int) front + 1);
        for (int ring = from; ring <= to; ring++) for (int face : ping.faces[ring]) {
            int x = (face & 255) - 128, y = (face >> 8 & 255) - 128, z = (face >> 16 & 255) - 128, side = face >> 24;
            Direction d = Direction.from3DDataValue(side);
            // turned away from the eye: the game's depth would hide most of these anyway
            if ((eye.x - x) * d.getStepX() + (eye.y - y) * d.getStepY() + (eye.z - z) * d.getStepZ() < 0.5) continue;
            float[] c = CORNER[side], u = ACROSS[side], v = ALONG[side];
            float cx = x - 0.5F + c[0] + d.getStepX() * 0.012F, cy = y - 0.5F + c[1] + d.getStepY() * 0.012F, cz = z - 0.5F + c[2] + d.getStepZ() * 0.012F;
            for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) {
                float a = (i + 0.5F) / 4, b = (j + 0.5F) / 4, px = cx + u[0] * a + v[0] * b, py = cy + u[1] * a + v[1] * b, pz = cz + u[2] * a + v[2] * b;
                float behind = (float) front - Mth.sqrt(px * px + py * py + pz * pz);
                if (behind < 0.0F) continue;
                float glow = (float) Math.exp(-behind / (1.1F * wide)), echo = (behind - 3.4F * wide) / (0.6F * wide), tail = glow + 0.45F * (float) Math.exp(-echo * echo);
                if (grain(x * 4 + i, y * 4 + j, z * 4 + side) > tail * 1.25F) continue;
                float alpha = Math.min(0.65F, 0.2F + 0.6F * tail) * ends;   // never solid
                // light turquoise at the front, then darker; not white, which shader packs turn into glare
                int r = (int) Mth.lerp(glow, 10, 92), g = (int) Mth.lerp(glow, 120, 212), bl = (int) Mth.lerp(glow, 134, 204);
                float s = 0.25F, x0 = cx + (u[0] * i + v[0] * j) * s, y0 = cy + (u[1] * i + v[1] * j) * s, z0 = cz + (u[2] * i + v[2] * j) * s;
                int argb = Math.round(alpha * 255) << 24 | r << 16 | g << 8 | bl;
                float u0 = i * s, v0 = j * s;
                solid(at, buffer, x0, y0, z0, argb, u0, v0);
                solid(at, buffer, x0 + v[0] * s, y0 + v[1] * s, z0 + v[2] * s, argb, u0, v0 + s);
                solid(at, buffer, x0 + (u[0] + v[0]) * s, y0 + (u[1] + v[1]) * s, z0 + (u[2] + v[2]) * s, argb, u0 + s, v0 + s);
                solid(at, buffer, x0 + u[0] * s, y0 + u[1] * s, z0 + u[2] * s, argb, u0 + s, v0);
            }
        }
    }

    private static float grain(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 1274126177;
        h = (h ^ h >>> 13) * 1103515245;
        return ((h ^ h >>> 16) & 0xFFFF) / 65536.0F;
    }

    private static void solid(PoseStack.Pose at, VertexConsumer buffer, float x, float y, float z, int argb, float u, float v) {
        buffer.addVertex(at, x, y, z).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(at, 0.0F, 1.0F, 0.0F);
    }

    // ---- The ores ----

    private static void ores(EchoPing ping, float age, Vec3 eye, PoseStack.Pose at, VertexConsumer buffer) {
        List<EchoPing.Ore> shown = new ArrayList<>();
        for (EchoPing.Ore ore : ping.ores) if (ore.lit >= 0 && !ore.mined && ore.sides != 0) shown.add(ore);
        double ex = eye.x + ping.center.x - 0.5, ey = eye.y + ping.center.y - 0.5, ez = eye.z + ping.center.z - 0.5;
        // Nothing hides anything here, so the far ones have to be drawn first.
        shown.sort((a, b) -> Double.compare(square(b, ex, ey, ez), square(a, ex, ey, ez)));
        for (EchoPing.Ore ore : shown) {
            float t = age - ore.lit, flash = 1.0F - Math.clamp(t / EchoPing.FLASH_TICKS, 0.0F, 1.0F);
            flash *= flash;
            float fade = 1.0F - Math.clamp((t - EchoPing.GLOW_TICKS) / EchoPing.FADE_TICKS, 0.0F, 1.0F);
            float alpha = fade * Math.min(1.0F, t / 1.5F + 0.2F) * (0.90F + 0.10F * Mth.sin(age * 0.18F - ore.distance * 0.5F)) * (1.0F - 0.25F * ore.distance / EchoPing.RANGE);
            if (alpha < 0.1F) continue;
            // pops out a little as the wave comes by
            float grow = 0.10F * flash + 0.002F, x = (float) (ore.x - ping.center.x), y = (float) (ore.y - ping.center.y), z = (float) (ore.z - ping.center.z);
            for (int side = 0; side < 6; side++) {
                if ((ore.sides & 1 << side) == 0) continue;
                Direction d = Direction.from3DDataValue(side);
                if ((ex - ore.x) * d.getStepX() + (ey - ore.y) * d.getStepY() + (ez - ore.z) * d.getStepZ() < 0.5) continue;
                float light = SIDES[side];
                int r = mix(ore.color >> 16 & 255, light, flash, 220), g = mix(ore.color >> 8 & 255, light, flash, 255), b = mix(ore.color & 255, light, flash, 250);
                int argb = Math.round(alpha * 255) << 24 | r << 16 | g << 8 | b;
                // Down, south and west need the other way round: this type doesn't draw the back of anything.
                boolean other = side == 0 || side == 3 || side == 4;
                float[] c = CORNER[side], u = other ? ALONG[side] : ACROSS[side], v = other ? ACROSS[side] : ALONG[side];
                float size = 1.0F + 2 * grow;
                float x0 = x + c[0] * size - grow, y0 = y + c[1] * size - grow, z0 = z + c[2] * size - grow;
                corner(at, buffer, x0, y0, z0, argb, 0, 0);
                corner(at, buffer, x0 + v[0] * size, y0 + v[1] * size, z0 + v[2] * size, argb, 0, 1);
                corner(at, buffer, x0 + (u[0] + v[0]) * size, y0 + (u[1] + v[1]) * size, z0 + (u[2] + v[2]) * size, argb, 1, 1);
                corner(at, buffer, x0 + u[0] * size, y0 + u[1] * size, z0 + u[2] * size, argb, 1, 0);
            }
        }
    }

    private static double square(EchoPing.Ore o, double x, double y, double z) {
        return Mth.square(o.x - x) + Mth.square(o.y - y) + Mth.square(o.z - z);
    }

    private static int mix(int color, float light, float flash, int white) {
        return (int) Mth.lerp(flash * 0.8F, color * light, white);
    }

    private static void corner(PoseStack.Pose at, VertexConsumer buffer, float x, float y, float z, int argb, float u, float v) {
        buffer.addVertex(at, x, y, z).setColor(argb).setUv(u, v).setLight(FULL_BRIGHT);
    }
}
