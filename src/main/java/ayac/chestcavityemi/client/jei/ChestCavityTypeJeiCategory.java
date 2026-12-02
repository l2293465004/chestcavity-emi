package ayac.chestcavityemi.client.jei;

import ayac.chestcavityemi.ChestCavityEmi;
import ayac.chestcavityemi.client.ChestCavityTypeData;
import ayac.chestcavityemi.client.ChestCavityUiRenderer;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.tigereye.chestcavity.registration.CCItems;

import java.util.List;

/**
 * JEI category mirroring the EMI Chest Cavity type page.
 *
 * <p>The bundled texture already contains the 9x3 organ slot frames, so the
 * category draws it as the recipe background and lets JEI place slots on top.
 * Entities are real JEI ingredients, which makes them searchable and focusable
 * instead of being paint-only decorations.</p>
 */
public final class ChestCavityTypeJeiCategory implements IRecipeCategory<ChestCavityTypeJeiRecipe> {
    public static final RecipeType<ChestCavityTypeJeiRecipe> RECIPE_TYPE = RecipeType.create(
            ChestCavityEmi.MOD_ID, "chest_cavity_type", ChestCavityTypeJeiRecipe.class);

    public static final int ENTITY_PAGE_SIZE = 18;
    public static final int WIDTH = 192;
    public static final int HEIGHT = 194;

    private static final int CAVITY_X = 8;
    private static final int CAVITY_Y = 4;
    private static final int ORGAN_SLOTS = 27;
    private static final int ENTITY_COLUMNS = 6;
    private static final int ENTITY_CELL_SIZE = 28;
    private static final int ENTITY_CELL_STEP = 29;
    private static final int ENTITY_GRID_X = 8;
    private static final int ENTITY_GRID_Y = 88;
    private static final int FOOTER_Y = 182;
    private static final int TEXT_MARGIN = 8;
    private static final int TEXT_COLOR = 0xFFAAAAAA;

    private final IDrawable icon;
    private final IDrawable background;

    public ChestCavityTypeJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(categoryIconStack());
        this.background = new CavityBackground();
    }

    private static ItemStack categoryIconStack() {
        return new ItemStack(CCItems.CHEST_OPENER == null ? Items.CHEST : CCItems.CHEST_OPENER);
    }

    @Override
    public RecipeType<ChestCavityTypeJeiRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.category.chestcavity_emi.chest_cavity_type");
    }

    /**
     * Returns the cavity texture as the recipe background.
     *
     * <p>JEI draws {@code getBackground()} before the ingredient slots, but
     * draws {@code createRecipeExtras} widgets and drawables after them, so a
     * texture with baked-in slot frames has to be returned here to stay under
     * the items. The method is deprecated for removal in newer JEI releases,
     * but it is still the only pre-slot drawing hook in the 15.x line.</p>
     */
    @Override
    @SuppressWarnings("removal")
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public ResourceLocation getRegistryName(ChestCavityTypeJeiRecipe recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ChestCavityTypeJeiRecipe recipe, IFocusGroup focuses) {
        List<ItemStack> organs = recipe.snapshot().organs();
        for (int index = 0; index < Math.min(ORGAN_SLOTS, organs.size()); index++) {
            ItemStack stack = organs.get(index);
            if (stack.isEmpty()) {
                // Empty slots stay empty so the biological layout is preserved.
                continue;
            }
            builder.addSlot(RecipeIngredientRole.INPUT,
                            CAVITY_X + 7 + (index % 9) * 18,
                            CAVITY_Y + 10 + (index / 9) * 18)
                    .addItemStack(stack);
        }

        List<EntityType<?>> entities = recipe.pageEntities();
        for (int index = 0; index < entities.size(); index++) {
            int cellX = ENTITY_GRID_X + (index % ENTITY_COLUMNS) * ENTITY_CELL_STEP;
            int cellY = ENTITY_GRID_Y + (index / ENTITY_COLUMNS) * ENTITY_CELL_STEP;
            builder.addSlot(RecipeIngredientRole.OUTPUT, cellX, cellY)
                    // Centre the 16px portrait inside the 28px cell so the grid
                    // spacing matches the EMI page exactly.
                    .setPosition(cellX, cellY, ENTITY_CELL_SIZE, ENTITY_CELL_SIZE,
                            HorizontalAlignment.CENTER, VerticalAlignment.CENTER)
                    .setCustomRenderer(EntityIngredientType.INSTANCE, EntityIngredientRenderer.RECIPE_SLOT)
                    .addIngredient(EntityIngredientType.INSTANCE, new EntityIngredient(entities.get(index)));
        }
    }

    @Override
    public void draw(ChestCavityTypeJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        int totalEntities = recipe.snapshot().entities().size();
        int totalPages = Math.max(1, (totalEntities + ENTITY_PAGE_SIZE - 1) / ENTITY_PAGE_SIZE);
        Component pageHint = Component
                .translatable("chestcavity_emi.entity_page_count", recipe.page() + 1, totalPages, totalEntities)
                .withStyle(ChatFormatting.GRAY);
        guiGraphics.drawString(font, pageHint,
                WIDTH - TEXT_MARGIN - font.width(pageHint), FOOTER_Y, TEXT_COLOR, false);

        Component typeName = ChestCavityTypeData.typeName(recipe.snapshot().id());
        int available = WIDTH - TEXT_MARGIN * 3 - font.width(pageHint);
        if (font.width(typeName) <= available) {
            guiGraphics.drawString(font, typeName, TEXT_MARGIN, FOOTER_Y, TEXT_COLOR, false);
        }

        if (recipe.pageEntities().isEmpty()) {
            guiGraphics.drawString(font,
                    Component.translatable("chestcavity_emi.no_entities").withStyle(ChatFormatting.GRAY),
                    ENTITY_GRID_X, ENTITY_GRID_Y, TEXT_COLOR, false);
        }
    }

    /** Recipe background: the bundled chest cavity texture at its layout offset. */
    private static final class CavityBackground implements IDrawable {
        @Override
        public int getWidth() {
            return WIDTH;
        }

        @Override
        public int getHeight() {
            return HEIGHT;
        }

        @Override
        public void draw(GuiGraphics guiGraphics, int x, int y) {
            ChestCavityUiRenderer.render(guiGraphics, x + CAVITY_X, y + CAVITY_Y);
        }
    }
}
