package io.github.mortuusars.salt.mixin;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.configuration.Configuration;
import io.github.mortuusars.salt.helper.CallStackHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemModelResolver.class)
public class ItemRendererMixin {
    @Unique
    private static final Identifier SALT_OVERLAY = Salt.resource("item/salted_overlay");

    @Inject(method = "appendItemLayers", at = @At("TAIL"))
    private void salt$addOverlay(ItemStackRenderState renderState, ItemStack stack, ItemDisplayContext displayContext, Level level, ItemOwner owner, int seed, CallbackInfo ci) {
        if (Configuration.SALTED_OVERLAY_ENABLED.get() && Salting.isSalted(stack) && !CallStackHelper.isCalledFrom(CallStackHelper.ITEM_IN_HAND)) {
            if (!Salting.isSalted(stack)) return;

            Minecraft.getInstance().getModelManager()
                    .getItemModel(SALT_OVERLAY)
                    .update(renderState, stack, (ItemModelResolver) (Object) this, displayContext,
                            level instanceof ClientLevel c ? c : null, owner, seed);

        }
    }
}
