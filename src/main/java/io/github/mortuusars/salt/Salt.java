package io.github.mortuusars.salt;

import io.github.mortuusars.salt.advancement.HarvestSaltCrystalTrigger;
import io.github.mortuusars.salt.advancement.SaltEvaporationTrigger;
import io.github.mortuusars.salt.advancement.SaltedFoodConsumedTrigger;
import io.github.mortuusars.salt.block.SaltBlock;
import io.github.mortuusars.salt.block.SaltCauldronBlock;
import io.github.mortuusars.salt.block.SaltClusterBlock;
import io.github.mortuusars.salt.block.SaltSandBlock;
import io.github.mortuusars.salt.configuration.Configuration;
import io.github.mortuusars.salt.crafting.recipe.SaltingRecipe;
import io.github.mortuusars.salt.event.CommonEvents;
import io.github.mortuusars.salt.item.SaltItem;
import io.github.mortuusars.salt.world.feature.MineralDepositFeature;
import io.github.mortuusars.salt.world.feature.configurations.MineralDepositConfiguration;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class Salt implements ModInitializer
{
    public static final String ID = "salt";

    public static final SimpleParticleType EATING_PARTICLE = FabricParticleTypes.simple();

    public static final CauldronInteraction.Dispatcher SALT_INTERACTIONS =
            new CauldronInteraction.Dispatcher();

    @Override
    public void onInitialize() {

        // Register our custom particle type in the mod initializer.
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(ID, "eating_salt"), EATING_PARTICLE);

        Configuration.init();
        Configuration.onConfigLoad();
        Configuration.onConfigReload();

        Blocks.init();
        Items.init();
        Sounds.init();
        RecipeSerializers.init();
        WorldGenFeatures.init();

        Advancements.init();
        CommonEvents.onCommonSetup();

        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                PlacedFeatures.MINERAL_ROCK_SALT_PLACED_KEY
        );

        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(
                        Registries.PLACED_FEATURE,
                        Identifier.fromNamespaceAndPath("salt", "salt_ore")
                )
        );

        BiomeModifications.addFeature(
                BiomeSelectors.foundInOverworld(),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(
                        Registries.PLACED_FEATURE,
                        Identifier.fromNamespaceAndPath("salt", "deepslate_salt_ore")
                )
        );
    }


    public static class Blocks {
        public static final ColoredFallingBlock SALT_BLOCK = register("salt_block",
                p -> new SaltSandBlock(new ColorRGBA(0xe7d5cf), p),
                BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.SAND)
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .randomTicks(),
                true);

        public static final SaltBlock ROCK_SALT_ORE = register("rock_salt_ore",
                p -> new SaltBlock(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), p),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .randomTicks()
                        .strength(2.5F)
                        .requiresCorrectToolForDrops()
                        .sound(Salt.Sounds.Types.SALT),
                true);

        public static final SaltBlock DEEPSLATE_ROCK_SALT_ORE = register("deepslate_rock_salt_ore",
                p -> new SaltBlock(net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState(), p),
                BlockBehaviour.Properties.ofFullCopy(ROCK_SALT_ORE)
                        .mapColor(MapColor.COLOR_GRAY),
                true);

        public static final SaltBlock RAW_ROCK_SALT_BLOCK = register("raw_rock_salt_block",
                p -> new SaltBlock(p),
                BlockBehaviour.Properties.ofFullCopy(ROCK_SALT_ORE)
                        .sound(Salt.Sounds.Types.SALT_CLUSTER),
                true);

        public static final SaltClusterBlock SALT_CLUSTER = register("salt_cluster",
                p -> new SaltClusterBlock(7, 3, p),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_LIGHT_GRAY)
                        .noOcclusion()
                        .randomTicks()
                        .strength(1.5F)
                        .sound(Salt.Sounds.Types.SALT_CLUSTER)
                        .lightLevel(state -> 3)
                        .dynamicShape(),
                true);

        public static final SaltClusterBlock LARGE_SALT_BUD = register("large_salt_bud",
                p -> new SaltClusterBlock(5, 3, p),
                BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                        .lightLevel(state -> 2)
                        .sound(Salt.Sounds.Types.LARGE_SALT_BUD),
                true);

        public static final SaltClusterBlock MEDIUM_SALT_BUD = register("medium_salt_bud",
                p -> new SaltClusterBlock(4, 3, p),
                BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                        .lightLevel(state -> 2)
                        .sound(Salt.Sounds.Types.MEDIUM_SALT_BUD),
                true);

        public static final SaltClusterBlock SMALL_SALT_BUD = register("small_salt_bud",
                p -> new SaltClusterBlock(3, 4, p),
                BlockBehaviour.Properties.ofFullCopy(SALT_CLUSTER)
                        .lightLevel(state -> 1)
                        .sound(Salt.Sounds.Types.SMALL_SALT_BUD),
                true);

        public static final SaltCauldronBlock SALT_CAULDRON = register("salt_cauldron",
                p -> new SaltCauldronBlock(Biome.Precipitation.RAIN, SALT_INTERACTIONS, p),
                BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.CAULDRON),
                true);

        public static final SaltBlock SALT_LAMP = register("salt_lamp",
                p -> new SaltBlock(net.minecraft.world.level.block.Blocks.SPRUCE_SLAB.defaultBlockState(), p),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_ORANGE)
                        .sound(Salt.Sounds.Types.SALT)
                        .randomTicks()
                        .strength(2f)
                        .lightLevel(state -> 15),
                true);

        private static <T extends Block> T register(String name,
                                                    Function<BlockBehaviour.Properties, T> factory,
                                                    BlockBehaviour.Properties properties,
                                                    boolean shouldRegisterItem) {
            ResourceKey<Block> blockKey = keyOfBlock(name);
            T block = factory.apply(properties.setId(blockKey));
            Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

            if (shouldRegisterItem) {
                ResourceKey<Item> itemKey = keyOfItem(name);
                BlockItem blockItem = new BlockItem(block,
                        new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
                Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
            }

            return block;
        }

        private static ResourceKey<Block> keyOfBlock(String name) {
            return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ID, name));
        }

        private static ResourceKey<Item> keyOfItem(String name) {
            return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ID, name));
        }

        public static void init(){
            CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register((event) -> {
                event.accept(SALT_BLOCK.asItem());
                event.accept(ROCK_SALT_ORE.asItem());
                event.accept(DEEPSLATE_ROCK_SALT_ORE.asItem());
                event.accept(RAW_ROCK_SALT_BLOCK.asItem());
            });

            CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((event) -> {
                event.accept(SMALL_SALT_BUD.asItem());
                event.accept(MEDIUM_SALT_BUD.asItem());
                event.accept(LARGE_SALT_BUD.asItem());
                event.accept(SALT_CLUSTER.asItem());
                event.accept(SALT_LAMP.asItem());
            });
        }
    }

    public static class Items {
        public static final Item SALT = register("salt", SaltItem::new,
                new Item.Properties());
        public static final Item RAW_ROCK_SALT = register("raw_rock_salt", Item::new,
                new Item.Properties());

        public static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties settings) {
            // Create the item key.
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ID, name));

            // Create the item instance.
            T item = itemFactory.apply(settings.setId(itemKey));

            // Register the item.
            Registry.register(BuiltInRegistries.ITEM, itemKey, item);

            return item;
        }

        public static void init(){
            CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register((event) -> {
                event.accept(SALT);
                event.accept(RAW_ROCK_SALT);
            });
        }

    }

    public static MutableComponent translate(String key, Object... args) {
        return Component.translatable(key, args);
    }

    public static Identifier resource(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static void registerDispenserBehaviors() {
        DispenserBlock.registerBehavior(Items.SALT, Melting.SALT_DISPENSER_BEHAVIOR);
    }

    public static class Advancements {
        public static final SaltEvaporationTrigger SALT_EVAPORATED = register("salt:salt_evaporated", new SaltEvaporationTrigger());
        public static final SaltedFoodConsumedTrigger SALTED_FOOD_CONSUMED = register("salt:salted_food_consumed", new SaltedFoodConsumedTrigger());
        public static final HarvestSaltCrystalTrigger HARVEST_SALT_CRYSTAL = register("salt:harvest_salt_crystal", new HarvestSaltCrystalTrigger());

        private static <T extends CriterionTrigger<?>> T register(final String name, final T criterion) {
            return (T)(Registry.register(BuiltInRegistries.TRIGGER_TYPES, name, criterion));
        }

        public static void init(){

        }
    }

    public static class Sounds {
        public static final SoundEvent SALT_DISSOLVE = registerBlockSound("salt.dissolve");
        public static final SoundEvent MELT = registerBlockSound("melt");
        public static final SoundEvent CAULDRON_EVAPORATE = registerBlockSound("cauldron.evaporate");
        public static final SoundEvent BUBBLE_POP = registerBlockSound("bubble_pop");
        public static final SoundEvent SALT_CAULDRON_REMOVE_SALT = registerBlockSound("salt_cauldron.remove_salt");

        public static final SoundEvent SALT_BREAK = registerBlockSound("salt.break");
        public static final SoundEvent SALT_STEP = registerBlockSound("salt.step");
        public static final SoundEvent SALT_PLACE = registerBlockSound("salt.place");
        public static final SoundEvent SALT_HIT = registerBlockSound("salt.hit");
        public static final SoundEvent SALT_FALL = registerBlockSound("salt.fall");

        public static final SoundEvent SALT_CLUSTER_BREAK = registerBlockSound("salt_cluster.break");
        public static final SoundEvent SALT_CLUSTER_STEP = registerBlockSound("salt_cluster.step");
        public static final SoundEvent SALT_CLUSTER_PLACE = registerBlockSound("salt_cluster.place");
        public static final SoundEvent SALT_CLUSTER_HIT = registerBlockSound("salt_cluster.hit");
        public static final SoundEvent SALT_CLUSTER_FALL = registerBlockSound("salt_cluster.fall");

        public static final SoundEvent LARGE_SALT_BUD_BREAK = registerBlockSound("large_salt_bud.break");
        public static final SoundEvent LARGE_SALT_BUD_STEP = registerBlockSound("large_salt_bud.step");
        public static final SoundEvent LARGE_SALT_BUD_PLACE = registerBlockSound("large_salt_bud.place");
        public static final SoundEvent LARGE_SALT_BUD_HIT = registerBlockSound("large_salt_bud.hit");
        public static final SoundEvent LARGE_SALT_BUD_FALL = registerBlockSound("large_salt_bud.fall");

        public static final SoundEvent MEDIUM_SALT_BUD_BREAK = registerBlockSound("medium_salt_bud.break");
        public static final SoundEvent MEDIUM_SALT_BUD_STEP = registerBlockSound("medium_salt_bud.step");
        public static final SoundEvent MEDIUM_SALT_BUD_PLACE = registerBlockSound("medium_salt_bud.place");
        public static final SoundEvent MEDIUM_SALT_BUD_HIT = registerBlockSound("medium_salt_bud.hit");
        public static final SoundEvent MEDIUM_SALT_BUD_FALL = registerBlockSound("medium_salt_bud.fall");

        public static final SoundEvent SMALL_SALT_BUD_BREAK = registerBlockSound("small_salt_bud.break");
        public static final SoundEvent SMALL_SALT_BUD_STEP = registerBlockSound("small_salt_bud.step");
        public static final SoundEvent SMALL_SALT_BUD_PLACE = registerBlockSound("small_salt_bud.place");
        public static final SoundEvent SMALL_SALT_BUD_HIT = registerBlockSound("small_salt_bud.hit");
        public static final SoundEvent SMALL_SALT_BUD_FALL = registerBlockSound("small_salt_bud.fall");

        private static SoundEvent registerBlockSound(String id) {
            Identifier identifier = Identifier.fromNamespaceAndPath("salt", id);
            return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
        }

        public static class Types {
            public static final SoundType SALT = new SoundType(1.0f, 1.0f,
                    SALT_BREAK,
                    SALT_STEP,
                    SALT_PLACE,
                    SALT_HIT,
                    SALT_FALL);
            public static final SoundType SALT_CLUSTER = new SoundType(1.0f, 1.0f,
                    SALT_CLUSTER_BREAK,
                    SALT_CLUSTER_STEP,
                    SALT_CLUSTER_PLACE,
                    SALT_CLUSTER_HIT,
                    SALT_CLUSTER_FALL);

            public static final SoundType LARGE_SALT_BUD = new SoundType(1.0f, 1.0f,
                    LARGE_SALT_BUD_BREAK,
                    LARGE_SALT_BUD_STEP,
                    LARGE_SALT_BUD_PLACE,
                    LARGE_SALT_BUD_HIT,
                    LARGE_SALT_BUD_FALL);

            public static final SoundType MEDIUM_SALT_BUD = new SoundType(1.0f, 1.0f,
                    MEDIUM_SALT_BUD_BREAK,
                    MEDIUM_SALT_BUD_STEP,
                    MEDIUM_SALT_BUD_PLACE,
                    MEDIUM_SALT_BUD_HIT,
                    MEDIUM_SALT_BUD_FALL);

            public static final SoundType SMALL_SALT_BUD = new SoundType(1.0f, 1.0f,
                    SMALL_SALT_BUD_BREAK,
                    SMALL_SALT_BUD_STEP,
                    SMALL_SALT_BUD_PLACE,
                    SMALL_SALT_BUD_HIT,
                    SMALL_SALT_BUD_FALL);
        }

        public static void init(){

        }
    }

    public static class ItemTags {
        public static final TagKey<Item> CAN_BE_SALTED = bind(
                Salt.resource("can_be_salted")
        );

        public static final TagKey<Item> FORGE_SALTS = bind(
                Identifier.fromNamespaceAndPath("c", "salts"));

        public static final TagKey<Item> FORGE_TORCHES = bind(
                Identifier.parse("c:torches"));

        public static final TagKey<Item> DISSOLVABLE_SALT_ITEMS = bind(
                Salt.resource("can_be_dissolved"));

        private static TagKey<Item> bind(Identifier rl) {
            return TagKey.create(Registries.ITEM, rl);
        }
    }

    public static class BlockTags {
        public static final TagKey<Block> HEATERS = create(
                Salt.resource("heaters"));
        public static final TagKey<Block> SALT_CLUSTER_GROWABLES = create(
                Salt.resource("salt_cluster_growables"));
        public static final TagKey<Block> SALT_DISSOLVABLES = create(
                Salt.resource("salt_dissolvables"));
        public static final TagKey<Block> MELTABLES = create(
                Salt.resource("meltables"));
        public static final TagKey<Block> SALT_CLUSTER_REPLACEABLES = create(
                Salt.resource("salt_cluster_replaceables"));

        private static TagKey<Block> create(Identifier string) {
            return TagKey.create(Registries.BLOCK, string);
        }
    }

    public static class BiomeTags {
        public static final TagKey<Biome> HAS_ROCK_SALT_DEPOSITS = TagKey.create(Registries.BIOME, Salt.resource("has_rock_salt_deposits"));
    }

    public static class RecipeSerializers {
        public static final RecipeSerializer<SaltingRecipe> SALTING = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath("salt", "salting"),
                new RecipeSerializer<>(SaltingRecipe.Serializer.CODEC, SaltingRecipe.Serializer.STREAM_CODEC)
        );

        public static void init() {}
    }

    public static class WorldGenFeatures {
        public static final Feature<MineralDepositConfiguration> MINERAL_DEPOSIT = Registry.register(
                BuiltInRegistries.FEATURE,
                Identifier.fromNamespaceAndPath(Salt.ID, "mineral_deposit"),
                new MineralDepositFeature(MineralDepositConfiguration.CODEC)
        );

        public static void init(){

        }
    }

    public static class PlacedFeatures {

        public static final ResourceKey<PlacedFeature> MINERAL_ROCK_SALT_PLACED_KEY = createKey("mineral_rock_salt");

        public static void bootstrap(BootstrapContext<PlacedFeature> context) {
            HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

            register(context, MINERAL_ROCK_SALT_PLACED_KEY, configuredFeatures.getOrThrow(ConfiguredFeatures.MINERAL_ROCK_SALT),
                    CountPlacement.of(1),
                    RarityFilter.onAverageOnceEvery(8),
                    InSquarePlacement.spread(),
                    HeightRangePlacement.uniform(VerticalAnchor.absolute(-5), VerticalAnchor.absolute(110)),
                    BiomeFilter.biome());
        }


        @SuppressWarnings("SameParameterValue")
        private static ResourceKey<PlacedFeature> createKey(String name) {
            return ResourceKey.create(Registries.PLACED_FEATURE, Salt.resource(name));
        }

        private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration,
                                     List<PlacementModifier> modifiers) {
            context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
        }

        @SuppressWarnings("SameParameterValue")
        private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration,
                                     PlacementModifier... modifiers) {
            register(context, key, configuration, List.of(modifiers));
        }
    }

    public static class ConfiguredFeatures {

        public static final ResourceKey<ConfiguredFeature<?, ?>> MINERAL_ROCK_SALT = registerKey("mineral_rock_salt");

        private static final Supplier<MineralDepositConfiguration.DepositBlockStateInfo> ROCK_SALT_STONE_BLOCKS = () -> MineralDepositConfiguration.blockStateInfo(
                new WeightedStateProvider(net.minecraft.util.random.WeightedList.<BlockState>builder()
                        .add(Blocks.ROCK_SALT_ORE.defaultBlockState(), 8)
                        .add(Blocks.RAW_ROCK_SALT_BLOCK.defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(net.minecraft.tags.BlockTags.STONE_ORE_REPLACEABLES));

        private static final Supplier<MineralDepositConfiguration.DepositBlockStateInfo> ROCK_SALT_DEEPSLATE_BLOCKS = () -> MineralDepositConfiguration.blockStateInfo(
                new WeightedStateProvider(net.minecraft.util.random.WeightedList.<BlockState>builder()
                        .add(Blocks.DEEPSLATE_ROCK_SALT_ORE.defaultBlockState(), 8)
                        .add(Blocks.RAW_ROCK_SALT_BLOCK.defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(net.minecraft.tags.BlockTags.DEEPSLATE_ORE_REPLACEABLES));

        private static final Supplier<MineralDepositConfiguration.DepositBlockStateInfo> ROCK_SALT_CLUSTERS = () -> MineralDepositConfiguration.blockStateInfo(
                new WeightedStateProvider(net.minecraft.util.random.WeightedList.<BlockState>builder()
                        .add(Blocks.SALT_CLUSTER.defaultBlockState(), 16)
                        .add(Blocks.LARGE_SALT_BUD.defaultBlockState(), 2)
                        .add(Blocks.MEDIUM_SALT_BUD.defaultBlockState(), 1)
                        .add(Blocks.SMALL_SALT_BUD.defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(BlockTags.SALT_CLUSTER_REPLACEABLES));

        public static void bootstrap(BootstrapContext<ConfiguredFeature<?,?>> context) {
            register(context, MINERAL_ROCK_SALT, WorldGenFeatures.MINERAL_DEPOSIT, new MineralDepositConfiguration(
                    List.of(ROCK_SALT_STONE_BLOCKS.get(), ROCK_SALT_DEEPSLATE_BLOCKS.get()), ROCK_SALT_CLUSTERS.get()));
        }

        public static ResourceKey<ConfiguredFeature<?,?>> registerKey(String name) {
            return ResourceKey.create(Registries.CONFIGURED_FEATURE, Salt.resource(name));
        }

        @SuppressWarnings("SameParameterValue")
        private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?,?>> context,
                                                                                              ResourceKey<ConfiguredFeature<?,?>> key, F feature, FC configuration) {
            context.register(key, new ConfiguredFeature<>(feature, configuration));
        }
    }

}
