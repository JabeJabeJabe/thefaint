package net.jabe.thefaint.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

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
        return original || player.level().dimension().equals(TheFaintDimension.LEVEL);
    }

}
