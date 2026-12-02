package ayac.chestcavityemi.client.jei;

import ayac.chestcavityemi.client.EntityPreviewRenderer;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

/** Identity and search metadata for JEI's entity ingredient type. */
public final class EntityIngredientHelper implements IIngredientHelper<EntityIngredient> {
    private static final ResourceLocation UNKNOWN_ID =
            ResourceLocation.fromNamespaceAndPath("chestcavity_emi", "unknown_entity");

    @Override
    public IIngredientType<EntityIngredient> getIngredientType() {
        return EntityIngredientType.INSTANCE;
    }

    @Override
    public String getDisplayName(EntityIngredient ingredient) {
        return EntityPreviewRenderer.name(ingredient.entityType()).getString();
    }

    @Override
    public String getUniqueId(EntityIngredient ingredient, UidContext context) {
        return "entity:" + id(ingredient);
    }

    @Override
    public ResourceLocation getResourceLocation(EntityIngredient ingredient) {
        return id(ingredient);
    }

    @Override
    public String getDisplayModId(EntityIngredient ingredient) {
        return id(ingredient).getNamespace();
    }

    @Override
    public EntityIngredient copyIngredient(EntityIngredient ingredient) {
        return ingredient;
    }

    @Override
    public ItemStack getCheatItemStack(EntityIngredient ingredient) {
        // Entities have no item form; never offer a cheat stack.
        return ItemStack.EMPTY;
    }

    @Override
    public String getErrorInfo(EntityIngredient ingredient) {
        return "";
    }

    /**
     * Registry id of an entity type, never null. The discovery step only keeps
     * registered types, but JEI must not receive a null resource location if an
     * unregistered type ever reaches it.
     */
    private static ResourceLocation id(EntityIngredient ingredient) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(ingredient.entityType());
        return id == null ? UNKNOWN_ID : id;
    }
}
