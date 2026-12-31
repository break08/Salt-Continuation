package io.github.mortuusars.salt.removed;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

@Deprecated(since = "1.6.0")
public class LolEnchantmentHelper extends EnchantmentHelper {
    public static Holder<Enchantment> enchantmentHolder(Level level, ResourceKey<Enchantment> enchantments){
        return level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(enchantments);
    }

    public static boolean hasFrostWalker(LivingEntity livingEntity) {
        return getEnchantmentLevel(enchantmentHolder(livingEntity.level(), Enchantments.FROST_WALKER), livingEntity) <= 0;
    }
}
