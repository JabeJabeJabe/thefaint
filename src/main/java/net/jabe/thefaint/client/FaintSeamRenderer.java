package net.jabe.thefaint.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.jabe.thefaint.entity.FaintSeam;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import static net.jabe.thefaint.TheFaint.MODID;

public class FaintSeamRenderer extends EntityRenderer<FaintSeam, EntityRenderState> {
    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(MODID, "textures/entity/faint_seam.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucentEmissive(TEXTURE_LOCATION);
    private static final int FRAME_DURATION = 6;

    public FaintSeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();

        double dx = camera.pos.x - state.x;
        double dz = camera.pos.z - state.z;
        float angle = (float) Mth.atan2(dx, dz);
        poseStack.rotate(Axis.YP, angle);

        int frame = ((int)(state.ageInTicks / FRAME_DURATION)) % 4;
        float top = frame / 4f;

        submitNodeCollector.submitCustomGeometry(poseStack, RENDER_TYPE, ((pose, buffer) -> {
            addVertex(buffer, pose, state, -0.5f, 0f, 0f, top + 0.25f);
            addVertex(buffer, pose, state, 0.5f, 0f, 1f, top + 0.25f);
            addVertex(buffer, pose, state, 0.5f, 2f, 1f, top + 0f);
            addVertex(buffer, pose, state, -0.5f, 2f, 0f, top + 0f);
        }));

        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    private void addVertex(VertexConsumer buffer, PoseStack.Pose pose, EntityRenderState state, float x, float y, float u, float v) {
        buffer.addVertex(pose, x, y, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(state.lightCoords).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

}