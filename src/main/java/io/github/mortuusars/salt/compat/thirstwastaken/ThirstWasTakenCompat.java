package io.github.mortuusars.salt.compat.thirstwastaken;

import dev.ghen.thirst.content.thirst.PlayerThirst;
import dev.ghen.thirst.foundation.common.capability.ModAttachment;
import io.github.mortuusars.salt.Salting;
import io.github.mortuusars.salt.configuration.Configuration;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ThirstWasTakenCompat {
    public static void dehydratedBySalt(ItemStack pFood, Player player){
        if (Salting.isSalted(pFood)){
            int default_dehydration = Configuration.DEHYDRATION_AMOUNT_WHEN_EAT_SALTED_STUFF.get();
            PlayerThirst cap = player.getData(ModAttachment.PLAYER_THIRST);
            if (cap.getQuenched() >= default_dehydration){
                cap.setQuenched(cap.getQuenched() - default_dehydration);
            } else if (cap.getQuenched() < default_dehydration && cap.getQuenched() > 0){
                int not_minus = default_dehydration - cap.getQuenched();
                cap.setQuenched(0);
                cap.setThirst(cap.getThirst() - not_minus);
            } else {
                cap.setThirst(Mth.clamp(cap.getThirst() - default_dehydration, 0, 20));
            }
        }
    }
}
