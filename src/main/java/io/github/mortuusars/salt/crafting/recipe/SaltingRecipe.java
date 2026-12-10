package io.github.mortuusars.salt.crafting.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.salt.Salt;
import io.github.mortuusars.salt.Salting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SaltingRecipe extends CustomRecipe {
    private final String group;
    private final NonNullList<Ingredient> ingredients;

    public SaltingRecipe(String group, NonNullList<Ingredient> ingredients) {
        super(CraftingBookCategory.MISC);
        this.group = group;
        this.ingredients = ingredients;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public boolean matches(CraftingInput craftingContainer, @NotNull Level level) {
        boolean hasFoodInput = false;
        NonNullList<Boolean> matches = NonNullList.withSize(this.ingredients.size(), false);
        int itemsCount = 0;

        for (int slotIndex = 0; slotIndex < craftingContainer.size(); slotIndex++) {
            ItemStack stackInSlot = craftingContainer.getItem(slotIndex);
            if (stackInSlot.isEmpty())
                continue;

            itemsCount++;

            if (stackInSlot.is(Salt.ItemTags.CAN_BE_SALTED) && !hasFoodInput && !Salting.isSalted(stackInSlot))
                hasFoodInput = true;

            for (int ingredientIndex = 0; ingredientIndex < this.ingredients.size(); ingredientIndex++) {
                if (this.ingredients.get(ingredientIndex).test(stackInSlot) && !matches.get(ingredientIndex))
                    matches.set(ingredientIndex, true);
            }
        }

        return hasFoodInput && matches.stream().allMatch(match -> match) && itemsCount == this.ingredients.size() + 1;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput craftingContainer, @NotNull HolderLookup.Provider registryAccess) {
        for (int index = 0; index < craftingContainer.size(); index++) {
            ItemStack itemStack = craftingContainer.getItem(index);

            if (itemStack.is(Salt.ItemTags.CAN_BE_SALTED)) {
                ItemStack resultStack = itemStack.copy();
                resultStack.setCount(1);

                return Salting.setSalted(resultStack);
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 2 || height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return Salt.RecipeSerializers.SALTING.get();
    }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    public Ingredient getFoodIngredient() {
        return Ingredient.of(Salt.ItemTags.CAN_BE_SALTED);
    }

    public static class Serializer implements RecipeSerializer<SaltingRecipe> {

        public static final MapCodec<SaltingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.group),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(list -> {
                    Ingredient[] arr = list.stream()
                            .filter(i -> !i.isEmpty())
                            .toArray(Ingredient[]::new);
                    if (arr.length == 0) {
                        return DataResult.error(() -> "No ingredients for salting recipe");
                    } else if (arr.length > 3 * 3) {
                        return DataResult.error(() -> "Too many ingredients for salting recipe. The maximum is 9");
                    }
                    return DataResult.success(NonNullList.of(Ingredient.EMPTY, arr));
                }, DataResult::success).forGetter(r -> r.ingredients)
        ).apply(inst, SaltingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, SaltingRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        private static SaltingRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            String group = buf.readUtf();
            int count = buf.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(count, Ingredient.EMPTY);
            ingredients.replaceAll(i -> Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            return new SaltingRecipe(group, ingredients);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buf, SaltingRecipe recipe) {
            buf.writeUtf(recipe.group);
            buf.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
            }
        }

        @Override
        public @NotNull MapCodec<SaltingRecipe> codec() {
            return CODEC;
        }

        @Override
        public @NotNull StreamCodec<RegistryFriendlyByteBuf, SaltingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
