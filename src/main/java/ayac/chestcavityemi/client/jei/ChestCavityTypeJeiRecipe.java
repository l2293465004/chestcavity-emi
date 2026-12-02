package ayac.chestcavityemi.client.jei;

import ayac.chestcavityemi.client.ChestCavityTypeData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

import java.util.List;

/**
 * One page of a Chest Cavity type: the organ layout plus at most
 * {@link ChestCavityTypeJeiCategory#ENTITY_PAGE_SIZE} entities.
 */
public record ChestCavityTypeJeiRecipe(ResourceLocation id, ChestCavityTypeData.Snapshot snapshot,
                                       int page, List<EntityType<?>> pageEntities) {
}
