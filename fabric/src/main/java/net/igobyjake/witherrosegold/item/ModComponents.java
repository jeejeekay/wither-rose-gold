package net.igobyjake.witherrosegold.item;

import com.mojang.serialization.Codec;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

/** Data kept on our items. */
public final class ModComponents {
    /** Damage stored in a Deep Rose Sword (effect/EchoCharge). Changing it doesn't make the hand dip, like durability. */
    public static final DataComponentType<Float> ECHO_CHARGE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "echo_charge"),
            DataComponentType.<Float>builder().persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT).ignoreSwapAnimation().build());

    private ModComponents() {}

    public static void register() {}
}
