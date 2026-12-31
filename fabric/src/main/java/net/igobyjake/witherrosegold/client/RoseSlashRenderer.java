package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.igobyjake.witherrosegold.entity.RoseSlashEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the petal slash: two rows of petals in a crescent that lies in a tilted disc and spins round its middle (tilt
 * and spin from Quicreate's master sword beam), with two fading copies trailing the spin. When it bursts: a rose
 * facing the thrower that pops open while it turns, and its outline running out ahead of it.
 * Pictures: textures/entity/rose_slash_petal.png, rose_slash_rose.png, rose_slash_ring.png.
 */
public class RoseSlashRenderer extends EntityRenderer<RoseSlashEntity, RoseSlashRenderer.State> {
    private static final Identifier PETAL = texture("petal"), ROSE = texture("rose"), RING = texture("ring");
    private static final int FULL_BRIGHT = 0xF000F0;

    private static final float SIZE = 1.15F;                              // blocks from the middle to the petals' tips, about
    private static final double SPIN = Math.toRadians(-90.0);             // per tick
    private static final double PITCH = Math.toRadians(-19.0);            // the disc's tilt: 0 = flat along the flight
    private static final double ROLL = Math.toRadians(-59.0);
    private static final float[] TRAIL = {1.0F, 0.38F, 0.16F};            // the crescent and its copies, 30 degrees apart

    public static class State extends EntityRenderState {
        float age;
        float burst;   // below 0 = flying
        Vec3 forward = Vec3.ZERO, right = Vec3.ZERO, up = Vec3.ZERO;
    }

    public RoseSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("witherrosegold", "textures/entity/rose_slash_" + name + ".png");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RoseSlashEntity slash, State state, float partial) {
        super.extractRenderState(slash, state, partial);
        state.age = slash.tickCount - 1 + partial;
        state.burst = slash.burstAge() < 0 ? -1.0F : slash.burstAge() + partial;
        state.forward = slash.heading();
        Vec3 side = state.forward.cross(new Vec3(0.0, 1.0, 0.0));
        state.right = side.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        state.up = state.right.cross(state.forward);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.burst >= 0.0F) {
            float t = state.burst, left = RoseSlashEntity.BURST_TICKS - t;
            if (left <= 0.0F) return;
            float open = 1.0F - Mth.clamp(t / 2.2F, 0.0F, 1.0F), turn = -t * 1.1F + t * t * 0.09F;
            open = 1.0F - open * open * open;
            float size = 0.7F + 1.9F * open, ring = 0.7F + 2.7F * open, alpha = Math.min(1.0F, left / 2.0F);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(ROSE), (at, buffer) -> facing(state, at, buffer, 0.0, size, turn, alpha));
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(RING), (at, buffer) -> facing(state, at, buffer, -0.03, ring, -turn, alpha * 0.6F));
        } else if (state.age >= 0.4F) {   // not while it is still in the thrower's face
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PETAL), (at, buffer) -> {
                float size = SIZE * Math.min(1.0F, 0.5F + 0.3F * state.age);
                float fade = Mth.clamp((RoseSlashEntity.LIFETIME - state.age) / 2.0F, 0.0F, 1.0F);
                for (int i = 0; i < TRAIL.length; i++) crescent(state, at, buffer, SPIN * state.age + Math.toRadians(30.0) * i, size, TRAIL[i] * fade);
            });
        }
    }

    /** A square picture across the flight, turned by {@code turn}. */
    private static void facing(State s, PoseStack.Pose at, VertexConsumer buffer, double forward, float size, float turn, float alpha) {
        Vec3 u = s.right.scale(Math.cos(turn)).add(s.up.scale(Math.sin(turn))).scale(size);
        Vec3 v = s.right.scale(Math.sin(turn)).subtract(s.up.scale(Math.cos(turn))).scale(size);
        quad(at, buffer, s.forward.scale(forward).subtract(u.scale(0.5)).subtract(v.scale(0.5)), u, v, alpha);
    }

    private static void crescent(State s, PoseStack.Pose at, VertexConsumer buffer, double spin, float size, float alpha) {
        for (int row = 1; row >= 0; row--) {
            int petals = 9 - row;
            double lift = row == 0 ? 0.32 : -0.24, inner = (row == 0 ? 0.50 : 0.44) * size;
            for (int i = 0; i < petals; i++) {
                double a = (i - (petals - 1) / 2.0) * 0.30, k = Math.pow(Math.cos(a * 0.92), 0.6);
                double x = Math.sin(a + spin), z = Math.cos(a + spin), width = 0.50 * size * k, length = (row == 0 ? 0.56 : 0.515) * size * k;
                Vec3 out = world(s, x * length, lift * length, z * length);
                Vec3 side = world(s, z * width, (i % 2 == 0 ? -0.10 : 0.10) * width, -x * width);
                Vec3 tip = world(s, x * inner, 0.0, z * inner).add(out).subtract(side.scale(0.5));
                quad(at, buffer, tip, side, out.scale(-1.0), alpha);
            }
        }
    }

    /** From the tilted disc (x, z in it, y out of it) to the world. */
    private static Vec3 world(State s, double x, double y, double z) {
        double y1 = y * Math.cos(PITCH) - z * Math.sin(PITCH), z1 = y * Math.sin(PITCH) + z * Math.cos(PITCH);
        double x2 = x * Math.cos(ROLL) - y1 * Math.sin(ROLL), y2 = x * Math.sin(ROLL) + y1 * Math.cos(ROLL);
        return s.right.scale(x2).add(s.up.scale(y2)).add(s.forward.scale(z1));
    }

    /** {@code from} = the picture's top left corner, u along its width, v down its height. */
    private static void quad(PoseStack.Pose at, VertexConsumer buffer, Vec3 from, Vec3 u, Vec3 v, float alpha) {
        vertex(at, buffer, from, 0.0F, 0.0F, alpha);
        vertex(at, buffer, from.add(v), 0.0F, 1.0F, alpha);
        vertex(at, buffer, from.add(v).add(u), 1.0F, 1.0F, alpha);
        vertex(at, buffer, from.add(u), 1.0F, 0.0F, alpha);
    }

    private static void vertex(PoseStack.Pose at, VertexConsumer buffer, Vec3 p, float u, float v, float alpha) {
        // Lit as if facing up whatever its angle, so it doesn't flicker as it turns.
        buffer.addVertex(at, (float) p.x, (float) p.y, (float) p.z).setColor(255, 255, 255, Math.round(alpha * 255.0F)).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(at, 0.0F, 1.0F, 0.0F);
    }
}
