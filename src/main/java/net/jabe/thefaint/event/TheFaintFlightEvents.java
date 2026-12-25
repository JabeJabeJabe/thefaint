package net.jabe.thefaint.event;

import net.jabe.thefaint.attachments.Tangibility;
import net.jabe.thefaint.world.TheFaintDimension;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.attachments.TangibilityAttachment.TANGIBILITY;

@EventBusSubscriber(modid = MODID)
public class TheFaintFlightEvents {
    private static final Identifier FLIGHT = Identifier.fromNamespaceAndPath(MODID, "faint_flight");
    private static final AttributeModifier THE_FAINT_FLIGHT = new AttributeModifier(FLIGHT, 1, AttributeModifier.Operation.ADD_VALUE);

    private static void updateFlight(Player player) {
        AttributeInstance flightAttribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flightAttribute == null) return;
        if (player.level().dimension().equals(TheFaintDimension.LEVEL)) {
            flightAttribute.addOrUpdateTransientModifier(THE_FAINT_FLIGHT);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
        } else {
            flightAttribute.removeModifier(THE_FAINT_FLIGHT);
            //NeoForge automatically sets flying to false when the player can't fly
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        updateFlight(event.getEntity());
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        updateFlight(event.getEntity());
//        event.getEntity().setData(TANGIBILITY.get(), new Tangibility(6767, 12345));
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        updateFlight(event.getEntity());
    }
}
