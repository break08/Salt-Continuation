package io.github.mortuusars.salt.integration;

import io.github.mortuusars.salt.Salting;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import squeek.appleskin.api.AppleSkinApi;
import squeek.appleskin.api.event.FoodValuesEvent;

public class AppleSkinHandler implements AppleSkinApi {
    public void onFoodValuesGetEvent() {
        FoodValuesEvent.EVENT.register(event -> {
            ItemStack foodStack = event.itemStack;
            if (!Salting.isSalted(foodStack))
                return;

            Salting.FoodValue additionalFoodValue = Salting.getAdditionalFoodValue(foodStack);

            event.modifiedFoodComponent = new FoodProperties(event.modifiedFoodComponent.nutrition() + additionalFoodValue.nutrition(),
                    event.modifiedFoodComponent.saturation() + additionalFoodValue.saturationModifier(),
                    true,
                    event.modifiedFoodComponent.eatSeconds(),
                    event.modifiedFoodComponent.usingConvertsTo(),
                    event.modifiedFoodComponent.effects()
            );
        });
    }

    @Override
    public void registerEvents() {
        onFoodValuesGetEvent();
    }
}
