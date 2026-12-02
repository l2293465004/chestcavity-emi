package ayac.chestcavityemi.client.jei;

import mezz.jei.api.ingredients.IIngredientType;

/**
 * JEI ingredient type for {@link EntityIngredient}.
 *
 * <p>A Chest Cavity type is identified by the living entity that owns it, so
 * every page needs a real JEI ingredient instead of a synthetic item stack.
 * Registering the type with JEI keeps the entity previews searchable, focusable
 * and usable in the recipe tree like any other JEI ingredient.</p>
 *
 * <p>The ingredient class is {@link EntityIngredient}, not {@code EntityType}:
 * JEI maps ingredient types by class, and a second type for {@code EntityType}
 * crashes the game during ingredient registration.</p>
 */
public final class EntityIngredientType implements IIngredientType<EntityIngredient> {
    public static final EntityIngredientType INSTANCE = new EntityIngredientType();
    private static final String UID = "chestcavity_emi:entity";

    private EntityIngredientType() {
    }

    @Override
    public Class<? extends EntityIngredient> getIngredientClass() {
        return EntityIngredient.class;
    }

    @Override
    public String getUid() {
        return UID;
    }
}
