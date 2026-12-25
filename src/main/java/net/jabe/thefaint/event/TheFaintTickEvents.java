package net.jabe.thefaint.event;

import net.jabe.thefaint.attachments.Tangibility;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static net.jabe.thefaint.TheFaint.LOGGER;
import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.TangibilityAttachment.TANGIBILITY;
import static net.jabe.thefaint.world.TheFaintDimension.isInTheFaint;

@EventBusSubscriber(modid = MODID   )
public class TheFaintTickEvents {
    private static boolean shouldTickDownTangibility(Player player) {
        GameType gameMode = player.gameMode();
        return
                isInTheFaint(player.level())
                && gameMode != GameType.CREATIVE
                && gameMode != GameType.SPECTATOR;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

//        LOGGER.info(player.level().isClientSide() + "   " + player.getData(TANGIBILITY));

        if (player.level().isClientSide()) return;
        if (shouldTickDownTangibility(player)) {
            Tangibility.drainPlayer(player, 1);
        } else {
            Tangibility.recoverPlayer(player, 15);
        }
    }
}
