package io.github.mortuusars.salt.event;

import io.github.mortuusars.salt.Salt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class CommonEvents {
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // 'randomTick' is used in mixin to convert Water Cauldron to Salt Cauldron:
            Blocks.WATER_CAULDRON.isRandomlyTicking = true;
            Blocks.WATER_CAULDRON.getStateDefinition().getPossibleStates()
                    .forEach(BlockState::initCache);

            Salt.registerDispenserBehaviors();
        });
    }
}
