package io.github.mortuusars.salt.compat.create_fly;

import com.zurrtum.create.AllBlocks;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class CreateCompat {
    public static boolean isBlazeBurnerUnder(BlockPos blockPos, Level level) {
        int theUnder = blockPos.getY() - 1;
        BlockPos newPos = new BlockPos(blockPos.getX(), theUnder, blockPos.getZ());
        return level.getBlockState(newPos).is(AllBlocks.BLAZE_BURNER) || level.getBlockState(newPos).is(AllBlocks.LIT_BLAZE_BURNER);
    }

    public static boolean isBlazeBurnerActive(BlockPos blockPos, Level level) {
        if (!isBlazeBurnerUnder(blockPos, level)) return false;
        int theUnder = blockPos.getY() - 1;
        BlockPos newPos = new BlockPos(blockPos.getX(), theUnder, blockPos.getZ());
        if (level.getBlockEntity(newPos) instanceof BlazeBurnerBlockEntity blazeBurnerBlockEntity) {
            return (blazeBurnerBlockEntity.getRemainingBurnTime() != 0) || (blazeBurnerBlockEntity.isCreative());
        } else return level.getBlockState(newPos).is(AllBlocks.LIT_BLAZE_BURNER);
    }
}

