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

/** A thrown piezoshard: tumbles over itself along its way, round a slightly tilted axis, instead of always facing you like a snowball. */
public class PiezoshardRenderer extends ThrownItemRenderer<PiezoshardEntity> {
    private static final float TUMBLE = 36.0F;   // degrees per tick, head over heels
    private static final float TILT = 25.0F;     // degrees; how far that axis leans to the side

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
        Quaternionf turn = new Quaternionf().rotateY(s.way).rotateZ((float) Math.toRadians(TILT)).rotateX((float) Math.toRadians(TUMBLE * s.age));
        pose.pushPose();
        pose.mulPose(turn.mul(new Quaternionf(camera.orientation).conjugate()));   // the game turns it toward the camera next: undo that beforehand
        super.submit(state, pose, collector, camera);
        pose.popPose();
    }
}
