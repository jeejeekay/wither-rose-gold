package net.igobyjake.witherrosegold.item;

import com.mojang.serialization.Codec;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Data kept on our items. */
public final class ModComponents {
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, witherrosegold.MOD_ID);

    /** Damage stored in a Deep Rose Sword (effect/EchoCharge). Changing it doesn't make the hand dip, like durability. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> ECHO_CHARGE = COMPONENTS.register("echo_charge",
            () -> DataComponentType.<Float>builder().persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT).ignoreSwapAnimation().build());

    private ModComponents() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }
}
