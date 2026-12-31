package net.igobyjake.witherrosegold.item;

import net.igobyjake.witherrosegold.util.RoseHoeing;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Wither rose golden hoe: right-click tills, or harvests and replants, a 3x3 (util/RoseHoeing). */
public class RoseHoeItem extends Item {
    public RoseHoeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return RoseHoeing.use(context, super::useOn);
    }
}
