package net.igobyjake.witherrosegold.gametest;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** CI only: swings the sword and shoots the bow in the real game, one screenshot per tick. Not in the jar. */
@EventBusSubscriber(modid = "witherrosegold", value = Dist.CLIENT)
public final class SlashCamera {
    private static int t = -260;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || t > 400) return;
        t++;
        if (t == -250) { run(mc, "gamemode creative @a"); run(mc, "difficulty normal"); run(mc, "tp @a 0.5 201 0.5 0 4"); }
        if (t == -249) { mc.player.getAbilities().flying = true; }
        if (t == -120) {
            run(mc, "fill -12 200 -6 12 200 24 minecraft:grass_block");
            run(mc, "tp @a 0.5 201 0.5 0 4");
            run(mc, "item replace entity @a armor.chest with witherrosegold:wither_rose_golden_chestplate");
            run(mc, "item replace entity @a armor.head with witherrosegold:wither_rose_golden_helmet");
            run(mc, "item replace entity @a armor.legs with witherrosegold:wither_rose_golden_leggings");
            run(mc, "item replace entity @a armor.feet with witherrosegold:wither_rose_golden_boots");
            run(mc, "item replace entity @a weapon.mainhand with witherrosegold:wither_rose_golden_sword");
            zombie(mc);
        }
        if (t == -100) mc.player.getAbilities().flying = false;
        if (t == -10) run(mc, "tick rate 2");
        scene(mc, 0, "fp", CameraType.FIRST_PERSON);
        scene(mc, 40, "tp", CameraType.THIRD_PERSON_BACK);
        if (t == 80) { run(mc, "tp @a 0.5 201 0.5 0 4"); run(mc, "tick rate 20"); run(mc, "item replace entity @a weapon.mainhand with witherrosegold:deep_rose_golden_bow"); zombie(mc); mc.options.setCameraType(CameraType.FIRST_PERSON); }
        if (t == 100) shot(mc, "bow_00");
        if (t == 120) { KeyMapping.set(mc.options.keyUse.getDefaultKey(), true); }
        if (t == 126 || t == 136 || t == 150) shot(mc, "bow_pull_" + t);
        if (t == 152) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (t == 156) { shot(mc, "bow_tp"); run(mc, "tick rate 2"); }
        if (t == 160) KeyMapping.set(mc.options.keyUse.getDefaultKey(), false);
        if (t > 160 && t < 184) shot(mc, "bow_shot_" + t);
        if (t == 190) { t = 500; System.out.println("SHOWCASE DONE"); }
    }

    private static void zombie(Minecraft mc) {
        run(mc, "kill @e[type=minecraft:zombie]");
        run(mc, "summon minecraft:zombie 0.5 201 9.5 {NoAI:1b,Rotation:[180f,0f],equipment:{head:{id:\"minecraft:stone_button\"}}}");
    }

    private static void scene(Minecraft mc, int start, String name, CameraType camera) {
        int n = t - start;
        if (n == -8 && camera != CameraType.FIRST_PERSON) run(mc, "tp @a 0.5 201 0.5 -14 8");
        if (n == -5) mc.options.setCameraType(camera);
        if (n == 0) KeyMapping.click(mc.options.keyAttack.getDefaultKey());
        if (n >= 0 && n < 14) shot(mc, name + "_" + (n < 10 ? "0" : "") + n);
        if (n == 16) zombie(mc);
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, c -> System.out.println("SHOWCASE shot " + c.getString()));
    }

    private static void run(Minecraft mc, String command) {
        var server = mc.getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
    }
}
