package net.igobyjake.witherrosegold.client;

import com.mojang.serialization.MapCodec;
import net.igobyjake.witherrosegold.effect.EchoCharge;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** Client only: how full a Deep Rose Sword is, 0 to 1. Its item model picks the sheen (deep_rose_golden_sword_echo_1..5) by it. */
public record EchoChargeProperty() implements RangeSelectItemModelProperty {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, "echo_charge");
    public static final MapCodec<EchoChargeProperty> MAP_CODEC = MapCodec.unit(new EchoChargeProperty());

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        return EchoCharge.get(stack) / EchoCharge.FULL;
    }

    @Override
    public MapCodec<EchoChargeProperty> type() {
        return MAP_CODEC;
    }
}
