package io.github.mortuusars.salt;

import io.github.mortuusars.salt.advancement.HarvestSaltCrystalTrigger;
import io.github.mortuusars.salt.advancement.SaltEvaporationTrigger;
import io.github.mortuusars.salt.advancement.SaltedFoodConsumedTrigger;
import io.github.mortuusars.salt.compat.thirstwastaken.ThirstWasTakenCompat;
import io.github.mortuusars.salt.configuration.Configuration;
import io.github.mortuusars.salt.crafting.recipe.SaltingRecipe;
import io.github.mortuusars.salt.event.ClientEvents;
import io.github.mortuusars.salt.event.CommonEvents;
import io.github.mortuusars.salt.init.Items;
import io.github.mortuusars.salt.world.feature.MineralDepositFeature;
import io.github.mortuusars.salt.world.feature.configurations.MineralDepositConfiguration;
import net.fabricmc.api.ModInitializer;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.minecraft.data.worldgen.BootstrapContext;

import java.util.List;
import java.util.function.Supplier;

public class Salt implements ModInitializer
{
    public static final String ID = "salt";

    @Override
    public void onInitialize() {
        Configuration.init();
        Configuration.onConfigLoad();
        modEventBus.addListener(Configuration::onConfigReload);

        io.github.mortuusars.salt.init.Blocks.init();
        io.github.mortuusars.salt.init.Items.init();
        Sounds.SOUNDS.register(modEventBus);
        EntityTypes.ENTITY_TYPES.register(modEventBus);
        RecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        WorldGenFeatures.FEATURES.register(modEventBus);

        Advancements.TRIGGERS.register(modEventBus);
        modEventBus.addListener(CommonEvents::onCommonSetup);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(ClientEvents::creativeTabEvent);
            modEventBus.addListener(ClientEvents::onClientSetup);
            NeoForge.EVENT_BUS.addListener(ClientEvents::onItemTooltipEvent);
        }
    }

    @SubscribeEvent
    public void finishEat(LivingEntityUseItemEvent.Finish event){
        ItemStack pStack = event.getItem();
        FoodProperties foodProperties = pStack.get(DataComponents.FOOD);
        if (!Salting.isSalted(pStack) || foodProperties == null)
            return;
        Salting.FoodValue additionalFoodValues = Salting.getAdditionalFoodValue(pStack);

        if (event.getEntity() instanceof Player player) {
            player.getFoodData().eat(additionalFoodValues.nutrition(),
                    additionalFoodValues.saturationModifier());
            if (ModList.get().isLoaded("thirst") && Configuration.DEHYDRATED_WHEN_EATING_SALTED_STUFF.get()){
                ThirstWasTakenCompat.dehydratedBySalt(pStack, player);
            }
        } else {
            return;
        }

        if (event.getEntity() instanceof ServerPlayer serverPlayer && !serverPlayer.isCreative())
            Salt.Advancements.SALTED_FOOD_CONSUMED.get().trigger(serverPlayer);
    }

    public static MutableComponent translate(String key, Object... args) {
        return Component.translatable(key, args);
    }

    public static ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
    public static ModelResourceLocation resourceModelStandalone(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(ID, path));
    }

    public static void registerDispenserBehaviors() {
        DispenserBlock.registerBehavior(Items.SALT.get(), Melting.SALT_DISPENSER_BEHAVIOR);
    }

    public static class Advancements {
        public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
                DeferredRegister.create(Registries.TRIGGER_TYPE, Salt.ID);

        public static final Supplier<SaltEvaporationTrigger> SALT_EVAPORATED =
                TRIGGERS.register("salt_evaporated", SaltEvaporationTrigger::new);
        public static final Supplier<SaltedFoodConsumedTrigger> SALTED_FOOD_CONSUMED =
                TRIGGERS.register("salted_food_consumed", SaltedFoodConsumedTrigger::new);
        public static final Supplier<HarvestSaltCrystalTrigger> HARVEST_SALT_CRYSTAL =
                TRIGGERS.register("harvest_salt_crystal", HarvestSaltCrystalTrigger::new);
    }

    public static class Sounds {
        private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Salt.ID);

        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_DISSOLVE = registerBlockSound("salt.dissolve");
        public static final DeferredHolder<SoundEvent, SoundEvent> MELT = registerBlockSound("melt");
        public static final DeferredHolder<SoundEvent, SoundEvent> CAULDRON_EVAPORATE = registerBlockSound("cauldron.evaporate");
        public static final DeferredHolder<SoundEvent, SoundEvent> BUBBLE_POP = registerBlockSound("bubble_pop");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CAULDRON_REMOVE_SALT = registerBlockSound("salt_cauldron.remove_salt");

        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_BREAK = registerBlockSound("salt.break");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_STEP = registerBlockSound("salt.step");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_PLACE = registerBlockSound("salt.place");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_HIT = registerBlockSound("salt.hit");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_FALL = registerBlockSound("salt.fall");

        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CLUSTER_BREAK = registerBlockSound("salt_cluster.break");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CLUSTER_STEP = registerBlockSound("salt_cluster.step");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CLUSTER_PLACE = registerBlockSound("salt_cluster.place");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CLUSTER_HIT = registerBlockSound("salt_cluster.hit");
        public static final DeferredHolder<SoundEvent, SoundEvent> SALT_CLUSTER_FALL = registerBlockSound("salt_cluster.fall");

        public static final DeferredHolder<SoundEvent, SoundEvent> LARGE_SALT_BUD_BREAK = registerBlockSound("large_salt_bud.break");
        public static final DeferredHolder<SoundEvent, SoundEvent> LARGE_SALT_BUD_STEP = registerBlockSound("large_salt_bud.step");
        public static final DeferredHolder<SoundEvent, SoundEvent> LARGE_SALT_BUD_PLACE = registerBlockSound("large_salt_bud.place");
        public static final DeferredHolder<SoundEvent, SoundEvent> LARGE_SALT_BUD_HIT = registerBlockSound("large_salt_bud.hit");
        public static final DeferredHolder<SoundEvent, SoundEvent> LARGE_SALT_BUD_FALL = registerBlockSound("large_salt_bud.fall");

        public static final DeferredHolder<SoundEvent, SoundEvent> MEDIUM_SALT_BUD_BREAK = registerBlockSound("medium_salt_bud.break");
        public static final DeferredHolder<SoundEvent, SoundEvent> MEDIUM_SALT_BUD_STEP = registerBlockSound("medium_salt_bud.step");
        public static final DeferredHolder<SoundEvent, SoundEvent> MEDIUM_SALT_BUD_PLACE = registerBlockSound("medium_salt_bud.place");
        public static final DeferredHolder<SoundEvent, SoundEvent> MEDIUM_SALT_BUD_HIT = registerBlockSound("medium_salt_bud.hit");
        public static final DeferredHolder<SoundEvent, SoundEvent> MEDIUM_SALT_BUD_FALL = registerBlockSound("medium_salt_bud.fall");

        public static final DeferredHolder<SoundEvent, SoundEvent> SMALL_SALT_BUD_BREAK = registerBlockSound("small_salt_bud.break");
        public static final DeferredHolder<SoundEvent, SoundEvent> SMALL_SALT_BUD_STEP = registerBlockSound("small_salt_bud.step");
        public static final DeferredHolder<SoundEvent, SoundEvent> SMALL_SALT_BUD_PLACE = registerBlockSound("small_salt_bud.place");
        public static final DeferredHolder<SoundEvent, SoundEvent> SMALL_SALT_BUD_HIT = registerBlockSound("small_salt_bud.hit");
        public static final DeferredHolder<SoundEvent, SoundEvent> SMALL_SALT_BUD_FALL = registerBlockSound("small_salt_bud.fall");

        private static DeferredHolder<SoundEvent, SoundEvent> registerBlockSound(String name) {
            return SOUNDS.register(name, () ->
                    SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Salt.ID, name)));
        }
        public static class Types {
            public static final SoundType SALT = new SoundType(1.0f, 1.0f,
                    SALT_BREAK.get(),
                    SALT_STEP.get(),
                    SALT_PLACE.get(),
                    SALT_HIT.get(),
                    SALT_FALL.get());
            public static final SoundType SALT_CLUSTER = new SoundType(1.0f, 1.0f,
                    SALT_CLUSTER_BREAK.get(),
                    SALT_CLUSTER_STEP.get(),
                    SALT_CLUSTER_PLACE.get(),
                    SALT_CLUSTER_HIT.get(),
                    SALT_CLUSTER_FALL.get());

            public static final SoundType LARGE_SALT_BUD = new SoundType(1.0f, 1.0f,
                    LARGE_SALT_BUD_BREAK.get(),
                    LARGE_SALT_BUD_STEP.get(),
                    LARGE_SALT_BUD_PLACE.get(),
                    LARGE_SALT_BUD_HIT.get(),
                    LARGE_SALT_BUD_FALL.get());

            public static final SoundType MEDIUM_SALT_BUD = new SoundType(1.0f, 1.0f,
                    MEDIUM_SALT_BUD_BREAK.get(),
                    MEDIUM_SALT_BUD_STEP.get(),
                    MEDIUM_SALT_BUD_PLACE.get(),
                    MEDIUM_SALT_BUD_HIT.get(),
                    MEDIUM_SALT_BUD_FALL.get());

            public static final SoundType SMALL_SALT_BUD = new SoundType(1.0f, 1.0f,
                    SMALL_SALT_BUD_BREAK.get(),
                    SMALL_SALT_BUD_STEP.get(),
                    SMALL_SALT_BUD_PLACE.get(),
                    SMALL_SALT_BUD_HIT.get(),
                    SMALL_SALT_BUD_FALL.get());
        }
    }

    public static class ItemTags {
        public static final TagKey<Item> CAN_BE_SALTED = net.minecraft.tags.ItemTags.create(
                Salt.resource("can_be_salted"));

        public static final TagKey<Item> FORGE_SALTS = net.minecraft.tags.ItemTags.create(
                ResourceLocation.fromNamespaceAndPath("c", "salts"));
        public static final TagKey<Item> FORGE_TORCHES = net.minecraft.tags.ItemTags.create(
                ResourceLocation.parse("c:torches"));
    }

    public static class BlockTags {
        public static final TagKey<Block> HEATERS = net.minecraft.tags.BlockTags.create(
                Salt.resource("heaters"));
        public static final TagKey<Block> SALT_CLUSTER_GROWABLES = net.minecraft.tags.BlockTags.create(
                Salt.resource("salt_cluster_growables"));
        public static final TagKey<Block> SALT_DISSOLVABLES = net.minecraft.tags.BlockTags.create(
                Salt.resource("salt_dissolvables"));
        public static final TagKey<Block> MELTABLES = net.minecraft.tags.BlockTags.create(
                Salt.resource("meltables"));
        public static final TagKey<Block> SALT_CLUSTER_REPLACEABLES = net.minecraft.tags.BlockTags.create(
                Salt.resource("salt_cluster_replaceables"));
    }

    public static class BiomeTags {
        public static final TagKey<Biome> HAS_ROCK_SALT_DEPOSITS = TagKey.create(Registries.BIOME, Salt.resource("has_rock_salt_deposits"));
    }

    public static class EntityTypes {
        private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
                DeferredRegister.create(Registries.ENTITY_TYPE, Salt.ID);
    }

    public static class RecipeSerializers {
        private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
                DeferredRegister.create(Registries.RECIPE_SERIALIZER, Salt.ID);

        public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SaltingRecipe>> SALTING = RECIPE_SERIALIZERS.register("salting",
                SaltingRecipe.Serializer::new);
    }

    public static class WorldGenFeatures {
        private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Salt.ID);
        public static final DeferredHolder<Feature<?>, Feature<MineralDepositConfiguration>> MINERAL_DEPOSIT =
                FEATURES.register("mineral_deposit",
                        () -> new MineralDepositFeature(MineralDepositConfiguration.CODEC));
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
                new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.ROCK_SALT_ORE.get().defaultBlockState(), 8)
                        .add(Blocks.RAW_ROCK_SALT_BLOCK.get().defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(net.minecraft.tags.BlockTags.STONE_ORE_REPLACEABLES));

        private static final Supplier<MineralDepositConfiguration.DepositBlockStateInfo> ROCK_SALT_DEEPSLATE_BLOCKS = () -> MineralDepositConfiguration.blockStateInfo(
                new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.DEEPSLATE_ROCK_SALT_ORE.get().defaultBlockState(), 8)
                        .add(Blocks.RAW_ROCK_SALT_BLOCK.get().defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(net.minecraft.tags.BlockTags.DEEPSLATE_ORE_REPLACEABLES));

        private static final Supplier<MineralDepositConfiguration.DepositBlockStateInfo> ROCK_SALT_CLUSTERS = () -> MineralDepositConfiguration.blockStateInfo(
                new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.SALT_CLUSTER.get().defaultBlockState(), 16)
                        .add(Blocks.LARGE_SALT_BUD.get().defaultBlockState(), 2)
                        .add(Blocks.MEDIUM_SALT_BUD.get().defaultBlockState(), 1)
                        .add(Blocks.SMALL_SALT_BUD.get().defaultBlockState(), 1)
                        .build()),
                new TagMatchTest(BlockTags.SALT_CLUSTER_REPLACEABLES));

        public static void bootstrap(BootstrapContext<ConfiguredFeature<?,?>> context) {
            register(context, MINERAL_ROCK_SALT, WorldGenFeatures.MINERAL_DEPOSIT.get(), new MineralDepositConfiguration(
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
