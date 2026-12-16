package io.github.mortuusars.salt;

import io.github.mortuusars.salt.event.ClientEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class SaltClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientEvents.onClientSetup();
        BlockRenderLayerMap.INSTANCE.putBlock(Salt.Blocks.SALT_CLUSTER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Salt.Blocks.SMALL_SALT_BUD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Salt.Blocks.MEDIUM_SALT_BUD, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(Salt.Blocks.LARGE_SALT_BUD, RenderType.cutout());
    }
}
