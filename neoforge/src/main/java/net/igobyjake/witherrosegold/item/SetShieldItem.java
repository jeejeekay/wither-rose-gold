package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.effect.ShieldBlast;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

import java.util.List;
import java.util.Optional;

/**
 * The Wither, Deep and Creaky Rose shields: a vanilla shield with a diamond tool's durability, and Thorns that hits back when
 * a hit is blocked. Follows Rose Gold Equipment's RoseShieldItem but doesn't use it: older versions of that mod don't have it,
 * and the game would crash with them.
 */
public class SetShieldItem extends ShieldItem {
    public static final int DURABILITY = 1561;

    /**
     * @param disabledBy how long an axe disables it, as a part of a normal shield's time; 0 = never
     * @param bypassedBy the damage that gets past it
     */
    public SetShieldItem(Item.Properties properties, TagKey<Item> repairedBy, float disabledBy, TagKey<DamageType> bypassedBy) {
        super(properties.durability(DURABILITY).enchantable(45).repairable(repairedBy)
                .component(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY)
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .dispensed(DispenseBehaviorIds.EQUIPMENT)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(0.25F, disabledBy,
                        List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                        new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                        Optional.of(context.getOrThrow(bypassedBy)),
                        Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK));
    }

    /** Keeps its name when it has a banner on it (vanilla shields become "Blue Shield" etc.). */
    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId());
    }

    // Thorns is an armor enchantment in vanilla; this adds it to the shields (enchanting table, anvil and books).
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.THORNS) || super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.THORNS) || super.isPrimaryItemFor(stack, enchantment);
    }

    /** Called by the loaders for every hit a shield has stopped, also during the blocker's own hit cooldown. */
    public static void onBlocked(LivingEntity blocker, DamageSource source) {
        if (!(blocker.level() instanceof ServerLevel level) || source.is(DamageTypes.THORNS)) return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = blocker.getItemInHand(hand);
            // (an axe hit may already have lowered the shield by now, so "nothing in use" counts too)
            if (!(stack.getItem() instanceof SetShieldItem) || (blocker.isUsingItem() && blocker.getUseItem() != stack)) continue;
            if (blocker.damageCooldownTime <= 10) {   // like normal Thorns: fast attackers don't set it off every tick
                EnchantedItemInUse shield = new EnchantedItemInUse(stack, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, blocker);
                for (var enchantment : stack.getEnchantments().entrySet()) {
                    enchantment.getKey().value().doPostAttack(level, enchantment.getIntValue(), shield, EnchantmentTarget.VICTIM, blocker, source);
                }
            }
            if (stack.is(ModItems.WITHER_ROSE_GOLDEN_SHIELD)) ShieldBlast.set(level, blocker, source);
            return;
        }
    }
}
