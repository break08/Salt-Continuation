package io.github.mortuusars.salt.event;

import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.client.LangKeys;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class ClientEvents {

    public static void onClientSetup() {
        onItemTooltipEvent();
        VillagerEvents.onVillagerTrades();
    }

    public static void onItemTooltipEvent() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, toolTip) -> {
            if (Salting.isSalted(stack)) {
                Salting.FoodValue additionalFoodValue = Salting.getAdditionalFoodValue(stack);
                toolTip.add(!toolTip.isEmpty() ? 1 : 0, SaltedTooltip.get(additionalFoodValue.nutrition(),
                        additionalFoodValue.saturationModifier(), Minecraft.getInstance().hasShiftDown() && !FabricLoader.getInstance().isModLoaded("appleskin")));
            }
        });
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
}
