package com.silkpanda.artilian.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The black pool's look: ink, or blood while the red rain falls. The block itself never changes. */
public final class DarkSkyPoolModel extends BakedModelWrapper<BakedModel> {
    /** Read by the threads that build chunks. */
    private static volatile boolean blood;

    private final BakedModel bloodModel;

    public DarkSkyPoolModel(BakedModel black, BakedModel bloodModel) {
        super(black);
        this.bloodModel = bloodModel;
    }

    public static boolean showsBlood() {
        return blood;
    }

    static void setBlood(boolean show) {
        blood = show;
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource random,
            ModelData data,
            @Nullable RenderType renderType) {
        return (blood ? this.bloodModel : this.originalModel).getQuads(state, side, random, data, renderType);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return (blood ? this.bloodModel : this.originalModel).getParticleIcon(data);
    }
}
