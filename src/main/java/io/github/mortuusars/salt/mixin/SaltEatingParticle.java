package io.github.mortuusars.salt.mixin;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class SaltEatingParticle{
    @Inject(method = "triggerItemUseEffects", at = @At(value = "HEAD"))
    public void completeSpawn(ItemStack pStack, int pAmount, CallbackInfo ci){
        LivingEntity entity = (LivingEntity)(Object)this;
        Vec3 vec3 = new Vec3(((double) entity.getRandom().nextFloat() - (double)0.5F) * 0.1, Math.random() * 0.1 + 0.1, (double)0.0F);
        vec3 = vec3.xRot(-entity.getXRot() * ((float)Math.PI / 180F));
        vec3 = vec3.yRot(-entity.getYRot() * ((float)Math.PI / 180F));
        double d0 = (double)(-entity.getRandom().nextFloat()) * 0.6 - 0.3;
        Vec3 vec31 = new Vec3(((double) entity.getRandom().nextFloat() - (double)0.5F) * 0.3, d0, 0.6);
        vec31 = vec31.xRot(-entity.getXRot() * ((float)Math.PI / 180F));
        vec31 = vec31.yRot(-entity.getYRot() * ((float)Math.PI / 180F));
        vec31 = vec31.add(entity.getX(), entity.getEyeY(), entity.getZ());
        if (!Salting.isSalted(pStack)) return;
        for (int i = 0; i < 16; ++i) {
            entity.level().addParticle(Salt.ParticleTypes.EATING_SALT.get(), vec31.x, vec31.y, vec31.z, vec3.x, vec3.y + 0.05, vec3.z);
        }
    }
}