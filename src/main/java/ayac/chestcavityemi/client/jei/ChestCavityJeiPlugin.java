package ayac.chestcavityemi.client.jei;

import ayac.chestcavityemi.ChestCavityEmi;
import ayac.chestcavityemi.client.ChestCavityTypeData;
import ayac.chestcavityemi.client.EntityPreviewRenderer;
import com.mojang.logging.LogUtils;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IIngredientAliasRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI entry point for the Chest Cavity type browser.
 *
 * <p>JEI is the primary target: EMI consumes this plugin through its built-in
 * JEMI bridge, so the same categories, recipes and custom drawing appear in
 * both viewers without duplicated registration.</p>
 */
@JeiPlugin
public final class ChestCavityJeiPlugin implements IModPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(ChestCavityEmi.MOD_ID, "jei_plugin");

    private static List<EntityType<?>> indexedEntities;

    /**
     * Resolves the searchable entity list once. JEI asks for aliases before
     * recipes, and Chest Cavity's generated assignments may still be filling
     * during the first call, so the result is cached for the whole session.
     */
    private static synchronized List<EntityType<?>> indexedEntities() {
        if (indexedEntities == null) {
            indexedEntities = ChestCavityTypeData.collectIndexedEntities();
        }
        return indexedEntities;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        List<EntityIngredient> ingredients = indexedEntities().stream()
                .map(EntityIngredient::new)
                .toList();
        registration.register(EntityIngredientType.INSTANCE, ingredients,
                new EntityIngredientHelper(), EntityIngredientRenderer.INGREDIENT_LIST);
        LOGGER.info("[ChestCavity-EMI] JEI: registered {} entity ingredients", ingredients.size());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new ChestCavityTypeJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<ChestCavityTypeJeiRecipe> recipes = new ArrayList<>();
        List<ChestCavityTypeData.Snapshot> snapshots = ChestCavityTypeData.collect();
        for (ChestCavityTypeData.Snapshot snapshot : snapshots) {
            List<EntityType<?>> entities = snapshot.entities();
            int pages = Math.max(1,
                    (entities.size() + ChestCavityTypeJeiCategory.ENTITY_PAGE_SIZE - 1)
                            / ChestCavityTypeJeiCategory.ENTITY_PAGE_SIZE);
            for (int page = 0; page < pages; page++) {
                int start = page * ChestCavityTypeJeiCategory.ENTITY_PAGE_SIZE;
                List<EntityType<?>> pageEntities = List.copyOf(entities.subList(start,
                        Math.min(entities.size(), start + ChestCavityTypeJeiCategory.ENTITY_PAGE_SIZE)));
                recipes.add(new ChestCavityTypeJeiRecipe(pageId(snapshot.id(), page), snapshot, page, pageEntities));
            }
        }
        registration.addRecipes(ChestCavityTypeJeiCategory.RECIPE_TYPE, recipes);
        if (snapshots.isEmpty()) {
            LOGGER.warn("[ChestCavity-EMI] JEI: no Chest Cavity type was available at registration"
                    + " time, the category will be empty");
        }
        LOGGER.info("[ChestCavity-EMI] JEI: registered {} Chest Cavity type pages from {} types",
                recipes.size(), snapshots.size());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        List<Item> openers = ChestCavityTypeData.collectOpeners();
        if (openers.isEmpty()) {
            LOGGER.warn("[ChestCavity-EMI] JEI: no chest opener found, the category has no workstation");
            return;
        }
        registration.addRecipeCatalysts(ChestCavityTypeJeiCategory.RECIPE_TYPE,
                openers.toArray(new ItemLike[0]));
    }

    @Override
    public void registerIngredientAliases(IIngredientAliasRegistration registration) {
        for (EntityType<?> entityType : indexedEntities()) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
            if (id == null) {
                continue;
            }
            // Keep both the localized name and the registry id searchable, the
            // same two aliases the EMI entrypoint registers.
            EntityIngredient ingredient = new EntityIngredient(entityType);
            registration.addAlias(EntityIngredientType.INSTANCE, ingredient,
                    EntityPreviewRenderer.name(entityType).getString());
            registration.addAlias(EntityIngredientType.INSTANCE, ingredient, id.toString());
        }
    }

    private static ResourceLocation pageId(ResourceLocation typeId, int page) {
        return ResourceLocation.fromNamespaceAndPath(ChestCavityEmi.MOD_ID, "chest_cavity_type/"
                + typeId.getNamespace() + "/" + typeId.getPath() + "/" + page);
    }
}
