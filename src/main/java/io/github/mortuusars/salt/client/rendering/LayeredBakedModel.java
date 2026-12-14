package io.github.mortuusars.salt.client.rendering;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public class LayeredBakedModel implements BakedModel {
    private final List<BakedModel> layers;
    private final BakedModel base;

    public LayeredBakedModel(List<BakedModel> layers) {
        if (layers.isEmpty()) {
            throw new IllegalArgumentException("LayeredBakedModel needs at least one layer");
        }
        this.layers = List.copyOf(layers);
        this.base = this.layers.get(0);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, @NotNull RandomSource random) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BakedModel layer : layers) {
            quads.addAll(layer.getQuads(state, direction, random));
        }
        return quads;
    }

    @Override
    public boolean isVanillaAdapter() {
        for (BakedModel layer : layers) {
            if (!layer.isVanillaAdapter()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter blockView, BlockState state, BlockPos pos,
                               Supplier<RandomSource> randomSupplier, RenderContext context) {
        for (BakedModel layer : layers) {
            layer.emitBlockQuads(blockView, state, pos, randomSupplier, context);
        }
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> randomSupplier, RenderContext context) {
        for (BakedModel layer : layers) {
            layer.emitItemQuads(stack, randomSupplier, context);
        }
    }

    @Override
    public boolean useAmbientOcclusion() {
        return layers.get(0).useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return layers.get(0).isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return layers.get(0).usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return layers.get(0).isCustomRenderer();
    }

    @Override
    public @NotNull TextureAtlasSprite getParticleIcon() {
        return layers.get(0).getParticleIcon();
    }

    @Override
    public @NotNull ItemOverrides getOverrides() {
        return layers.get(0).getOverrides();
    }

    @Override
    public @NotNull ItemTransforms getTransforms() {
        return layers.get(0).getTransforms();
    }

    public static class Cache {
        private static final Int2ObjectMap<BakedModel> cache = new Int2ObjectOpenHashMap<>(256);

        public static void add(int key, BakedModel model) {
            cache.put(key, model);
        }

        public static @Nullable BakedModel get(int key) {
            return cache.get(key);
        }

        public static void clear() {
            cache.clear();
        }
    }
}
