package net.jabe.thefaint.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import org.joml.*;
import org.jspecify.annotations.Nullable;

import java.lang.Math;
import java.util.Optional;
import java.util.OptionalDouble;

public class TheFaintSkyboxRenderer implements CustomSkyboxRenderer, AutoCloseable {
    private static final int STAR_COUNT = 2000;
    private static final int MIN_STAR_DISTANCE = 80;
    private static final int MAX_STAR_DISTANCE = 120;
    private static final float MIN_STAR_SIZE = 0.2F;
    private static final float MAX_STAR_SIZE = 0.4F;

    private int indexCount;

    private final RenderSystem.AutoStorageIndexBuffer quadIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);

    private @Nullable GpuBuffer gpuBuffer;

    @Override
    public boolean renderSky(LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix, GpuBufferSlice skyFog) {
        if (gpuBuffer == null) {
            buildStars();
        }
        return drawStars(skyFog, skyRenderState, modelViewMatrix);
    }

    private void buildStars() {
        RandomSource rnd = RandomSource.create(0x47756D6D6F3C33L); //čik prevedi u tekst
        try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * STAR_COUNT * 4)) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);

            for (int i = 0; i < STAR_COUNT; i++) {
                float x = rnd.nextFloat() * 2.0F - 1.0F;
                float y = rnd.nextFloat() * 2.0F - 1.0F;
                float z = rnd.nextFloat() * 2.0F - 1.0F;
                float starSize = MIN_STAR_SIZE + rnd.nextFloat() * (MAX_STAR_SIZE - MIN_STAR_SIZE);
                float r2 = Mth.lengthSquared(x, y, z);
                if (!(r2 <= 0.010000001F) && !(r2 >= 1.0F)) {
                    Vector3f starCenter = (new Vector3f(x, y, z)).normalize(MIN_STAR_DISTANCE + rnd.nextFloat() * (MAX_STAR_DISTANCE - MIN_STAR_DISTANCE));
                    float zRot = (float)(rnd.nextDouble() * 2 * Math.PI);
                    Matrix3f rotation = (new Matrix3f()).rotateTowards((new Vector3f(starCenter)).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-zRot);
                    bufferBuilder.addVertex((new Vector3f(starSize, -starSize, 0.0F)).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex((new Vector3f(starSize, starSize, 0.0F)).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex((new Vector3f(-starSize, starSize, 0.0F)).mul(rotation).add(starCenter));
                    bufferBuilder.addVertex((new Vector3f(-starSize, -starSize, 0.0F)).mul(rotation).add(starCenter));
                }
            }

            try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                indexCount = mesh.drawState().indexCount();
                gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "The Faint stars vertex buffer",
                        GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, mesh.vertexBuffer());
            }
        }
    }

    private boolean drawStars(GpuBufferSlice skyFog, SkyRenderState state, Matrix4fc modelViewMatrix) {
        var colorTexture = Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTextureView();
        var depthTexture = Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView();

        RenderSystem.setShaderFog(skyFog);

        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "The Faint sky render pass",
                colorTexture, Optional.empty(), depthTexture, OptionalDouble.empty())) {
            RenderSystem.bindDefaultUniforms(renderPass);

            Matrix4f matrix = new Matrix4f(modelViewMatrix);
            float brightness = state.starBrightness;
            Vector4f color = new Vector4f(brightness, brightness, brightness, brightness);
            GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(matrix, color);

            renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.STARS));
            renderPass.setUniform("DynamicTransforms", transforms);
            renderPass.setVertexBuffer(0, gpuBuffer.slice());
            renderPass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());

            renderPass.drawIndexed(indexCount, 1, 0, 0, 0);
        }

        return true;
    }

    @Override
    public void close() {
        if (gpuBuffer!= null) gpuBuffer.close();
    }
}
