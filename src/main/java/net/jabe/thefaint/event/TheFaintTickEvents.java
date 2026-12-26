package net.jabe.thefaint.event;

import net.jabe.thefaint.attachments.Tangibility;
import net.jabe.thefaint.components.TheFaintDataComponents;
import net.jabe.thefaint.entity.FaintSeam;
import net.jabe.thefaint.world.FaintSeamData;
import net.jabe.thefaint.world.SeamEnd;
import net.jabe.thefaint.world.SeamLink;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Optional;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.TheFaintAttachments.ENTRY_SEAM;
import static net.jabe.thefaint.attachments.TheFaintAttachments.TANGIBILITY;
import static net.jabe.thefaint.components.TheFaintDataComponents.SEAM_LINK_ID;
import static net.jabe.thefaint.world.TheFaintDimension.LEVEL;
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

        ServerLevel serverLevel = player.level();
        MinecraftServer server = serverLevel.getServer();
        Optional<SeamLink> linkOpt = player.getExistingData(ENTRY_SEAM)
                .flatMap(id -> FaintSeamData.get(server).findLink(id));

        if (linkOpt.isPresent()) {
            SeamLink seamLink = linkOpt.get();

            if (seamLink.isPending()) {
                FaintSeamData data = FaintSeamData.get(serverLevel.getServer());
                data.removeLink(seamLink.id());
                player.getInventory().clearOrCountMatchingItems(
                        itemStack ->
                            itemStack.has(SEAM_LINK_ID) && itemStack.get(TheFaintDataComponents.SEAM_LINK_ID).equals(seamLink.id()),
                        false, -1, player.inventoryMenu.getCraftSlots());
            }

            SeamEnd startingSeamEnd = linkOpt.get().forward();

            if (!startingSeamEnd.dimension().equals(LEVEL)) {

                ServerLevel destinationServerLevel = server.getLevel(startingSeamEnd.dimension());
                if (destinationServerLevel != null) {
                    player.setPortalCooldown(5);
                    player.teleport(new TeleportTransition(destinationServerLevel,
                            startingSeamEnd.position(), Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));

                    return;
                }
            }
        }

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
