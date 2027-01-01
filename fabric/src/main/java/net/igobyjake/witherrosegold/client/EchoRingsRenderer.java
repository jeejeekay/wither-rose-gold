package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.igobyjake.witherrosegold.entity.EchoRingsEntity;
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

/** Draws EchoRingsEntity (not with the "emissive" type: shader packs turn that into glaring white) with the game's own pictures of the warden's sonic boom, from the first hollow one on. */
public class EchoRingsRenderer extends EntityRenderer<EchoRingsEntity, EchoRingsRenderer.State> {
    private static final int FIRST = 10, PICTURES = 5;   // sonic_boom_10 .. 14
    private static final Identifier[] RINGS = new Identifier[PICTURES];
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float ALPHA = 0.6F;
    /** Nearer to the eye than this a ring isn't drawn; it is all there from CLEAR + 3 blocks on. */
    private static final double CLEAR = 1.5;

    static {
        for (int i = 0; i < PICTURES; i++) RINGS[i] = Identifier.withDefaultNamespace("textures/particle/sonic_boom_" + (FIRST + i) + ".png");
    }

    public static class State extends EntityRenderState {
        float age, length, size;
        Vec3 at = Vec3.ZERO, forward = Vec3.ZERO, right = Vec3.ZERO, up = Vec3.ZERO;
    }

    public EchoRingsRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected boolean affectedByCulling(EchoRingsEntity entity) {
        return false;
    }

    @Override
    public void extractRenderState(EchoRingsEntity rings, State state, float partial) {
        super.extractRenderState(rings, state, partial);
        state.age = rings.tickCount - 1 + partial;
        state.length = rings.length();
        state.size = rings.size();
        state.at = rings.position();
        state.forward = rings.getLookAngle();
        Vec3 side = state.forward.cross(new Vec3(0.0, 1.0, 0.0));
        state.right = side.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        state.up = state.right.cross(state.forward);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 eye = camera.pos.subtract(state.at);
        int rings = (int) (state.length / EchoRingsEntity.SPACING) + 1;
        for (int i = 0; i < rings; i++) {
            float t = (state.age - i * EchoRingsEntity.DELAY) / EchoRingsEntity.RING_TICKS;
            if (t < 0.0F || t >= 1.0F) continue;
            Vec3 middle = state.forward.scale(i * EchoRingsEntity.SPACING);
            float near = (float) Mth.clamp((eye.distanceTo(middle) - CLEAR) / 3.0, 0.0, 1.0), alpha = ALPHA * (1.0F - t * t) * near;
            if (alpha < 0.03F) continue;
            float open = 1.0F - (1.0F - t) * (1.0F - t), size = state.size * (0.45F + 0.55F * open);
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(RINGS[(int) (t * PICTURES)]), (at, buffer) -> {
                Vec3 u = state.right.scale(size), v = state.up.scale(-size), from = middle.subtract(u.scale(0.5)).subtract(v.scale(0.5));
                vertex(at, buffer, from, 0.0F, 0.0F, alpha);
                vertex(at, buffer, from.add(v), 0.0F, 1.0F, alpha);
                vertex(at, buffer, from.add(v).add(u), 1.0F, 1.0F, alpha);
                vertex(at, buffer, from.add(u), 1.0F, 0.0F, alpha);
            });
        }
    }

    private static void vertex(PoseStack.Pose at, VertexConsumer buffer, Vec3 p, float u, float v, float alpha) {
        buffer.addVertex(at, (float) p.x, (float) p.y, (float) p.z).setColor(255, 255, 255, Math.round(alpha * 255.0F)).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(at, 0.0F, 1.0F, 0.0F);
    }
}
