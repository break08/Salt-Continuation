package io.github.mortuusars.salt.data.provider;

import io.github.mortuusars.salt.Salt;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class Recipes extends RecipeProvider {
    private static RecipeOutput p_recipeOutput;
    public Recipes(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
        p_recipeOutput = output;
    }


    @Override
    protected void buildRecipes() {
        // RAW ROCK SALT
        HolderGetter<Item> items = this.registries.lookupOrThrow(Registries.ITEM);
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, Salt.Items.RAW_ROCK_SALT.get(), 9)
                .requires(Salt.Items.RAW_ROCK_SALT_BLOCK.get())
                .unlockedBy("has_rock_salt", has(Salt.Items.RAW_ROCK_SALT.get()))
                .save(p_recipeOutput);

        ShapedRecipeBuilder.shaped(items,RecipeCategory.DECORATIONS, Salt.Items.RAW_ROCK_SALT_BLOCK.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', Salt.Items.RAW_ROCK_SALT.get())
                .unlockedBy("has_rock_salt", has(Salt.Items.RAW_ROCK_SALT.get()))
                .save(p_recipeOutput);

        // SALT
        ShapelessRecipeBuilder.shapeless(items,RecipeCategory.MISC, Salt.Items.SALT.get(), 9)
                .requires(Salt.Items.SALT_BLOCK.get())
                .unlockedBy("has_salt", has(Salt.Items.SALT.get()))
                .save(p_recipeOutput, Salt.resourceRecipeKey("salt_unpacking"));

        ShapedRecipeBuilder.shaped(items,RecipeCategory.DECORATIONS, Salt.Items.SALT_BLOCK.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', Salt.Items.SALT.get())
                .unlockedBy("has_salt", has(Salt.Items.SALT.get()))
                .save(p_recipeOutput, Salt.resourceRecipeKey("salt_packing"));

        ShapedRecipeBuilder.shaped(items, RecipeCategory.DECORATIONS, Salt.Items.SALT_LAMP.get())
                .pattern(" S ")
                .pattern(" T ")
                .pattern(" W ")
                .define('S', Salt.Items.RAW_ROCK_SALT_BLOCK.get())
                .define('T', Salt.ItemTags.FORGE_TORCHES)
                .define('W', ItemTags.WOODEN_SLABS)
                .unlockedBy("has_rock_salt", has(Salt.Items.RAW_ROCK_SALT.get()))
                .save(p_recipeOutput);

        ShapelessRecipeBuilder.shapeless(items,RecipeCategory.MISC, Salt.Items.SALT.get())
                .requires(Salt.Items.RAW_ROCK_SALT.get())
                .unlockedBy("has_rock_salt", has(Salt.Items.RAW_ROCK_SALT.get()))
                .save(p_recipeOutput, Salt.resourceRecipeKey("salt_from_raw_rock_salt"));

        ShapelessRecipeBuilder.shapeless(items,RecipeCategory.MISC, Items.GUNPOWDER, 2)
                .requires(Salt.ItemTags.FORGE_SALTS)
                .requires(Salt.ItemTags.FORGE_SALTS)
                .requires(ItemTags.COALS)
                .unlockedBy("has_salt", has(Salt.Items.SALT.get()))
                .save(p_recipeOutput, Salt.resourceRecipeKey("gunpowder"));
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
            return new Recipes(registries, output);
        }

        @Override
        public @NonNull String getName() {
            return "salt";
        }
    }
}
