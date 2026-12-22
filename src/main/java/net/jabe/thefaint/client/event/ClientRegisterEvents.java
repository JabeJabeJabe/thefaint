package net.jabe.thefaint.client.event;

import net.jabe.thefaint.client.FaintSeamRenderer;
import net.jabe.thefaint.client.TheFaintSkyboxRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;

import static net.jabe.thefaint.TheFaint.MODID;
import static net.jabe.thefaint.entity.TheFaintEntities.FAINT_SEAM;
import static net.jabe.thefaint.world.TheFaintDimension.SKYBOX_RENDERER;

@EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
public class ClientRegisterEvents {
    @SubscribeEvent
    public static void registerCustomEnvironmentEffectRendererEvent(RegisterCustomEnvironmentEffectRendererEvent event) {
        event.registerSkyboxRenderer(SKYBOX_RENDERER, new TheFaintSkyboxRenderer());
//        event.registerCloudRenderer();
    }

    @SubscribeEvent
    public static void registerCustomEntityRenderersEvent (EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FAINT_SEAM.get(), FaintSeamRenderer::new);
    }
}
