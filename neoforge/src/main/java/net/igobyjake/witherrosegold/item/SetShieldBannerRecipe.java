package net.igobyjake.witherrosegold.item;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

/** Shield + banner, like vanilla's ShieldDecorationRecipe (which only takes vanilla's shield before 26.1). */
public class SetShieldBannerRecipe extends CustomRecipe {
    public static final RecipeSerializer<SetShieldBannerRecipe> SERIALIZER = new CustomRecipe.Serializer<>(SetShieldBannerRecipe::new);

    public SetShieldBannerRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** The one item of this kind in the grid; empty if there is none. */
    private static ItemStack find(CraftingInput grid, Class<?> kind) {
        for (int i = 0; i < grid.size(); i++) {
            if (kind.isInstance(grid.getItem(i).getItem())) return grid.getItem(i);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput grid, Level level) {
        int items = 0;
        for (int i = 0; i < grid.size(); i++) {
            if (!grid.getItem(i).isEmpty()) items++;
        }
        ItemStack shield = find(grid, SetShieldItem.class);
        return items == 2 && !shield.isEmpty() && !find(grid, BannerItem.class).isEmpty()
                && shield.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput grid, HolderLookup.Provider registries) {
        ItemStack shield = find(grid, SetShieldItem.class).copy();
        ItemStack banner = find(grid, BannerItem.class);
        if (shield.isEmpty() || banner.isEmpty()) return ItemStack.EMPTY;
        shield.setCount(1);
        shield.set(DataComponents.BANNER_PATTERNS, banner.get(DataComponents.BANNER_PATTERNS));
        shield.set(DataComponents.BASE_COLOR, ((BannerItem) banner.getItem()).getColor());
        return shield;
    }

    @Override
    public RecipeSerializer<SetShieldBannerRecipe> getSerializer() {
        return SERIALIZER;
    }
}
