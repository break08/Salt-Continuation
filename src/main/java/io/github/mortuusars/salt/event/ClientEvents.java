package io.github.mortuusars.salt.event;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.client.LangKeys;
import io.github.mortuusars.salt.integration.AppleSkinHandler;
import io.github.mortuusars.salt.particle.SaltParticleProvider;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.model.QuadCollection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

import static io.github.mortuusars.salt.Salt.ID;

@EventBusSubscriber(modid = ID)
public class ClientEvents {
    public static final StandaloneModelKey<QuadCollection> SALT_OVERLAY =
            new StandaloneModelKey<>(() -> "salt:salt_overlay");
    public static void creativeTabEvent(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(Salt.Items.SALT);
            event.accept(Salt.Items.RAW_ROCK_SALT);
        }

        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(Salt.Items.SALT_BLOCK);
            event.accept(Salt.Items.ROCK_SALT_ORE);
            event.accept(Salt.Items.DEEPSLATE_ROCK_SALT_ORE);
            event.accept(Salt.Items.RAW_ROCK_SALT_BLOCK);
        }

        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(Salt.Items.SMALL_SALT_BUD);
            event.accept(Salt.Items.MEDIUM_SALT_BUD);
            event.accept(Salt.Items.LARGE_SALT_BUD);
            event.accept(Salt.Items.SALT_CLUSTER);
            event.accept(Salt.Items.SALT_LAMP);
        }
    }

    public static void onClientSetup(FMLClientSetupEvent ignoredEvent) {
        if (ModList.get().isLoaded("appleskin")) {
            NeoForge.EVENT_BUS.register(new AppleSkinHandler());
        }
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterStandalone event) {
        event.register(SALT_OVERLAY, SimpleUnbakedStandaloneModel.quadCollection(
                Identifier.fromNamespaceAndPath("salt", "item/salt_overlay")
        ));
    }

    public static void onItemTooltipEvent(ItemTooltipEvent event) {
        ItemStack itemStack = event.getItemStack();
        if (Salting.isSalted(itemStack)) {
            List<Component> toolTip = event.getToolTip();
            Salting.FoodValue additionalFoodValue = Salting.getAdditionalFoodValue(itemStack);
            toolTip.add(!toolTip.isEmpty() ? 1 : 0, SaltedTooltip.get(additionalFoodValue.nutrition(),
                    additionalFoodValue.saturationModifier(), Minecraft.getInstance().hasShiftDown() && !ModList.get().isLoaded("appleskin")));
        }
    }

    public static class SaltedTooltip {
        public static final Style SALTED_STYLE = Style.EMPTY.withColor(0xF0D8D5);
        public static final Style SALTED_EXPANDED_PART_STYLE = Style.EMPTY.withColor(0xC7B7B5);

        public static MutableComponent get(int nutrition, float saturationModifier, boolean isExpanded) {
            MutableComponent base = Component.translatable(LangKeys.GUI_TOOLTIP_SALTED).withStyle(SALTED_STYLE);
            return isExpanded ? base.append(Component.translatable(LangKeys.GUI_TOOLTIP_SALTED_EXPANDED_PART,
                    nutrition > 0 ? "+" + nutrition : "-" + nutrition,
                    saturationModifier > 0 ? "+" + saturationModifier : "-" + saturationModifier)
                    .withStyle(SALTED_EXPANDED_PART_STYLE))
                    : base;
        }
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Salt.ParticleTypes.EATING_SALT.get(), SaltParticleProvider::new);
    }
}
