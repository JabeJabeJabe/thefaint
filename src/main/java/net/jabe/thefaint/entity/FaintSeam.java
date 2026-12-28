package net.jabe.thefaint.entity;

import net.jabe.thefaint.item.TheFaintItems;
import net.jabe.thefaint.world.FaintSeamData;
import net.jabe.thefaint.world.SeamEnd;
import net.jabe.thefaint.world.SeamLink;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static net.jabe.thefaint.attachments.TheFaintAttachments.ENTRY_SEAM;
import static net.jabe.thefaint.world.TheFaintDimension.DEFAULT_ARRIVAL_SEAM;
import static net.jabe.thefaint.world.TheFaintDimension.isInTheFaint;

public class FaintSeam extends Entity {
    private static final int MAX_PENDING_TICKS = 5 * 60 * 20; //five minutes

    private UUID linkId;
    private int pendingTicks = 0;

    public FaintSeam(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        linkId = valueInput.read("link_id", UUIDUtil.CODEC).orElse(null);
        pendingTicks = valueInput.getIntOr("pending_ticks", 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        valueOutput.storeNullable("link_id", UUIDUtil.CODEC, linkId);
        valueOutput.putInt("pending_ticks", pendingTicks);
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float v) { return false; }//can't be damaged

    public static void spawn(ServerLevel level, Vec3 position, UUID linkId) {
        FaintSeam seam = new FaintSeam(TheFaintEntities.FAINT_SEAM.get(), level);
        seam.linkId = linkId;
        seam.setPos(position);

        MinecraftServer server = level.getServer();
        FaintSeamData data = FaintSeamData.get(server);
        data.findLink(linkId).flatMap(SeamLink::name).ifPresent(name -> {
            seam.setCustomName(name);
            seam.setCustomNameVisible(true);
        });
        
        level.addFreshEntity(seam);
    }

    private TYPE getSeamDirection(SeamLink link, SeamEnd thisEnd) {
        if (thisEnd.equals(link.forward())) { return TYPE.FORWARD; }
        if (link.backwardOpt().equals(Optional.of(thisEnd))) return TYPE.BACKWARD;
        return TYPE.NEITHER;
    }

    private Optional<SeamEnd> getTeleportDestination(SeamLink link, UUID playerUUID) {
        SeamEnd thisEnd = new SeamEnd(level().dimension(), position());
        TYPE type = getSeamDirection(link, thisEnd);
        switch (type) {
            case FORWARD -> {
                if (link.creator().equals(playerUUID) && link.backwardOpt().isEmpty()) {
                    return Optional.of(DEFAULT_ARRIVAL_SEAM);
                }
                return link.backwardOpt();
            }
            case BACKWARD -> {
                return Optional.of(link.forward());
            }
            case NEITHER -> {
                return Optional.empty(); //a
            }
            default -> {
                return Optional.empty();
            }
        }
    }

    public void discardSeam() {
        discard();
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel serverLevel) {

            MinecraftServer server = level().getServer();
            if (server == null) return;
            FaintSeamData data = FaintSeamData.get(server);
            Optional<SeamLink> linkOpt = data.findLink(linkId);

            if (linkOpt.isEmpty()) {
                discardSeam();
                return;
            }
            SeamLink link = linkOpt.get();

            if (link.isPending()) {
                if (pendingTicks >= MAX_PENDING_TICKS) {
                    data.removeLink(linkId);
                    discardSeam();
                    return;
                }
                pendingTicks++;
            }

            List<ServerPlayer> serverPlayers = serverLevel.getEntitiesOfClass(ServerPlayer.class, getBoundingBox());
            if (serverPlayers.isEmpty()) return;

            for (Player player : serverPlayers) {
                if (!player.isAlive()) continue;
                if (player.isOnPortalCooldown()) {
                    player.setPortalCooldown(5);
                    continue;
                }

                Optional<SeamEnd> teleportDestinationOpt = getTeleportDestination(link, player.getUUID());
                if (teleportDestinationOpt.isEmpty()) continue;
                SeamEnd teleportDestination = teleportDestinationOpt.get();

                ServerLevel destinationServerLevel = server.getLevel(teleportDestination.dimension());
                if (destinationServerLevel == null) break;

                player.resetFallDistance();
                player.setPortalCooldown(5);

                if (isInTheFaint(teleportDestination)) {
                    player.setData(ENTRY_SEAM, link.id());
                }

                player.teleport(new TeleportTransition(destinationServerLevel,
                        teleportDestination.position(), Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
            }
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!player.getItemInHand(hand).is(TheFaintItems.SEAM_RIPPER)) {
            return super.interact(player, hand, location);
        }
        Level level = player.level();
        if (!level.isClientSide()) {
            MinecraftServer server = level.getServer();
            if (!(server == null)) {
                FaintSeamData.get(level.getServer()).removeLink(linkId);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    private enum TYPE {
        FORWARD,
        BACKWARD,
        NEITHER
    }
}
