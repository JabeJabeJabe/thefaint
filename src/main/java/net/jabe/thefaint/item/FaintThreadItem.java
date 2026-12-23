package net.jabe.thefaint.item;

import net.jabe.thefaint.components.TheFaintDataComponents;
import net.jabe.thefaint.entity.FaintSeam;
import net.jabe.thefaint.entity.TheFaintEntities;
import net.jabe.thefaint.world.FaintSeamData;
import net.jabe.thefaint.world.SeamEnd;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static net.jabe.thefaint.world.TheFaintDimension.THE_FAINT_TYPE;

public class FaintThreadItem extends Item {
    public FaintThreadItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {

        if (!level.dimensionTypeRegistration().is(THE_FAINT_TYPE)) {
            //using thread outside the Faint
            //return InteractionResult.FAIL; //todo uncomment when tp works
        }

        if (!player.getItemInHand(hand).has(TheFaintDataComponents.SEAM_LINK_ID)) {
            //using thread without a link component
            return InteractionResult.FAIL;
        }

        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return 10; //todo change to be the length of the animation
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) return itemStack;

        Vec3 spawnPosition = SeamEnd.getSpawnPosition(player);

        SeamEnd backward = new SeamEnd(level.dimension(), spawnPosition);
        FaintSeamData data = FaintSeamData.get(serverLevel.getServer());
        switch (data.finishPendingLink(itemStack.get(TheFaintDataComponents.SEAM_LINK_ID), backward)) {
            case MISSING_REGISTRY -> {
                return itemStack; //forward seam ripped, should have been tpd and never get here
            }
            case ALREADY_FINISHED -> {
                return itemStack; //used in creative
            }
            case SUCCESS -> {
                FaintSeam seam = new FaintSeam(TheFaintEntities.FAINT_SEAM.get(), serverLevel);
                seam.setPos(spawnPosition);
                serverLevel.addFreshEntity(seam);

                itemStack.consume(1, player);
                return itemStack;
            }
            case null, default -> {
                //can't reach
                return itemStack;
            }
        }
    }
}
