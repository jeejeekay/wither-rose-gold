package net.igobyjake.witherrosegold.client;

import net.igobyjake.witherrosegold.entity.EchoPingEntity;
import net.igobyjake.witherrosegold.entity.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Client only: one ping of the Deep Rose Pickaxe, after Quicreate's Star Nose. A wave runs out from you over the ground
 * and walls and gathers speed; each ore it passes flashes, glows through the rock in its own color for a few seconds and
 * fades; the nearest veins send a sculk vibration back to you. Drawn by client/EchoPingRenderer with the game's own
 * ways of drawing only, so shader packs are no problem (the Star Nose's blue world needs a shader of its own: left out).
 *
 * The blocks are looked through once, when the ping starts. After that only the found ores are checked now and then, so
 * that a mined one goes dark.
 */
public final class EchoPing {
    public static final int RANGE = 24;
    /** The wave is drawn on surfaces this near; it has faded by then. */
    private static final int WAVE_RANGE = 22;
    /** How the wave sets out and gathers speed (the Star Nose's): 16 blocks after 17 ticks, 24 after 22. */
    private static final double SETS_OUT = 0.5, GATHERS = 0.08;
    static final int FLASH_TICKS = 7, GLOW_TICKS = 140, FADE_TICKS = 30;
    private static final int MOST_ORES = 1500, MOST_FACES = 16000, VIBRATIONS = 10;

    /** sides: one bit per Direction, set where the same ore doesn't go on. */
    static final class Ore {
        final int x, y, z, color;
        final float distance;
        int sides;
        int lit = -1;      // the ping's age when the wave came by
        boolean mined;

        Ore(int x, int y, int z, int color, float distance) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color;
            this.distance = distance;
        }
    }

    private static EchoPing current;

    final Vec3 center;
    final List<Ore> ores = new ArrayList<>();
    /** Surfaces for the wave, by whole blocks of distance: x, y, z (from the center block) and side, packed. */
    final int[][] faces = new int[WAVE_RANGE + 2][];
    private final ClientLevel level;
    private final Entity carrier;
    int age;
    double front, frontBefore;

    private EchoPing(ClientLevel level, Player player) {
        this.level = level;
        BlockPos feet = BlockPos.containing(player.getX(), player.getY() + 1.0, player.getZ());
        center = Vec3.atCenterOf(feet);
        findOres(feet);
        findFaces(feet);
        carrier = new EchoPingEntity(ModEntities.ECHO_PING.get(), level);
        carrier.setId(-0x65C40 - player.getRandom().nextInt(1 << 20));   // the server never gives out negative ids
        carrier.setPos(center.x, center.y, center.z);
        carrier.setOldPosAndRot();
        level.addEntity(carrier);
    }

    static EchoPing current() {
        return current;
    }

    /** The player used the pickaxe. */
    public static void start(Player player) {
        if (!(player.level() instanceof ClientLevel level) || player != Minecraft.getInstance().player) return;
        stop();
        current = new EchoPing(level, player);
        level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 1.3F, false);
        level.playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.6F, false);
    }

    private static void stop() {
        if (current != null) current.carrier.discard();
        current = null;
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null) OreColors.forget();
        if (current == null || mc.isPaused()) return;
        if (mc.level != current.level || mc.player == null || current.carrier.isRemoved() || !current.run(mc.player)) stop();
    }

    /** @return false when it is over. */
    private boolean run(Player player) {
        age++;
        frontBefore = front;
        front += Math.sqrt(SETS_OUT + GATHERS * front);
        int vibrations = 0;
        boolean shown = front < RANGE + 2;
        for (Ore ore : ores) {
            if (ore.lit < 0 && ore.distance <= front) {
                ore.lit = age;
                // The echo coming back: nearest ores first (the list is sorted), not two from the same spot.
                if (ore.distance < 16 && vibrations < 2 && sent < VIBRATIONS && apart(ore)) {
                    vibrations++;
                    sent++;
                    last.add(ore);
                    level.addParticle(new VibrationParticleOption(new EntityPositionSource(player, player.getEyeHeight() * 0.7F), 8 + (int) ore.distance),
                            true, true, ore.x + 0.5, ore.y + 0.5, ore.z + 0.5, 0.0, 0.0, 0.0);
                }
            }
            if (ore.lit < 0 || age - ore.lit < GLOW_TICKS + FADE_TICKS) shown = true;
            if ((age + ore.x) % 5 == 0 && !ore.mined && OreColors.of(level.getBlockState(new BlockPos(ore.x, ore.y, ore.z))) != ore.color) ore.mined = true;
        }
        return shown;
    }

    private int sent;
    private final List<Ore> last = new ArrayList<>();

    private boolean apart(Ore ore) {
        for (Ore o : last) if (Math.abs(o.x - ore.x) + Math.abs(o.y - ore.y) + Math.abs(o.z - ore.z) < 5) return false;
        return true;
    }

    private void findOres(BlockPos at) {
        int r = RANGE;
        for (int cx = at.getX() - r >> 4; cx <= at.getX() + r >> 4; cx++) for (int cz = at.getZ() - r >> 4; cz <= at.getZ() + r >> 4; cz++) {
            LevelChunk chunk = level.getChunk(cx, cz);
            LevelChunkSection[] sections = chunk.getSections();
            for (int sy = at.getY() - r >> 4; sy <= at.getY() + r >> 4; sy++) {
                int index = level.getSectionIndexFromSectionY(sy);
                if (index < 0 || index >= sections.length) continue;
                LevelChunkSection section = sections[index];
                if (section.hasOnlyAir() || !section.maybeHas(s -> OreColors.of(s) != 0)) continue;
                for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                    int color = OreColors.of(section.getBlockState(x, y, z));
                    if (color == 0) continue;
                    int wx = (cx << 4) + x, wy = (sy << 4) + y, wz = (cz << 4) + z;
                    double d = Math.sqrt(Mth.square(wx + 0.5 - center.x) + Mth.square(wy + 0.5 - center.y) + Mth.square(wz + 0.5 - center.z));
                    if (d <= r) ores.add(new Ore(wx, wy, wz, color, (float) d));
                }
            }
        }
        ores.sort((a, b) -> Float.compare(a.distance, b.distance));
        if (ores.size() > MOST_ORES) ores.subList(MOST_ORES, ores.size()).clear();
        for (Ore ore : ores) for (Direction side : Direction.values()) {
            BlockPos next = new BlockPos(ore.x + side.getStepX(), ore.y + side.getStepY(), ore.z + side.getStepZ());
            if (OreColors.of(level.getBlockState(next)) != ore.color) ore.sides |= 1 << side.get3DDataValue();
        }
    }

    private void findFaces(BlockPos at) {
        int r = WAVE_RANGE, n = 2 * r + 1, count = 0;
        boolean[] solid = new boolean[n * n * n], open = new boolean[n * n * n];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = -r; y <= r; y++) {
            if (x * x + y * y + z * z > r * r) continue;
            BlockState s = level.getBlockState(p.set(at.getX() + x, at.getY() + y, at.getZ() + z));
            int i = ((x + r) * n + z + r) * n + y + r;
            if (s.isSolidRender()) solid[i] = true;
            else open[i] = true;
        }
        int[] sizes = new int[faces.length];
        for (int i = 0; i < faces.length; i++) faces[i] = new int[64];
        for (int x = -r + 1; x < r; x++) for (int z = -r + 1; z < r; z++) for (int y = -r + 1; y < r; y++) {
            if (!solid[((x + r) * n + z + r) * n + y + r]) continue;
            for (Direction side : Direction.values()) {
                int nx = x + side.getStepX(), ny = y + side.getStepY(), nz = z + side.getStepZ();
                if (!open[((nx + r) * n + nz + r) * n + ny + r] || ++count > MOST_FACES) continue;
                int d = (int) Math.sqrt(x * x + y * y + z * z);
                if (sizes[d] == faces[d].length) faces[d] = java.util.Arrays.copyOf(faces[d], sizes[d] * 2);
                faces[d][sizes[d]++] = x + 128 | y + 128 << 8 | z + 128 << 16 | side.get3DDataValue() << 24;
            }
        }
        for (int i = 0; i < faces.length; i++) faces[i] = java.util.Arrays.copyOf(faces[i], sizes[i]);
    }
}
