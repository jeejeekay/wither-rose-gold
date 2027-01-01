package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.igobyjake.witherrosegold.entity.PiezoshardEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** A thrown piezoshard: stands at an angle to its way and spins like a wheel, instead of always facing you like a snowball. Jake's numbers. */
public class PiezoshardRenderer extends ThrownItemRenderer<PiezoshardEntity> {
    private static final float TURNED = -55.0F;   // degrees; 0 = flat side toward the thrower, 90 = edge toward the thrower
    private static final float SPIN = -50.0F;     // degrees per tick, round its own middle
    private static final float SIZE = 0.35F;      // blocks across

    public static class State extends ThrownItemRenderState {
        float age, way;
    }

    public PiezoshardRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ThrownItemRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PiezoshardEntity shard, ThrownItemRenderState state, float partial) {
        super.extractRenderState(shard, state, partial);
        Vec3 motion = shard.getDeltaMovement();
        ((State) state).age = shard.tickCount + partial;
        ((State) state).way = (float) Mth.atan2(motion.x, motion.z);
    }

    @Override
    public void submit(ThrownItemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        State s = (State) state;
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotateY(s.way + (float) Math.toRadians(TURNED)).rotateZ((float) Math.toRadians(SPIN * s.age)));
        pose.scale(SIZE / 0.5F, SIZE / 0.5F, SIZE / 0.5F);   // the game draws it half a block across,
        pose.translate(0.0F, -0.125F, 0.0F);                 // and this far above its middle, which would make it wobble
        pose.mulPose(new Quaternionf(camera.orientation).conjugate());   // the game turns it toward the camera next: undo that beforehand
        super.submit(state, pose, collector, camera);
        pose.popPose();
    }
}
