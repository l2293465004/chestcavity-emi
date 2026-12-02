package ayac.chestcavityemi.client;

import com.google.gson.Gson;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.tigereye.chestcavity.registration.CCItems;
import net.tigereye.chestcavity.chestcavities.ChestCavityInventory;
import net.tigereye.chestcavity.chestcavities.ChestCavityType;
import net.tigereye.chestcavity.chestcavities.types.GeneratedChestCavityType;
import net.tigereye.chestcavity.chestcavities.types.json.GeneratedChestCavityAssignmentManager;
import net.tigereye.chestcavity.chestcavities.types.json.ChestCavityAssignmentJsonFormat;
import net.tigereye.chestcavity.chestcavities.types.json.ChestCavityAssignmentSerializer;
import net.tigereye.chestcavity.chestcavities.types.json.GeneratedChestCavityTypeManager;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds a client snapshot from Chest Cavity's generated resource data. */
public final class ChestCavityTypeData {
    private static final Gson GSON = new Gson();
    public static final TagKey<Item> KUBEJS_CHEST_OPENERS = TagKey.create(
            Registries.ITEM, ResourceLocation.fromNamespaceAndPath("kubejs", "chest_opener"));

    private ChestCavityTypeData() {
    }

    public static List<Snapshot> collect() {
        Map<ResourceLocation, GeneratedChestCavityType> types =
                GeneratedChestCavityTypeManager.GeneratedChestCavityTypes;
        Map<ResourceLocation, ResourceLocation> assignments =
                GeneratedChestCavityAssignmentManager.GeneratedChestCavityAssignments;
        if (types == null || types.isEmpty() || assignments == null) {
            return List.of();
        }

        Map<ResourceLocation, List<EntityType<?>>> entitiesByType = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, ResourceLocation> assignment : assignments.entrySet()) {
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(assignment.getKey()).orElse(null);
            if (entityType == null) {
                continue;
            }
            entitiesByType.computeIfAbsent(assignment.getValue(), ignored -> new ArrayList<>()).add(entityType);
        }

        List<Snapshot> result = new ArrayList<>();
        for (Map.Entry<ResourceLocation, GeneratedChestCavityType> entry : types.entrySet()) {
            List<EntityType<?>> entities = entitiesByType.getOrDefault(entry.getKey(), List.of());
            entities = new ArrayList<>(entities);
            entities.sort(Comparator.comparing(EntityType::getDescriptionId));
            result.add(new Snapshot(entry.getKey(), entry.getValue(), readOrgans(entry.getValue()), entities));
        }
        result.sort(Comparator.comparing(snapshot -> snapshot.id().toString()));
        return result;
    }

    private static List<ItemStack> readOrgans(ChestCavityType type) {
        ChestCavityInventory inventory;
        try {
            inventory = type.getDefaultChestCavity();
        } catch (RuntimeException ignored) {
            return List.of();
        }
        if (inventory == null) {
            return List.of();
        }
        List<ItemStack> organs = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            // Keep empty slots so the EMI preview preserves Chest Cavity's biological layout.
            organs.add(stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        }
        return organs;
    }

    public static List<Item> collectOpeners() {
        List<Item> result = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item.builtInRegistryHolder().is(KUBEJS_CHEST_OPENERS)) {
                result.add(item);
            }
        }
        if (CCItems.CHEST_OPENER != null && !result.contains(CCItems.CHEST_OPENER)) {
            result.add(CCItems.CHEST_OPENER);
        }
        result.sort(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()));
        return result;
    }

    /**
     * EMI freezes virtual search stacks before deferred recipes are built.
     * Read the raw Chest Cavity assignment resources here so the index sees
     * every entity even while Chest Cavity's reload listener is still filling
     * its generated assignment map.
     */
    public static List<EntityType<?>> collectIndexedEntities() {
        Set<ResourceLocation> entityIds = new LinkedHashSet<>();
        Map<ResourceLocation, ResourceLocation> generatedAssignments =
                GeneratedChestCavityAssignmentManager.GeneratedChestCavityAssignments;
        if (generatedAssignments != null) entityIds.addAll(generatedAssignments.keySet());

        try {
            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            ChestCavityAssignmentSerializer serializer = new ChestCavityAssignmentSerializer();
            resourceManager.listResources("entity_assignment", id -> id.getPath().endsWith(".json"))
                    .forEach((id, resource) -> {
                        try (Reader reader = resource.openAsReader()) {
                            ChestCavityAssignmentJsonFormat assignment = GSON.fromJson(reader,
                                    ChestCavityAssignmentJsonFormat.class);
                            entityIds.addAll(serializer.read(id, assignment).keySet());
                        } catch (Exception ignored) {
                            // Chest Cavity handles malformed assignment files during its own reload.
                        }
                    });
        } catch (RuntimeException ignored) {
            // Keep generated assignments as a fallback during an incomplete resource reload.
        }

        List<EntityType<?>> result = new ArrayList<>();
        for (ResourceLocation entityId : entityIds) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).ifPresent(result::add);
        }
        result.sort(Comparator.comparing(EntityType::getDescriptionId));
        return result;
    }

    /**
     * Resolves the display name of a Chest Cavity type from its resource id.
     *
     * <p>Chest Cavity ships its type names as translation keys that are not
     * always reachable from the generated type object, so the keys are probed
     * here and a readable fallback is derived from the file name.</p>
     */
    public static Component typeName(ResourceLocation id) {
        String path = id.getPath();
        if (path.endsWith(".json")) {
            path = path.substring(0, path.length() - ".json".length());
        }
        String dottedPath = path.replace('/', '.');
        String[] keys = {
                "chestcavity.type." + dottedPath,
                "chestcavity.types." + dottedPath,
                "chestcavity." + dottedPath,
                "chestcavity.type." + id.getNamespace() + "." + dottedPath,
                "chestcavity.types." + id.getNamespace() + "." + dottedPath,
                "chestcavity.type." + id.getNamespace() + "." + path,
                id.getNamespace() + ".chestcavity.type." + dottedPath
        };
        for (String key : keys) {
            Component translated = Component.translatable(key);
            if (!translated.getString().equals(key)) {
                return translated;
            }
        }
        String name = path.substring(path.lastIndexOf('/') + 1).replace('_', ' ');
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        return Component.literal(name);
    }

    public record Snapshot(ResourceLocation id, ChestCavityType type, List<ItemStack> organs,
                           List<EntityType<?>> entities) {
    }
}
