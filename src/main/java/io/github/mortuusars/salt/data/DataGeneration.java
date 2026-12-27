package io.github.mortuusars.salt.data;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.data.provider.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Salt.ID)
public class DataGeneration
{
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();

        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, new Advancements(generator, lookupProvider));
        generator.addProvider(true,
                new LootTableProvider(packOutput, Collections.emptySet(),
                        List.of(new LootTableProvider.SubProviderEntry(LootTables.BlockLoot::new, LootContextParamSets.BLOCK),
                                new LootTableProvider.SubProviderEntry(LootTables.GameplayLoot::new, LootContextParamSets.EMPTY)),
                        event.getLookupProvider()));
        event.createProvider(Recipes.Runner::new);
        BlockTags blockTags = new BlockTags(generator, lookupProvider);
        generator.addProvider(true, blockTags);
        generator.addProvider(true, new ItemTags(packOutput, lookupProvider));
        generator.addProvider(true, new BiomeTags(generator, lookupProvider));
        generator.addProvider(true, new WorldGen(packOutput, lookupProvider));

        generator.addProvider(true, new Sounds(generator));
    }
}