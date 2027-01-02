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
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The petal slash. A crescent of flat petals (one picture, rose_petal.png), tilted and spun exactly as Quicreate's
 * SwordBeamRenderer does with the master sword's beam: Jake tuned that one, so don't change the order of the turns or
 * the signs, both decide which way it tilts and spins. It is drawn twice, the two leaning SPLIT toward and away from the
 * thrower. Where it strikes, the same petals fan round into a flower facing the thrower, which then bursts apart.
 *
 * All numbers below are the sliders of Jake's "Petal slash motion lab" page, in its order; the page does the same maths.
 */
public class RoseSlashRenderer extends EntityRenderer<RoseSlashEntity, RoseSlashRenderer.State> {
    private static final Identifier PETAL = Identifier.fromNamespaceAndPath("witherrosegold", "textures/entity/rose_petal.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private static final float PITCH = -19.0F;         // 0 = lying flat along the flight path, -90 = facing the thrower
    private static final float YAW = 0.0F;
    private static final float ROLL = -59.0F;
    private static final float SPIN = -90.0F;          // degrees per tick; negative turns the other way
    private static final float HALF_SIZE = 0.75F;      // blocks
    private static final float SPLIT = 1.0F;           // degrees between each blade and the middle
    private static final float HIDE_UNTIL = 1.4F;      // ticks; not drawn while it is still in the thrower's face

    /** Close to the eye the petals are see-through, so they don't dazzle at night (Jake). Each one this much; they overlap, so together it is about half. */
    private static final float NEAR_ALPHA = 0.3F;
    private static final float NEAR = 3.5F, FAR = 7.0F;   // blocks from the eye: up to the first as above, solid from the second

    private static final int PETALS = 11;               // at least 5
    private static final float SPACING = 25.0F;        // degrees from one to the next
    private static final float LENGTH = 0.62F, WIDTH = 0.5F;   // of the middle ones, as a part of HALF_SIZE
    private static final float TAPER = 0.25F;          // how much smaller they get toward the ends

    private static final float ASSEMBLE = 1.0F, HOLD = 1.0F, BURST = 10.0F;   // ticks; together RoseSlashEntity.BURST_TICKS
    private static final float FLY_OUT = 1.0F;         // blocks
    private static final float OUTER = 0.7F, INNER = 0.5F;   // length of the flower's five outer petals, and of the rest
    private static final float FLOWER_SPIN = 30.0F;   // degrees per tick
    private static final float TUMBLE = 40.0F;         // degrees per tick, each petal for itself as it flies out

    /** Where each petal of the crescent goes in the flower: its angle, and whether it is one of the outer five. */
    private static final float[] SLOT = new float[PETALS];
    private static final boolean[] OUTSIDE = new boolean[PETALS];

    static {
        // The five in the middle of the crescent are the large ones, so they make the outside.
        int first = (PETALS - 5) / 2, inside = 0;
        for (int i = 0; i < PETALS; i++) {
            OUTSIDE[i] = i >= first && i < first + 5;
            SLOT[i] = OUTSIDE[i] ? (i - first - 2) * 72.0F : (inside++ - (PETALS - 6) / 2.0F) * 360.0F / (PETALS - 5) + 36.0F;
        }
    }

    public static class State extends EntityRenderState {
        float age;
        float burst;   // below 0 = flying
        float height;
        Vec3 heading = Vec3.ZERO;
    }

    public RoseSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** The petals fly farther than the entity is large. */
    @Override
    protected boolean affectedByCulling(RoseSlashEntity slash) {
        return false;
    }

    @Override
    public void extractRenderState(RoseSlashEntity slash, State state, float partial) {
        super.extractRenderState(slash, state, partial);
        state.burst = slash.burstAge() < 0 ? -1.0F : slash.burstAge() + partial;
        state.age = slash.burstAge() < 0 ? slash.tickCount - 1 + partial : slash.tickCount - slash.burstAge();   // ticks of flight drawn so far
        state.height = slash.getBbHeight();
        state.heading = slash.heading();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Vec3 dir = state.heading;
        Matrix4f flight = new Matrix4f().translate(0.0F, state.height / 2, 0.0F)
                .rotateY((float) Mth.atan2(dir.x, dir.z))
                .rotateX((float) -Math.asin(Math.clamp(dir.y, -1.0, 1.0)));   // +z is now the flight path
        float age = state.age, burst = state.burst;
        Vector3f eye = camera.pos.subtract(state.x, state.y, state.z).toVector3f();
        if (burst >= 0.0F) {
            if (burst < ASSEMBLE + HOLD + BURST) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PETAL), (last, buffer) -> flower(flight, last, buffer, eye, age, burst));
            return;
        }
        if (age < HIDE_UNTIL - 1) return;
        float size = HALF_SIZE * Math.clamp(0.45F + age * 0.25F, 0.0F, 1.0F);
        float fade = Math.clamp((RoseSlashEntity.LIFETIME - age) / 3.0F, 0.0F, 1.0F);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(PETAL), (last, buffer) -> {
            crescent(new Matrix4f(flight).rotate(tilt(-SPLIT, age)), last, buffer, eye, size, fade);
            crescent(new Matrix4f(flight).rotate(tilt(SPLIT, age)), last, buffer, eye, size, fade);
        });
    }

    /** The master sword beam's turns. */
    private static Quaternionf tilt(float lean, float age) {
        return new Quaternionf().rotateX(rad(lean)).rotateY(rad(YAW)).rotateZ(rad(ROLL)).rotateX(rad(PITCH)).rotateY(rad(-SPIN * age));
    }

    // ---- One petal's place in the crescent ----

    private static float angle(int i) {
        return (i - (PETALS - 1) / 2.0F) * SPACING;
    }

    private static float scale(int i) {
        return (float) Math.pow(Math.max(0.3F, Mth.cos(rad(angle(i) * 0.8F))), TAPER);
    }

    private static void crescent(Matrix4f disc, PoseStack.Pose last, VertexConsumer buffer, Vector3f eye, float size, float alpha) {
        for (int i = 0; i < PETALS; i++) {
            float length = LENGTH * size * scale(i);
            petal(new Matrix4f(disc).rotateY(rad(-angle(i))).translate(0.0F, above(i), length / 2 - size * 0.97F), last, buffer, eye, WIDTH * size * scale(i) / 2, length / 2, alpha);
        }
    }

    /** Every other one lies on top of its neighbours. Just enough that they don't flicker through each other. */
    private static float above(int i) {
        return 0.001F * i + (i % 2 == 0 ? 0.0F : 0.008F);
    }

    private static void flower(Matrix4f flight, PoseStack.Pose last, VertexConsumer buffer, Vector3f eye, float age, float t) {
        float in = 1.0F - Math.clamp(t / ASSEMBLE, 0.0F, 1.0F), e = 1.0F - in * in * in;                       // 0 = still the crescent, 1 = the flower
        float x = Math.clamp((t - ASSEMBLE - HOLD) / BURST, 0.0F, 1.0F), fly = 1.0F - (float) Math.pow(1.0F - x, 2.4);   // 0 = the flower, 1 = all gone
        float pop = (1.0F + 0.25F * Mth.sin(Mth.PI * (1.0F - in))) * (1.0F - 0.35F * x), alpha = Math.clamp((1.0F - x) * 1.8F, 0.0F, 1.0F);
        Quaternionf facing = new Quaternionf().rotateX(rad(-90.0F)).rotateY(rad(FLOWER_SPIN * t * (1.0F - 0.35F * t / (ASSEMBLE + HOLD + BURST))));
        Matrix4f disc = new Matrix4f(flight).translate(0.0F, 0.0F, -0.3F * e).rotate(tilt(0.0F, age).slerp(facing, e));
        for (int i = 0; i < PETALS; i++) {
            boolean outside = OUTSIDE[i];
            float from = angle(i), turn = Mth.wrapDegrees(SLOT[i] - from), a = from + turn * e, size = outside ? OUTER : INNER;
            float length = LENGTH * HALF_SIZE * scale(i), halfLength = Mth.lerp(e, length, size) / 2 * pop, halfWidth = Mth.lerp(e, WIDTH * HALF_SIZE * scale(i) / 2, size * 0.47F) * pop;
            float out = Mth.lerp(e, HALF_SIZE * 0.97F - length / 2, size * (outside ? 0.56F : 0.4F)) + fly * FLY_OUT * (outside ? 1.0F : 0.72F);
            float up = (outside ? 0.0F : 0.05F) * e + above(i) + fly * 0.15F * (i % 3);
            float over = TUMBLE * x * BURST * (i % 2 == 0 ? -0.8F : 1.0F), round = 18.0F * x * BURST * (i % 2 == 0 ? -1.0F : 1.0F);
            petal(new Matrix4f(disc).rotateY(rad(-a)).translate(0.0F, up, -out).rotateX(rad(over)).rotateY(rad(round)), last, buffer, eye, halfWidth, halfLength, alpha);
        }
    }

    /** Lies flat, its tip toward -z. */
    private static void petal(Matrix4f at, PoseStack.Pose last, VertexConsumer buffer, Vector3f eye, float w, float l, float solid) {
        // The game lights the back of anything as if it faced down, which made petals go dark as they turned over. So the
        // corners go round the other way when the eye is below: what is seen is always the front.
        Vector3f middle = at.getTranslation(new Vector3f()), up = at.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
        float alpha = solid * Mth.lerp(Math.clamp((eye.distance(middle) - NEAR) / (FAR - NEAR), 0.0F, 1.0F), NEAR_ALPHA, 1.0F);
        float side = up.dot(eye.sub(middle, new Vector3f())) < 0.0F ? -1.0F : 1.0F;
        vertex(at, last, buffer, -w * side, -l, side < 0.0F ? 1.0F : 0.0F, 0.0F, alpha);
        vertex(at, last, buffer, -w * side, l, side < 0.0F ? 1.0F : 0.0F, 1.0F, alpha);
        vertex(at, last, buffer, w * side, l, side < 0.0F ? 0.0F : 1.0F, 1.0F, alpha);
        vertex(at, last, buffer, w * side, -l, side < 0.0F ? 0.0F : 1.0F, 0.0F, alpha);
    }

    private static void vertex(Matrix4f at, PoseStack.Pose last, VertexConsumer buffer, float x, float z, float u, float v, float alpha) {
        Vector3f p = at.transformPosition(new Vector3f(x, 0.0F, z));
        // Lit as if facing straight up whatever its angle, so the glow doesn't flicker as it turns.
        buffer.addVertex(last, p.x, p.y, p.z).setColor(255, 255, 255, Math.round(alpha * 255.0F)).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(last, 0.0F, 1.0F, 0.0F);
    }

    private static float rad(float degrees) {
        return (float) Math.toRadians(degrees);
    }
}
