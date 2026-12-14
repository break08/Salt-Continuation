package io.github.mortuusars.salt.init;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.block.SaltBlock;
import io.github.mortuusars.salt.block.SaltCauldronBlock;
import io.github.mortuusars.salt.block.SaltClusterBlock;
import io.github.mortuusars.salt.block.SaltSandBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class Blocks {
    public static final ColoredFallingBlock SALT_BLOCK = register("salt_block",
            new SaltSandBlock(new ColorRGBA(0xe7d5cf), BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.SAND)
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .randomTicks()),
            true
    );

    public static final SaltBlock ROCK_SALT_ORE = register("rock_salt_ore",
            new SaltBlock(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .randomTicks()
                    .strength(2.5F)
                    .requiresCorrectToolForDrops()
                    .sound(Salt.Sounds.Types.SALT)),
            true
            );
    public static final SaltBlock DEEPSLATE_ROCK_SALT_ORE = register("deepslate_rock_salt_ore",
            new SaltBlock(net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(ROCK_SALT_ORE)
                    .mapColor(MapColor.COLOR_GRAY)),
            true
    );

    public static final SaltBlock RAW_ROCK_SALT_BLOCK =register("raw_rock_salt_block",
            new SaltBlock(BlockBehaviour.Properties.ofFullCopy(ROCK_SALT_ORE)
                    .sound(Salt.Sounds.Types.SALT_CLUSTER)),
            true
    );

    public static final SaltClusterBlock SALT_CLUSTER = register("salt_cluster",
            new SaltClusterBlock(7, 3, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .noOcclusion()
                    .randomTicks()
                    .strength(1.5F)
                    .sound(Salt.Sounds.Types.SALT_CLUSTER)
                    .lightLevel(state -> 3)
                    .dynamicShape()),true);

    public static final SaltClusterBlock LARGE_SALT_BUD = register("large_salt_bud",
            new SaltClusterBlock(5, 3, BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                    .lightLevel(state -> 2)
                    .sound(Salt.Sounds.Types.LARGE_SALT_BUD)),true);

    public static final SaltClusterBlock MEDIUM_SALT_BUD = register("medium_salt_bud",
            new SaltClusterBlock(4, 3, BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                    .lightLevel(state -> 2)
                    .sound(Salt.Sounds.Types.MEDIUM_SALT_BUD)),true);

    public static final SaltClusterBlock SMALL_SALT_BUD = register("small_salt_bud",
            new SaltClusterBlock(3, 4, BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                    .lightLevel(state -> 1)
                    .sound(Salt.Sounds.Types.SMALL_SALT_BUD)),true);

    public static final SaltCauldronBlock SALT_CAULDRON = register("salt_cauldron",
            new SaltCauldronBlock(Biome.Precipitation.RAIN, CauldronInteraction.EMPTY, BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.CAULDRON)),true);

    public static final SaltBlock SALT_LAMP = register("salt_lamp",
            new SaltBlock(net.minecraft.world.level.block.Blocks.SPRUCE_SLAB.defaultBlockState(),
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_ORANGE)
                            .sound(Salt.Sounds.Types.SALT)
                            .randomTicks()
                            .strength(2f)
                            .lightLevel(blockState -> 15)),true);

    public static <T extends Block> T register(String name, T block, boolean shouldRegisterItem) {
        // Register the block and its item.
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("salt", name);

        // Sometimes, you may not want to register an item for the block.
        // Eg: if it's a technical block like `minecraft:air` or `minecraft:end_gateway`
        if (shouldRegisterItem) {
            BlockItem blockItem = new BlockItem(block, new Item.Properties());
            Registry.register(BuiltInRegistries.ITEM, id, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static void init(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register((event) -> {
            event.accept(SALT_BLOCK.asItem());
            event.accept(ROCK_SALT_ORE.asItem());
            event.accept(DEEPSLATE_ROCK_SALT_ORE.asItem());
            event.accept(RAW_ROCK_SALT_BLOCK.asItem());
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register((event) -> {
            event.accept(SMALL_SALT_BUD.asItem());
            event.accept(MEDIUM_SALT_BUD.asItem());
            event.accept(LARGE_SALT_BUD.asItem());
            event.accept(SALT_CLUSTER.asItem());
            event.accept(SALT_LAMP.asItem());
        });
    }
}
