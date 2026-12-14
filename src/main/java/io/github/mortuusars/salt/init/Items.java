package io.github.mortuusars.salt.init;

import io.github.mortuusars.salt.item.SaltItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class Items {
    public static final Item SALT = register("salt",
            new SaltItem(new Item.Properties()));
    public static final Item RAW_ROCK_SALT = register("raw_rock_salt",
            new Item(new Item.Properties()));

    public static Item register( String id, Item item) {
        // Create the identifier for the item.
        ResourceLocation itemID = ResourceLocation.fromNamespaceAndPath("salt", id);

        // Register the item.
        Item registeredItem = Registry.register(BuiltInRegistries.ITEM, itemID, item);

        // Return the registered item!
        return registeredItem;
    }
    
    public static void init(){
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register((event) -> {
            event.accept(SALT);
            event.accept(RAW_ROCK_SALT);
        });
    }

}
