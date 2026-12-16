package io.github.mortuusars.salt.mixin;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.compat.dehydration.DehydrationCompat;
import io.github.mortuusars.salt.configuration.Configuration;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class WhyDidYouNotWorkLol {
    @Inject(method = "finishUsingItem", at = @At(value = "RETURN"), cancellable = true)
    public void eat(ItemStack itemStack, Level level, LivingEntity livingEntity, CallbackInfoReturnable<ItemStack> cir){
        if (livingEntity instanceof Player player) {
            ItemStack pStack = player.getUseItem();
            FoodProperties foodProperties = pStack.get(DataComponents.FOOD);
            if (!Salting.isSalted(pStack) || foodProperties == null)
                return;
            Salting.FoodValue additionalFoodValues = Salting.getAdditionalFoodValue(pStack);

            player.getFoodData().eat(foodProperties.nutrition() + additionalFoodValues.nutrition(),
                    foodProperties.saturation() + additionalFoodValues.saturationModifier());

            if (FabricLoader.getInstance().isModLoaded("dehydration") && Configuration.DEHYDRATED_WHEN_EATING_SALTED_STUFF.get()){
                DehydrationCompat.dehydrating(player);
            }

            if (player instanceof ServerPlayer serverPlayer && !serverPlayer.isCreative())
                Salt.Advancements.SALTED_FOOD_CONSUMED.trigger(serverPlayer);

            cir.cancel();
        }
    }
}
