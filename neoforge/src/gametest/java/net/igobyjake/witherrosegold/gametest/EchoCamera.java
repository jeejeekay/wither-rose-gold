package net.igobyjake.witherrosegold.gametest;

import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** CI only: pings for ores in a cave, then charges the sword and lets it out, one screenshot per tick. Not in the jar. */
@EventBusSubscriber(modid = "witherrosegold", value = Dist.CLIENT)
public final class EchoCamera {
    private static int t = -300;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || t > 498) return;
        t++;
        if (t == -290) { run(mc, "gamemode creative @a"); run(mc, "difficulty normal"); run(mc, "tp @a 0.5 201 0.5 0 4"); }
        if (t == -289) mc.player.getAbilities().flying = true;
        if (t == -150) {
            run(mc, "fill -14 200 -6 14 200 24 minecraft:grass_block"); run(mc, "fill -14 201 -6 14 212 24 minecraft:air"); run(mc, "time set noon");
            run(mc, "tp @a 0.5 201 0.5 0 5"); gear(mc);
            String[] s = {"wither", "deep", "creaking"};
            for (int i = 0; i < 6; i++) run(mc, "summon minecraft:item_frame " + (i < 3 ? -2 + i : i - 1) + " 203 4 {Facing:2b,Invisible:1b,Fixed:1b,Item:{id:\"witherrosegold:" + s[i % 3] + "_rose_golden_shield\",count:1" + (i < 3 ? "" : ",components:{\"minecraft:base_color\":\"white\",\"minecraft:banner_patterns\":[{pattern:\"minecraft:flower\",color:\"magenta\"}]}") + "}}");
            for (int i = 0; i < 3; i++) run(mc, "summon minecraft:armor_stand " + (-1.5 + i * 2) + " 201 5.0 {NoBasePlate:1b,ShowArms:1b,Rotation:[" + (i == 1 ? 180 : 150) + "f,0f],equipment:{offhand:{id:\"witherrosegold:" + s[i] + "_rose_golden_shield\",count:1},mainhand:{id:\"witherrosegold:" + s[i] + "_rose_golden_sword\",count:1},chest:{id:\"witherrosegold:" + s[i] + "_rose_golden_chestplate\",count:1},head:{id:\"witherrosegold:" + s[i] + "_rose_golden_helmet\",count:1}}}");
        }
        if (t == -120) mc.player.getAbilities().flying = false;
        if (t == -90) run(mc, "tp @a 0.5 201 1.9 0 0");
        if (t == -60) shot(mc, "row");
        if (t == -58) run(mc, "tp @a 0.5 201 0.5 0 5");
        for (int i = 0; i < 3; i++) {
            if (t == -50 + i * 30) { mc.player.getInventory().setSelectedSlot(i); }
            if (t == -50 + i * 30 && i == 0) { run(mc, "kill @e[type=armor_stand]"); run(mc, "kill @e[type=item_frame]"); }
            if (t == -40 + i * 30) mc.options.keyUse.setDown(true);
            if (t == -30 + i * 30) shot(mc, "up_" + i);
            if (t == -28 + i * 30) mc.options.keyUse.setDown(false);
        }
        if (t == 50) { gear(mc); run(mc, "gamemode survival @a"); mc.player.getInventory().setSelectedSlot(0);
            run(mc, "effect give @a minecraft:regeneration infinite 4 true");
            run(mc, "summon minecraft:husk 0.5 201 4.0 {Tags:[\"foe\"],equipment:{mainhand:{id:\"minecraft:iron_sword\",count:1}}}"); mc.options.keyUse.setDown(true); }
        if (t >= 55 && t <= 175) shot(mc, String.format("blast_%03d", t));
        if (t == 125) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (t == 176) {
            mc.options.keyUse.setDown(false); mc.options.setCameraType(CameraType.FIRST_PERSON); run(mc, "kill @e[type=husk]"); run(mc, "gamemode creative @a"); run(mc, "tp @a 0.5 201 0.5 0 0");
            mc.player.getInventory().setSelectedSlot(1);
        }
        if (t == 177) {
            run(mc, "setblock 0 201 4 minecraft:crafter[orientation=north_up]{Items:[{Slot:0b,id:\"witherrosegold:creaking_rose_golden_shield\",count:1,components:{\"minecraft:enchantments\":{\"minecraft:thorns\":3}}},{Slot:1b,id:\"minecraft:lime_banner\",count:1,components:{\"minecraft:banner_patterns\":[{pattern:\"minecraft:creeper\",color:\"black\"}]}}]}");
            mc.player.getInventory().setSelectedSlot(7); mc.options.keyUse.setDown(false);
        }
        if (t == 185) run(mc, "setblock 0 202 4 minecraft:redstone_block");
        if (t == 193) mc.options.keyUse.setDown(true);
        if (t == 203) shot(mc, "glint_a");
        if (t == 204) { mc.options.keyUse.setDown(false); mc.player.getInventory().setSelectedSlot(8); }
        if (t == 206) mc.options.keyUse.setDown(true);
        if (t == 216) { shot(mc, "glint_b"); mc.options.keyUse.setDown(false); run(mc, "data get entity @e[type=item,limit=1] Item"); }
        if (t == 226) shot(mc, "crafted");
        if (t == 232) { t = 500; System.out.println("SHOWCASE DONE"); }
    }

    private static void gear(Minecraft mc) {
        String[] a = {"wither", "deep", "creaking"};
        for (int i = 0; i < 3; i++) run(mc, "item replace entity @a hotbar." + i + " with witherrosegold:" + a[i] + "_rose_golden_shield");
        for (int i = 0; i < 3; i++) run(mc, "item replace entity @a hotbar." + (3 + i) + " with witherrosegold:" + a[i] + "_rose_golden_shield[minecraft:base_color=\"white\",minecraft:banner_patterns=[{pattern:\"minecraft:flower\",color:\"magenta\"}]]");
        run(mc, "item replace entity @a hotbar.6 with rosegoldequipment:rose_golden_shield");
        run(mc, "item replace entity @a hotbar.7 with witherrosegold:wither_rose_golden_shield[enchantments={\"minecraft:thorns\":3}]");
        run(mc, "item replace entity @a hotbar.8 with witherrosegold:deep_rose_golden_shield[base_color=\"white\",enchantments={\"minecraft:thorns\":3}]");
    }

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.gameRenderer.mainRenderTarget(), 1, c -> System.out.println("SHOWCASE shot " + c.getString()));
    }

    private static void run(Minecraft mc, String command) {
        var server = mc.getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command));
    }
}
