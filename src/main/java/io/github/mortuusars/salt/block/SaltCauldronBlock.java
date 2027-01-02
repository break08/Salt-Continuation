package io.github.mortuusars.salt.block;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.compat.create_fly.CreateCompat;
import io.github.mortuusars.salt.helper.Heater;
import io.github.mortuusars.salt.removed.LolEnchantmentHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class SaltCauldronBlock extends LayeredCauldronBlock {
    private final Biome.Precipitation fillPredicate;

    public SaltCauldronBlock(Biome.Precipitation precipitationType, CauldronInteraction.Dispatcher interactions, BlockBehaviour.Properties properties) {
        super(precipitationType, interactions, properties);
        this.fillPredicate = precipitationType;
    }

    @Override
    public void destroy(@NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockState state) {
        super.destroy(level, pos, state);
        if (level instanceof ServerLevel serverLevel)
            dropContents(serverLevel, state, pos, null);
    }

    @Override
    public @NotNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos,
                                                     Player player, @NonNull BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty()) {
            if (level instanceof ServerLevel serverLevel) {
                dropContents(serverLevel, state, pos, player);
                serverLevel.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                serverLevel.playSound(null, pos, Salt.Sounds.SALT_CAULDRON_REMOVE_SALT, SoundSource.BLOCKS, 0.8F, serverLevel.getRandom().nextFloat() * 0.2f + 0.9f);
                if (player instanceof ServerPlayer serverPlayer && !serverPlayer.isCreative())
                    Salt.Advancements.SALT_EVAPORATED.trigger(serverPlayer);
            }

            return InteractionResult.SUCCESS_SERVER;
        }

        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
        return new ItemStack(Blocks.CAULDRON);
    }

    protected void dropContents(ServerLevel level, BlockState state, BlockPos pos, @Nullable Player player) {
        Identifier lootTablePath = Salt.resource("cauldron_evaporation/salt_" + getFullnessString(state));
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, lootTablePath);
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(key);

        LootParams lootParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, new ItemStack(Salt.Items.SALT))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.BLOCK);

        List<ItemStack> randomItems = lootTable.getRandomItems(lootParams);

        for (ItemStack itemStack : randomItems) {
            float x = pos.getX() + 0.4f + level.getRandom().nextFloat() * 0.2f;
            float y = pos.getY() + 0.7f + level.getRandom().nextFloat() * 0.2f;
            float z = pos.getZ() + 0.4f + level.getRandom().nextFloat() * 0.2f;
            ItemEntity itementity = new ItemEntity(level, x, y, z, itemStack);
            itementity.setPickUpDelay(5);
            level.addFreshEntity(itementity);
        }
    }

    protected String getFullnessString(BlockState state) {
        return switch (state.getValue(LEVEL)) {
            case 1 -> "level_1";
            case 2 -> "level_2";
            default -> "full";
        };
    }

    @Override
    public void entityInside(@NonNull BlockState state, Level level, BlockPos pos, @NonNull Entity entity,
                             @NonNull InsideBlockEffectApplier applier, boolean isPrecise) {
        if ((Heater.isHeatSource(level.getBlockState(pos.below())) ||
                (FabricLoader.getInstance().isModLoaded("create")
                        && CreateCompat.isBlazeBurnerActive(pos, level)
                ))) {
            if (!entity.fireImmune() && entity instanceof LivingEntity && LolEnchantmentHelper.hasFrostWalker((LivingEntity) entity)) {
                entity.hurt(level.damageSources().onFire(), 1f);
            }
        }
    }

    @Override
    public void handlePrecipitation(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, Biome.@NotNull Precipitation precipitation) {
        if (CauldronBlock.shouldHandlePrecipitation(level, precipitation) && (Heater.isHeatSource(level.getBlockState(pos.below())) ||
                (FabricLoader.getInstance().isModLoaded("create")
                        && CreateCompat.isBlazeBurnerActive(pos, level)
                )) && this.fillPredicate == precipitation) {
            if (precipitation == Biome.Precipitation.RAIN) {
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            } else if (precipitation == Biome.Precipitation.SNOW) {
                level.setBlockAndUpdate(pos, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState());
                level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
            }
        }
    }

    @Override
    protected boolean canReceiveStalactiteDrip(@NotNull Fluid fluid) {
        return true;
    }

    @Override
    protected void receiveStalactiteDrip(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Fluid fluid) {
        if (fluid == Fluids.LAVA) {
            level.setBlockAndUpdate(pos, Blocks.LAVA_CAULDRON.defaultBlockState());
            level.levelEvent(LevelEvent.SOUND_DRIP_LAVA_INTO_CAULDRON, pos, 0);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        else if ((Heater.isHeatSource(level.getBlockState(pos.below())) ||
                (FabricLoader.getInstance().isModLoaded("create")
                        && CreateCompat.isBlazeBurnerActive(pos, level)
                ))) {
            // Fluid drop evaporates
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.BLOCKS, 0.5f, level.getRandom().nextFloat() * 0.2f + 0.9f);
        }
        else if (fluid == Fluids.WATER) {
            level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
            level.levelEvent(LevelEvent.SOUND_DRIP_WATER_INTO_CAULDRON, pos, 0);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
    }
}