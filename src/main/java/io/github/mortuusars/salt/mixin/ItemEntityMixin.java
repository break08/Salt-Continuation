package io.github.mortuusars.salt.mixin;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.configuration.Configuration;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public class ItemEntityMixin {
    @Unique
    private static void salt_Continuation$dissolve(ItemEntity itemEntity, ServerLevel sLevel){
        itemEntity.kill();
        Vec3 center = Vec3.atCenterOf(itemEntity.blockPosition());
        RandomSource random = itemEntity.level().getRandom();
        itemEntity.level().playSound(null, center.x, center.y, center.z, Salt.Sounds.MELT.get(), SoundSource.BLOCKS, 0.9f,
                random.nextFloat() * 0.2f + 0.9f);

        for (int i = 0; i < 12; i++) {
            sLevel.sendParticles(Salt.ParticleTypes.EATING_SALT.get(), center.x + random.nextGaussian() * 0.45f,
                    center.y + random.nextGaussian() * 0.45f, center.z + random.nextGaussian() * 0.45f,
                    1, 0f, 0f, 0f, 0f);
        }
    }

    @Unique
    private static void dissolve_into(ItemEntity itemEntity, ServerLevel sLevel, ItemStack newItem){
        itemEntity.setItem(newItem);
        Vec3 center = Vec3.atCenterOf(itemEntity.blockPosition());
        RandomSource random = itemEntity.level().getRandom();
        itemEntity.level().playSound(null, center.x, center.y, center.z, Salt.Sounds.MELT.get(), SoundSource.BLOCKS, 0.9f,
                random.nextFloat() * 0.2f + 0.9f);

        for (int i = 0; i < 12; i++) {
            sLevel.sendParticles(Salt.ParticleTypes.EATING_SALT.get(), center.x + random.nextGaussian() * 0.45f,
                    center.y + random.nextGaussian() * 0.45f, center.z + random.nextGaussian() * 0.45f,
                    1, 0f, 0f, 0f, 0f);
        }

    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void onTick(CallbackInfo ci){
        ItemEntity itemEntity = (ItemEntity)(Object)this;
        if (Configuration.INSTANT_DISSOLVING_SALT_ITEM_WHEN_DROPPING_IN_WATER.get()
                && itemEntity.isInWaterOrRain()
                && itemEntity.level() instanceof ServerLevel sLevel) {
            ItemStack isRender = itemEntity.getItem();
            if (isRender.is(Salt.ItemTags.DISSOLVABLE_SALT_ITEMS)) {
                salt_Continuation$dissolve(itemEntity, sLevel);
            }

            if (Salting.isSalted(isRender)) {
                ItemStack newItem = Salting.unSalted(itemEntity.getItem());
                dissolve_into(itemEntity, sLevel, newItem);
            }

            if (isRender.is(Salt.Items.DEEPSLATE_ROCK_SALT_ORE.get().asItem())){
                dissolve_into(itemEntity, sLevel, new ItemStack(Blocks.DEEPSLATE.asItem()));
            }

            if (isRender.is(Salt.Items.ROCK_SALT_ORE.get().asItem())){
                dissolve_into(itemEntity, sLevel, new ItemStack(Blocks.STONE.asItem()));
            }
        }
    }
}