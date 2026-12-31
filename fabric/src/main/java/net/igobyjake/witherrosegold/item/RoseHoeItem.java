package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.util.RoseHoeing;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.UseOnContext;

/** Wither rose golden hoe: right-click tills, or harvests and replants, a 3x3 (util/RoseHoeing). */
public class RoseHoeItem extends HoeItem {
    public RoseHoeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(material, attackDamage, attackSpeed, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return RoseHoeing.use(context, super::useOn);
    }
}
