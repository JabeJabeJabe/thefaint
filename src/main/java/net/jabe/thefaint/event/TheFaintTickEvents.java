package net.jabe.thefaint.event;

import net.jabe.thefaint.attachments.Tangibility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.TheFaintAttachments.TANGIBILITY;
import static net.jabe.thefaint.world.TheFaintDimension.isInTheFaint;

@EventBusSubscriber(modid = MODID   )
public class TheFaintTickEvents {

    private static boolean shouldTickDownTangibility(Player player) {
        GameType gameMode = player.gameMode();
        if (gameMode == null) return false;
        return
                isInTheFaint(player.level())
                && gameMode.isSurvival();
    }

    //unravel <=> became intangible
    private static void unravel(ServerPlayer player) {
        player.resetFallDistance();
        player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (shouldTickDownTangibility(player)) {
            if (player.getData(TANGIBILITY).current() == 0) {
                unravel(player);
            }
            Tangibility.drainPlayer(player, 1);
        } else {
            Tangibility.recoverPlayer(player, 15);
        }
    }
}
