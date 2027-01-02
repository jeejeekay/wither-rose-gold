package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.joml.Vector3fc;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Draws the three shields: Rose Gold Equipment's RoseShieldRenderer (vanilla's shield model, banners and glint) with the
 * pictures the item file names: "texture" and the same with _nopattern, in textures/entity/shield.
 * Identical file in fabric/ and neoforge/.
 */
public class SupplementShieldRenderer implements SpecialModelRenderer<DataComponentMap> {
    private final Material withBanner, plain;
    private final MaterialSet materials;
    private final ShieldModel model;

    public SupplementShieldRenderer(MaterialSet materials, ShieldModel model, Identifier texture) {
        withBanner = new Material(Sheets.SHIELD_SHEET, texture.withPrefix("entity/shield/"));
        plain = new Material(Sheets.SHIELD_SHEET, texture.withSuffix("_nopattern").withPrefix("entity/shield/"));
        this.materials = materials;
        this.model = model;
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(witherrosegold.MOD_ID, name);
    }

    @Override
    public DataComponentMap extractArgument(ItemStack stack) {
        return stack.immutableComponents();
    }

    @Override
    public void submit(DataComponentMap components, ItemDisplayContext display, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        BannerPatternLayers patterns = components == null ? BannerPatternLayers.EMPTY
                : components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor color = components == null ? null : components.get(DataComponents.BASE_COLOR);
        boolean banner = !patterns.layers().isEmpty() || color != null;
        Material base = banner ? withBanner : plain;

        pose.pushPose();
        pose.scale(1.0F, -1.0F, -1.0F);
        collector.submitModelPart(model.handle(), pose, model.renderType(base.atlasLocation()), light, overlay, materials.get(base), false, false, -1, null, outline);
        if (banner) {
            BannerRenderer.submitPatterns(materials, pose, collector, light, overlay, model, Unit.INSTANCE, base, false,
                    Objects.requireNonNullElse(color, DyeColor.WHITE), patterns, foil, null, outline);
        } else {
            collector.submitModelPart(model.plate(), pose, model.renderType(base.atlasLocation()), light, overlay, materials.get(base), false, foil, -1, null, outline);
        }
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack pose = new PoseStack();
        pose.scale(1.0F, -1.0F, -1.0F);
        model.root().getExtentsForGui(pose, output);
    }

    public record Unbaked(Identifier texture) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<Unbaked> MAP_CODEC = Identifier.CODEC.fieldOf("texture").xmap(Unbaked::new, Unbaked::texture);

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext context) {
            return new SupplementShieldRenderer(context.materials(), new ShieldModel(context.entityModelSet().bakeLayer(ModelLayers.SHIELD)), texture);
        }
    }
}
