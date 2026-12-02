package ayac.chestcavityemi.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** Draws the bundled Chest Cavity preview texture at its 176px-wide layout size. */
public final class ChestCavityUiRenderer {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "chestcavity_emi", "textures/gui/chest_cavity.png");

    private ChestCavityUiRenderer() {
    }

    public static void render(GuiGraphics graphics, int x, int y) {
        // The supplied image keeps a 256x256 transparent canvas; its visible
        // chest layout is 176px wide and 81px high after the 5px top/bottom crop.
        graphics.blit(TEXTURE, x, y, 0, 0, 176, 81, 256, 256);
    }
}
