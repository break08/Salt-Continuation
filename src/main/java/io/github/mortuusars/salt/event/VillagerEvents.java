package io.github.mortuusars.salt.event;

import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.configuration.Configuration;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

@SuppressWarnings("SameParameterValue")
public class VillagerEvents {
    public static void onVillagerTrades() {
        if (!Configuration.BUTCHER_SALT_TRADES_ENABLED.get())
            return;
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.BUTCHER, 1, factories -> {
            factories.add((entity, random, c) -> new MerchantOffer(
                    new ItemCost(Items.EMERALD, 16),
                    new ItemStack(Salt.Items.SALT, 16),
                    16,
                    2,
                    0.05f
            ));
        });

        TradeOfferHelper.registerVillagerOffers(VillagerProfession.BUTCHER, 3, factories -> {
            factories.add((entity, random,c ) -> new MerchantOffer(
                    new ItemCost(Salt.Items.SALT, 14),
                    new ItemStack(Items.EMERALD, 5),
                    10,
                    6,
                    0.05f
            ));

            // Mua 8 Salt -> 3 Emerald
            factories.add((entity, random,c ) -> new MerchantOffer(
                    new ItemCost(Salt.Items.SALT, 8),
                    new ItemStack(Items.EMERALD, 3),
                    12,
                    6,
                    0.05f
            ));
        });
        /*
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();
        VillagerProfession profession = event.getType();
        if (profession.name().equals("butcher")) {
            trades.get(1).add(emeraldForItemsTrade(Salt.Items.SALT.get(), 18, 12, 2));
            trades.get(1).add(emeraldForItemsTrade(Salt.Items.SALT.get(), 8, 16, 2));
            trades.get(3).add(itemForEmeraldTrade(Salt.Items.SALT.get(), 14, 5, 10, 6));
            trades.get(3).add(itemForEmeraldTrade(Salt.Items.SALT.get(), 8, 3, 12, 6));
        }

         */
    }

    /*
    private static BasicItemListing emeraldForItemsTrade(ItemLike item, int count, int maxTrades, int xp) {
        return new BasicItemListing(new ItemStack(item, count), new ItemStack(Items.EMERALD), maxTrades, xp, 0.05F);
    }

    private static BasicItemListing itemForEmeraldTrade(ItemLike item, int itemsCount, int emeralds, int maxTrades, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(item, itemsCount), maxTrades, xp, 0.05F);
    }

     */
}
