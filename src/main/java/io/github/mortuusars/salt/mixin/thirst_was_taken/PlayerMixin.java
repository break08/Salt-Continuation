package io.github.mortuusars.salt.mixin.thirst_was_taken;

import dev.ghen.thirst.content.thirst.PlayerThirst;
import dev.ghen.thirst.foundation.common.capability.ModAttachment;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.configuration.Configuration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class PlayerMixin {
    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void completeUsingItem (Level pLevel, ItemStack pFood, CallbackInfoReturnable<ItemStack> cir){
        LivingEntity entity = (LivingEntity)(Object)this;
        if (entity instanceof ServerPlayer player
                && Salting.isSalted(pFood)
                && Configuration.DEHYDRATED_WHEN_EATING_SALTED_STUFF.get()){
            int default_dehydration = Configuration.DEHYDRATION_AMOUNT_WHEN_EAT_SALTED_STUFF.get();
            PlayerThirst cap = player.getData(ModAttachment.PLAYER_THIRST);
            if (cap.getQuenched() >= default_dehydration){
                cap.setQuenched(cap.getQuenched() - default_dehydration);
            } else if (cap.getQuenched() < default_dehydration && cap.getQuenched() > 0){
                int not_minus = default_dehydration - cap.getQuenched();
                cap.setQuenched(0);
                cap.setThirst(cap.getThirst() - not_minus);
            } else {
                cap.setThirst(Mth.clamp(cap.getThirst() - default_dehydration, 0, 20));
            }
        }
    }
}
