package net.jabe.thefaint.event;

import net.jabe.thefaint.attachments.Tangibility;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import static net.jabe.thefaint.TheFaint.LOGGER;
import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.Tangibility.MAX_TANGIBILITY;
import static net.jabe.thefaint.attachments.TheFaintAttachments.TANGIBILITY;
import static net.jabe.thefaint.event.TheFaintTickEvents.shouldFray;

@EventBusSubscriber(modid = MODID)
public class TheFaintDamageEvents {
    private static final double FRAY_FALLOFF = 6.85f; //only depends on target fray's
    private static final double FRAY_STRENGTH = (MAX_TANGIBILITY / 2.0) / Math.log1p(20 / FRAY_FALLOFF);
    //values determined with:   1 damage (1/2 heart)    = 15 tangibility (1/2 bubble)
    //                          20 damage (all hearts)  = 150 tangibility (5 bubbles)
    //                       => 98 damage               = 300 tangibility (all bubbles)

    @SubscribeEvent
    public static void onPreDamageEvent(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player
                && shouldFray(player)) {
            Tangibility.frayPlayer(player, frayFromDamage(event.getNewDamage()));
            event.setNewDamage(0f);
        }
    }

    @SubscribeEvent
    public static void onLivingDeathEvent(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && shouldFray(player)) {
            player.setHealth(1f);
            event.setCanceled(true);
            Tangibility.frayPlayer(player, player.getData(TANGIBILITY).current() + 1);
        }
    }

    public static int frayFromDamage(float damage) {
//        LOGGER.info("frayed {}", (int) Math.round(FRAY_STRENGTH * Math.log1p(damage / FRAY_FALLOFF)));
        return (int) Math.round(FRAY_STRENGTH * Math.log1p(damage / FRAY_FALLOFF));
    }
}
