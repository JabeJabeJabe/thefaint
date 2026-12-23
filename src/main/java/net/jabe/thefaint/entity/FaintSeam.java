package net.jabe.thefaint.entity;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class FaintSeam extends Entity {
    private UUID linkId;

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
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        valueOutput.storeNullable("link_id", UUIDUtil.CODEC, linkId);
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
        level.addFreshEntity(seam);
    }
}
