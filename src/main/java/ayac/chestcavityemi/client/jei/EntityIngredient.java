package ayac.chestcavityemi.client.jei;

import net.minecraft.world.entity.EntityType;

import java.util.Objects;

/**
 * JEI ingredient payload for the Chest Cavity type browser.
 *
 * <p>JEI keys its ingredient registry by
 * {@link mezz.jei.api.ingredients.IIngredientType#getIngredientClass()}. Other
 * mods, Twilight Forest among them, already claim {@code EntityType.class}, and
 * two ingredient types sharing one class make JEI fail at startup with
 * {@code IllegalStateException: Duplicate key}. The entity is therefore wrapped
 * in this mod's own type so the registry key stays unique.</p>
 *
 * @param entityType the living entity that owns the Chest Cavity type
 */
public record EntityIngredient(EntityType<?> entityType) {
    public EntityIngredient {
        Objects.requireNonNull(entityType, "entityType");
    }
}
