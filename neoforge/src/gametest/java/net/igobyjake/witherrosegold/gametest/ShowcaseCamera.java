package net.igobyjake.witherrosegold.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** CI only: walks the showcase world and takes the screenshots listed in <game folder>/shots.txt. Not in the jar. */
@EventBusSubscriber(modid = "witherrosegold", value = Dist.CLIENT)
public final class ShowcaseCamera {
    private static List<String> shots;
    private static int index = -1;
    private static int wait = 200;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws Exception {
        Minecraft mc = Minecraft.getInstance();
        if (shots == null) {
            Path file = mc.gameDirectory.toPath().resolve("shots.txt");
            shots = Files.exists(file) ? Files.readAllLines(file) : List.of();
        }
        if (shots.isEmpty() || mc.player == null || mc.level == null || index > shots.size()) return;
        if (wait-- > 0) return;
        if (index < 0) {
            mc.gui.hud.toggle();
            run(mc, "gamemode spectator @a");
        } else {
            Screenshot.grab(mc.gameDirectory, shots.get(index).split(" ")[0] + ".png", mc.gameRenderer.mainRenderTarget(), 1, c -> System.out.println("SHOWCASE shot " + c.getString()));
        }
        index++;
        if (index == shots.size()) {
            index++;
            System.out.println("SHOWCASE DONE");
            return;
        }
        String[] s = shots.get(index).split(" ");
        run(mc, "tp @a " + s[1] + " " + s[2] + " " + s[3] + " " + s[4] + " " + s[5]);
        wait = index == 0 ? 400 : 70;
    }

    private static void run(Minecraft mc, String command) {
        var server = mc.getSingleplayerServer();
        server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
    }
}
