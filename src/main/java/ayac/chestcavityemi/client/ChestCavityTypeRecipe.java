package ayac.chestcavityemi.client;

import ayac.chestcavityemi.ChestCavityEmi;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ChestCavityTypeRecipe extends BasicEmiRecipe {
    // The recipe viewport is intentionally fixed to a compact 6x3 grid.
    // Additional entities are exposed through EMI's native recipe pagination.
    public static final int ENTITY_PAGE_SIZE = 18;
    private static final int RECIPE_WIDTH = 192;
    private static final int ENTITY_COLUMNS = 6;
    private static final int ENTITY_CELL_SIZE = 28;
    private static final int ENTITY_CELL_STEP = 29;
    private final ChestCavityTypeData.Snapshot snapshot;
    private final int page;
    private final List<EntityType<?>> pageEntities;

    public ChestCavityTypeRecipe(ChestCavityTypeData.Snapshot snapshot, int page) {
        super(ChestCavityTypePlugin.CATEGORY,
                ResourceLocation.fromNamespaceAndPath(ChestCavityEmi.MOD_ID, "chest_cavity_type/"
                        + snapshot.id().getNamespace() + "/" + snapshot.id().getPath() + "/" + page),
                RECIPE_WIDTH, displayHeight(snapshot));
        this.snapshot = snapshot;
        this.page = page;
        int start = page * ENTITY_PAGE_SIZE;
        this.pageEntities = snapshot.entities().subList(start,
                Math.min(snapshot.entities().size(), start + ENTITY_PAGE_SIZE));

        List<EmiIngredient> ingredients = new ArrayList<>();
        List<EmiStack> searchableStacks = new ArrayList<>();
        for (ItemStack stack : snapshot.organs()) {
            if (stack.isEmpty()) {
                continue;
            }
            EmiStack emiStack = EmiStack.of(stack);
            ingredients.add(emiStack);
            searchableStacks.add(emiStack);
        }
        for (EntityType<?> entityType : pageEntities) {
            searchableStacks.add(ChestCavityTypePlugin.entityStack(entityType));
        }
        this.inputs = ingredients;
        this.catalysts = List.of(EmiIngredient.of(ChestCavityTypeData.KUBEJS_CHEST_OPENERS));
        this.outputs = searchableStacks;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int cavityX = 8;
        int cavityY = 4;
        widgets.addDrawable(cavityX, cavityY, 176, 81,
                (graphics, mouseX, mouseY, delta) -> ChestCavityUiRenderer.render(
                        graphics, 0, 0));
        for (int index = 0; index < Math.min(27, snapshot.organs().size()); index++) {
            ItemStack stack = snapshot.organs().get(index);
            if (!stack.isEmpty()) {
                int slotX = cavityX + 7 + (index % 9) * 18;
                int slotY = cavityY + 10 + (index / 9) * 18;
                widgets.addSlot(EmiStack.of(stack), slotX, slotY).drawBack(false);
            }
        }

        int entityStartY = 88;
        for (int index = 0; index < pageEntities.size(); index++) {
            EntityType<?> entityType = pageEntities.get(index);
            int column = index % ENTITY_COLUMNS;
            int row = index / ENTITY_COLUMNS;
            int x = 8 + column * ENTITY_CELL_STEP;
            int y = entityStartY + row * ENTITY_CELL_STEP;
            // Type pages stay interactive 3D; only EMI's compact search index
            // uses the fixed two-dimensional portrait representation.
            widgets.addDrawable(x, y, ENTITY_CELL_SIZE, ENTITY_CELL_SIZE,
                    (graphics, mouseX, mouseY, delta) -> EntityPreviewRenderer.render(
                            graphics, entityType, 0, 0, ENTITY_CELL_SIZE, ENTITY_CELL_SIZE,
                            mouseX - x, mouseY - y))
                    .tooltip((mouseX, mouseY) -> List.of(
                            net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(
                                    EntityPreviewRenderer.name(entityType).getVisualOrderText())));
        }

        if (pageEntities.isEmpty()) {
            widgets.addText(Component.translatable("chestcavity_emi.no_entities")
                            .withStyle(ChatFormatting.GRAY), 8, entityStartY, 0xAAAAAA, false);
        }

        int totalPages = Math.max(1, (snapshot.entities().size() + ENTITY_PAGE_SIZE - 1)
                / ENTITY_PAGE_SIZE);
        String pageKey = totalPages > 1
                ? "chestcavity_emi.entity_page_hint"
                : "chestcavity_emi.entity_page_count";
        Component pageHint = Component.translatable(pageKey, page + 1, totalPages,
                snapshot.entities().size()).withStyle(ChatFormatting.GRAY);
        int pageHintX = Math.max(8, RECIPE_WIDTH - 8 - Minecraft.getInstance().font.width(pageHint));
        // Keep the hint in the blank row directly below the 6x3 entity grid.
        // This avoids both the panel border and EMI's bottom search bar.
        widgets.addText(pageHint, pageHintX, 182, 0xAAAAAA, false);
    }

    /** This page is informational, so EMI must not add recipe action buttons. */
    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    private static int displayHeight(ChestCavityTypeData.Snapshot snapshot) {
        return 250;
    }
}
