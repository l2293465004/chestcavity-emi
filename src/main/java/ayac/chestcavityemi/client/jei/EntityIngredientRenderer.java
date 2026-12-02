package ayac.chestcavityemi.client.jei;

import ayac.chestcavityemi.client.EntityPreviewRenderer;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Draws an entity portrait for JEI.
 *
 * <p>Two variants exist because JEI uses the renderer passed to
 * {@code IModIngredientRegistration.register} for the ingredient list, while a
 * recipe slot can override it with {@code setCustomRenderer}. The ingredient
 * list keeps the fixed three-quarter view so browsing stays calm; the recipe
 * page tracks the cursor exactly like the EMI page. Both variants scissor the
 * model, so oversized render layers stay inside the icon.</p>
 */
public final class EntityIngredientRenderer implements IIngredientRenderer<EntityIngredient> {
    /** Fixed view, used by the ingredient list and every other non-slot surface. */
    public static final EntityIngredientRenderer INGREDIENT_LIST = new EntityIngredientRenderer(false);

    /** Cursor-tracking view, used by the Chest Cavity recipe slots. */
    public static final EntityIngredientRenderer RECIPE_SLOT = new EntityIngredientRenderer(true);

    private static final int ICON_SIZE = 16;

    private final boolean followsMouse;

    private EntityIngredientRenderer(boolean followsMouse) {
        this.followsMouse = followsMouse;
    }

    @Override
    public void render(GuiGraphics guiGraphics, EntityIngredient ingredient) {
        render(guiGraphics, ingredient, 0, 0);
    }

    @Override
    public void render(GuiGraphics guiGraphics, EntityIngredient ingredient, int x, int y) {
        EntityType<?> entityType = ingredient.entityType();
        if (followsMouse) {
            EntityPreviewRenderer.renderPortraitFollowingMouse(guiGraphics, entityType, x, y, ICON_SIZE, ICON_SIZE);
        } else {
            EntityPreviewRenderer.renderPortrait(guiGraphics, entityType, x, y, ICON_SIZE, ICON_SIZE);
        }
    }

    @Override
    public List<Component> getTooltip(EntityIngredient ingredient, TooltipFlag tooltipFlag) {
        EntityType<?> entityType = ingredient.entityType();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        return List.of(
                EntityPreviewRenderer.name(entityType),
                Component.literal(id == null ? "unknown" : id.toString()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getWidth() {
        return ICON_SIZE;
    }

    @Override
    public int getHeight() {
        return ICON_SIZE;
    }
}
