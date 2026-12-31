package io.github.mortuusars.salt;

import io.github.mortuusars.salt.event.ClientEvents;
import io.github.mortuusars.salt.particle.SaltParticleProvider;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;

public class SaltClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.onClientSetup();
        BlockRenderLayerMap.putBlock(Salt.Blocks.SALT_CLUSTER, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Salt.Blocks.SMALL_SALT_BUD, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Salt.Blocks.MEDIUM_SALT_BUD, ChunkSectionLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(Salt.Blocks.LARGE_SALT_BUD, ChunkSectionLayer.CUTOUT);

        ParticleFactoryRegistry.getInstance().register(Salt.EATING_PARTICLE, SaltParticleProvider::new);
    }
}
