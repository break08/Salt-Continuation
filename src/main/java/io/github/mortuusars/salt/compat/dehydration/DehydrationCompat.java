package io.github.mortuusars.salt.compat.dehydration;

import io.github.mortuusars.salt.configuration.Configuration;
import net.dehydration.access.ThirstManagerAccess;
import net.dehydration.thirst.ThirstManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class DehydrationCompat {
    public static void dehydrating(Player player){
        if (player instanceof ThirstManagerAccess access) {
            int default_dehydration = Configuration.DEHYDRATION_AMOUNT_WHEN_EAT_SALTED_STUFF.get();
            ThirstManager thirst = access.getThirstManager();
            thirst.setThirstLevel(Mth.clamp(thirst.getThirstLevel() - default_dehydration, 0, 20));
        }
    }
}