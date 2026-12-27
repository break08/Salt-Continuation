package io.github.mortuusars.salt.data.provider;

import io.github.mortuusars.salt.Salt;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ItemTags extends ItemTagsProvider {
    public ItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> pLookupProvider) {
        super(output, pLookupProvider, Salt.ID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        tag(Salt.ItemTags.FORGE_TORCHES)
                .add(Items.TORCH);

        tag(Salt.ItemTags.FORGE_SALTS)
                .add(Salt.Items.SALT.get());

        tag(TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.parse("c:salt")))
                .add(Salt.Items.SALT.get());
        tag(TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.parse("c:dusts")))
                .add(Salt.Items.SALT.get());
        tag(TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.parse("c:dusts/salt")))
                .add(Salt.Items.SALT.get());
    }
}