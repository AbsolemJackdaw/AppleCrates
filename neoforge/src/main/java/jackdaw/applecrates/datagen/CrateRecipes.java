package jackdaw.applecrates.datagen;

import com.mojang.logging.LogUtils;
import jackdaw.applecrates.api.AppleCrateAPI;
import jackdaw.applecrates.api.CrateWoodType;
import jackdaw.applecrates.api.exception.WoodException;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class CrateRecipes extends RecipeProvider {

    private String modId;

    public CrateRecipes(String modId, BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput, modId);
        this.modId = modId;
    }

    @Override
    protected void buildRecipes() {
        CrateWoodType.values().filter(crateWoodType -> crateWoodType.isFrom(modId)).forEach(crateWoodType -> {
            Block plankBlock = BuiltInRegistries.BLOCK.getValue(AppleCrateAPI.getPlanksResourceLocation().get(crateWoodType));
            try {
                if (plankBlock.equals(Blocks.AIR))
                    throw WoodException.INSTANCE.noSuchBlockError(crateWoodType);
                var crate = Item.BY_BLOCK.getOrDefault(crateWoodType.getBlock(), Items.AIR);
                shaped(RecipeCategory.DECORATIONS, crate)
                        .pattern("s s")
                        .pattern("ppp")
                        .define('s', Ingredient.of(Items.STICK))
                        .define('p', Ingredient.of(plankBlock))
                        .unlockedBy("has_planks", has(ItemTags.PLANKS))
                        .group("crates")
                        .save(output);
            } catch (WoodException e) {
                LogUtils.getLogger().error(e.getMessage());
            }
        });
    }
}