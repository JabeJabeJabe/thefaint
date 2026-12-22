package net.jabe.thefaint.client;

import net.jabe.thefaint.entity.FaintSeam;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class FaintSeamRenderer extends NoopRenderer<FaintSeam> {
    public FaintSeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
