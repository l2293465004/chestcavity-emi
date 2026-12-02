package ayac.chestcavityemi.client;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiIngredient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * A searchable EMI stack representing an entity type.
 *
 * EMI's index is stack based, so entity previews need a lightweight virtual
 * stack rather than only a drawable widget. The stack renders a compact
 * entity portrait and keeps the entity id in its searchable tooltip/aliases.
 */
public final class EntityEmiStack extends EmiStack {
    private final EntityType<?> entityType;
    private final ResourceLocation id;

    public EntityEmiStack(EntityType<?> entityType) {
        this.entityType = entityType;
        this.id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
    }

    public EntityType<?> entityType() {
        return entityType;
    }

    @Override
    public EmiStack copy() {
        EntityEmiStack copy = new EntityEmiStack(entityType);
        copy.amount = amount;
        copy.chance = chance;
        copy.comparison = comparison;
        copy.setRemainder(getRemainder());
        return copy;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public CompoundTag getNbt() {
        return null;
    }

    @Override
    public Object getKey() {
        return new EntityKey(id);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public ItemStack getItemStack() {
        return ItemStack.EMPTY;
    }

    @Override
    public List<Component> getTooltipText() {
        return List.of(
                entityType.getDescription(),
                Component.literal(id.toString()).withStyle(ChatFormatting.GRAY)
        );
    }

    @Override
    public Component getName() {
        return entityType.getDescription();
    }

    @Override
    public List<ClientTooltipComponent> getTooltip() {
        return getTooltipText().stream()
                .map(component -> ClientTooltipComponent.create(component.getVisualOrderText()))
                .toList();
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, float delta, int flags) {
        if ((flags & EmiIngredient.RENDER_ICON) == 0) {
            return;
        }
        EntityPreviewRenderer.renderPortrait(graphics, entityType, x, y, 16, 16);
    }

    private record EntityKey(ResourceLocation id) {
    }
}
