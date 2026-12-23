package net.jabe.thefaint.item;

import net.jabe.thefaint.components.TheFaintDataComponents;
import net.jabe.thefaint.entity.FaintSeam;
import net.jabe.thefaint.entity.TheFaintEntities;
import net.jabe.thefaint.world.FaintSeamData;
import net.jabe.thefaint.world.SeamEnd;
import net.jabe.thefaint.world.SeamLink;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class FaintNeedleItem extends Item {
    public FaintNeedleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return 40; //todo change to be the length of the animation
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel serverLevel) || !(entity instanceof Player)) return itemStack;

        SeamEnd forward = new SeamEnd(level.dimension(), entity.position().add(0d, 0.3d, 0d));
        FaintSeamData data = FaintSeamData.get(serverLevel.getServer());
        SeamLink seamLink = data.createPendingLink(entity.getUUID(), forward);

        FaintSeam seam = new FaintSeam(TheFaintEntities.FAINT_SEAM.get(), serverLevel);
        seam.setPos(entity.position().add(0d, 0.3d, 0d));
        serverLevel.addFreshEntity(seam);

        ItemStack thread = TheFaintItems.FAINT_THREAD.toStack();
        thread.set(TheFaintDataComponents.SEAM_LINK_ID, seamLink.id());
        return thread;
    }
}
