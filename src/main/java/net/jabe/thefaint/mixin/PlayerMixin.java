package net.jabe.thefaint.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerMixin {

    @ModifyExpressionValue(
            method = "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)F",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"
            )
    )
    private boolean isInTheFaint(boolean original) {
        Player player = (Player) (Object) this;
        return original || TheFaintDimension.isInTheFaint(player.level());
    }

}
