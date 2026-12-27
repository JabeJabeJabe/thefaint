package net.jabe.thefaint.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.world.TheFaintDimension.isInGuardBox;

@EventBusSubscriber(modid = MODID)
public class TheFaintBlockPlacingEvents {

    @SubscribeEvent
    public static void onBlockPlaceEvent(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof Level level
                && event.getEntity() instanceof Player player) {
            if (event instanceof BlockEvent.EntityMultiPlaceEvent multiPlaceEvent) {
                for(BlockSnapshot blockSnapshot : multiPlaceEvent.getReplacedBlockSnapshots()) {
                    if (isInGuardBox(level, new AABB(blockSnapshot.getPos()))) {
                        multiPlaceEvent.setCanceled(true);
                        return;
                    }
                }
            }

            if (isInGuardBox(level, new AABB(event.getPos()))) {
                //placing block in the guard cube
                event.setCanceled(true);
            }
        }
    }
}
