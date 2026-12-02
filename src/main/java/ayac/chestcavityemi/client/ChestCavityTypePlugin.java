package ayac.chestcavityemi.client;

import ayac.chestcavityemi.ChestCavityEmi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.tigereye.chestcavity.registration.CCItems;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@EmiEntrypoint
public final class ChestCavityTypePlugin implements EmiPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final ResourceLocation CATEGORY_ID =
            ResourceLocation.fromNamespaceAndPath(ChestCavityEmi.MOD_ID, "chest_cavity_type");
    public static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(CATEGORY_ID, categoryIcon());

    private static EmiStack categoryIcon() {
        return EmiStack.of(CCItems.CHEST_OPENER == null ? Items.CHEST : CCItems.CHEST_OPENER);
    }

    /** Shared virtual stack factory for the entity pages. */
    static EntityEmiStack entityStack(EntityType<?> entityType) {
        return new EntityEmiStack(entityType);
    }

    @Override
    public void register(EmiRegistry registry) {
        if (ModList.get().isLoaded("jei")) {
            // EMI's bundled JEMI bridge turns the JEI plugin into EMI recipes,
            // so registering here as well would duplicate every category.
            LOGGER.info("[ChestCavity-EMI] JEI detected, EMI category served through the JEI plugin");
            return;
        }
        LOGGER.info("[ChestCavity-EMI] Registering Chest Cavity type category");
        registry.addCategory(CATEGORY);
        // Keep the EMI workstation strip to one slot while matching every
        // dynamically registered opener in the KubeJS tag.
        registry.addWorkstation(CATEGORY, EmiIngredient.of(ChestCavityTypeData.KUBEJS_CHEST_OPENERS));

        // The EMI index is mutable only during the entrypoint, while Chest
        // Cavity pages are generated later. Read assignment resources directly
        // so virtual entity stacks do not miss late-reloaded assignments.
        for (EntityType<?> entityType : ChestCavityTypeData.collectIndexedEntities()) {
            EntityEmiStack entityStack = entityStack(entityType);
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
            registry.addEmiStack(entityStack);
            registry.addAlias(entityStack, entityStack.getName());
            registry.addAlias(entityStack, net.minecraft.network.chat.Component.literal(entityId.toString()));
        }
        registry.addDeferredRecipes(recipeConsumer -> {
            var snapshots = ChestCavityTypeData.collect();
            int recipeCount = 0;
            for (ChestCavityTypeData.Snapshot snapshot : snapshots) {
                int pages = Math.max(1, (snapshot.entities().size()
                        + ChestCavityTypeRecipe.ENTITY_PAGE_SIZE - 1)
                        / ChestCavityTypeRecipe.ENTITY_PAGE_SIZE);
                for (int page = 0; page < pages; page++) {
                    recipeConsumer.accept(new ChestCavityTypeRecipe(snapshot, page));
                    recipeCount++;
                }
            }
            LOGGER.info("[ChestCavity-EMI] Registered {} Chest Cavity type pages from {} types",
                    recipeCount, snapshots.size());
        });
    }
}
