package net.jabe.thefaint.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    private static final float THE_FAINT_VERTICAL_FLYING_SPEED_MULT = 2;

    @ModifyExpressionValue(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;isSpectator()Z"
            ),
            require = 2
    )
    private boolean isInTheFaint(boolean original) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        return original || TheFaintDimension.isInTheFaint(player.level());
    }

    @ModifyExpressionValue(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Abilities;getFlyingSpeed()F"
            )
    )
    private float verticalFlyingTheFaint(float original) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (TheFaintDimension.isInTheFaint(player.level())) {
            return original * THE_FAINT_VERTICAL_FLYING_SPEED_MULT;
        } else {
            return original;
        }
    }
}
