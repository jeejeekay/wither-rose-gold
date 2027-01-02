package net.igobyjake.witherrosegold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.igobyjake.witherrosegold.witherrosegold;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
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
    private final SpriteId withBanner, plain;
    private final SpriteGetter sprites;
    private final ShieldModel model;

    public SupplementShieldRenderer(SpriteGetter sprites, ShieldModel model, Identifier texture) {
        withBanner = Sheets.SHIELD_MAPPER.apply(texture);
        plain = Sheets.SHIELD_MAPPER.apply(texture.withSuffix("_nopattern"));
        this.sprites = sprites;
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
    public void submit(DataComponentMap components, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
        BannerPatternLayers patterns = components == null ? BannerPatternLayers.EMPTY
                : components.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        DyeColor color = components == null ? null : components.get(DataComponents.BASE_COLOR);
        boolean banner = !patterns.layers().isEmpty() || color != null;
        SpriteId base = banner ? withBanner : plain;

        if (foil && !banner) {
            collector.submitModel(model, Unit.INSTANCE, pose, RenderTypes.entitySolidGlint(base.atlasLocation()), light, overlay, -1, sprites.get(base), outline);
        } else {
            collector.submitModel(model, Unit.INSTANCE, pose, light, overlay, -1, base, sprites, outline);
        }
        if (banner) {
            BannerRenderer.submitPatterns(sprites, pose, collector, light, overlay, model, Unit.INSTANCE, false,
                    Objects.requireNonNullElse(color, DyeColor.WHITE), patterns);
            if (foil) {
                collector.order(patterns.layers().size() + 2)
                        .submitModel(model, Unit.INSTANCE, pose, RenderTypes.patternedShieldGlint(), light, overlay, -1, sprites.get(base), 0);
            }
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        model.root().getExtentsForGui(new PoseStack(), output);
    }

    public record Unbaked(Identifier texture) implements SpecialModelRenderer.Unbaked<DataComponentMap> {
        public static final MapCodec<Unbaked> MAP_CODEC = Identifier.CODEC.fieldOf("texture").xmap(Unbaked::new, Unbaked::texture);

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SupplementShieldRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new SupplementShieldRenderer(context.sprites(), new ShieldModel(context.entityModelSet().bakeLayer(ModelLayers.SHIELD)), texture);
        }
    }
}
