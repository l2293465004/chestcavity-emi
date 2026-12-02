package ayac.chestcavityemi.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/** Renders real Minecraft entity models inside EMI widgets. */
public final class EntityPreviewRenderer {
    private static final int MODEL_Y_OFFSET = 10;
    private static final float PORTRAIT_Y_ROTATION = 150.0f;
    private static final float MIN_AUTO_SCALE_DIMENSION = 0.75f;
    private static final float BASE_RENDER_SCALE = 1.75f;
    private static final float MAX_AUTO_RENDER_SCALE = 2.0f;
    private static final float PORTRAIT_MODEL_SCALE = 0.5f;
    private static final float RECIPE_MODEL_SCALE = 0.6f;
    private static final int RECIPE_CLIP_PADDING = 3;
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final Map<EntityType<?>, LivingEntity> MODEL_CACHE = new HashMap<>();
    private static final Map<EntityType<?>, LivingEntity> PORTRAIT_CACHE = new HashMap<>();
    private static final Map<EntityType<?>, Float> PORTRAIT_DIMENSIONS = new HashMap<>();
    private static Level cacheLevel;

    private EntityPreviewRenderer() {
    }

    public static void render(GuiGraphics graphics, EntityType<?> entityType,
                              int x, int y, int width, int height, int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (cacheLevel != minecraft.level) {
            clearCaches();
            cacheLevel = minecraft.level;
        }

        LivingEntity entity = MODEL_CACHE.computeIfAbsent(entityType, EntityPreviewRenderer::create);
        if (entity == null) {
            return;
        }
        int scale = legacyScale(entity, entityType, width, height);

        // EMI passes mouse coordinates relative to the recipe group. Vanilla's
        // renderer converts these offsets to smooth atan-based model rotation.
        float mouseOffsetX = x + width / 2.0f - mouseX;
        float mouseOffsetY = y + height / 2.0f - mouseY;
        float yaw = (float) Math.atan(mouseOffsetX / 40.0f);
        float pitch = (float) Math.atan(mouseOffsetY / 40.0f);
        // Do not clip the model to its cell. Some entity render layers extend
        // beyond the collision box; keeping the full render is preferable to
        // hiding parts of the model.
        InventoryScreen.renderEntityInInventoryFollowsAngle(graphics, x + width / 2, y + height / 2 + MODEL_Y_OFFSET,
                scale, yaw, pitch, entity);
    }

    /**
     * Renders a fixed, clipped front portrait for EMI's 16px search index.
     *
     * The scissor keeps large render layers inside the icon instead of letting
     * them drift into adjacent EMI slots.
     */
    public static void renderPortrait(GuiGraphics graphics, EntityType<?> entityType,
                                     int x, int y, int width, int height) {
        drawPortrait(graphics, entityType, x, y, width, height, PORTRAIT_MODEL_SCALE, 0, false);
    }

    /**
     * Renders the mouse-tracking portrait used by the recipe pages, matching
     * the EMI page.
     *
     * <p>JEI reports the slot position but not the cursor, so the cursor is read
     * from the live mouse handler and mapped back into the caller's coordinate
     * space through the current pose. The clip box is widened around the icon
     * because the recipe portrait is scaled past the 16px slot.</p>
     */
    public static void renderPortraitFollowingMouse(GuiGraphics graphics, EntityType<?> entityType,
                                                   int x, int y, int width, int height) {
        drawPortrait(graphics, entityType, x, y, width, height, RECIPE_MODEL_SCALE, RECIPE_CLIP_PADDING, true);
    }

    private static void drawPortrait(GuiGraphics graphics, EntityType<?> entityType,
                                     int x, int y, int width, int height,
                                     float modelScale, int clipPadding, boolean followsMouse) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        if (cacheLevel != minecraft.level) {
            clearCaches();
            cacheLevel = minecraft.level;
        }
        LivingEntity entity = PORTRAIT_CACHE.computeIfAbsent(entityType, EntityPreviewRenderer::create);
        if (entity == null) {
            return;
        }
        int scale = portraitScale(entity, width, height, modelScale);
        enablePortraitScissor(graphics, x - clipPadding, y - clipPadding,
                width + clipPadding * 2, height + clipPadding * 2);
        float oldBodyRot = entity.yBodyRot;
        float oldBodyRotO = entity.yBodyRotO;
        float oldYRot = entity.getYRot();
        float oldXRot = entity.getXRot();
        float oldHeadRot = entity.yHeadRot;
        float oldHeadRotO = entity.yHeadRotO;
        try {
            if (followsMouse) {
                float yaw = (float) Math.atan((x + width / 2.0f - mouseXInPoseSpace(graphics)) / 40.0f);
                float pitch = (float) Math.atan((y + height / 2.0f - mouseYInPoseSpace(graphics)) / 40.0f);
                InventoryScreen.renderEntityInInventoryFollowsAngle(graphics,
                        x + width / 2, y + height - 1, scale, yaw, pitch, entity);
            } else {
                // Create Biotech's GUI transform uses Y=330 degrees. Vanilla's
                // inventory helper faces entities at 180 degrees, so 150 degrees
                // reproduces the same fixed three-quarter view without head twist.
                entity.yBodyRot = PORTRAIT_Y_ROTATION;
                entity.yBodyRotO = PORTRAIT_Y_ROTATION;
                entity.setYRot(PORTRAIT_Y_ROTATION);
                entity.setXRot(0.0f);
                entity.yHeadRot = PORTRAIT_Y_ROTATION;
                entity.yHeadRotO = PORTRAIT_Y_ROTATION;
                InventoryScreen.renderEntityInInventory(
                        graphics,
                        x + width / 2,
                        y + height - 1,
                        scale,
                        new Quaternionf().rotateZ((float) Math.PI),
                        new Quaternionf(),
                        entity
                );
            }
        } finally {
            entity.yBodyRot = oldBodyRot;
            entity.yBodyRotO = oldBodyRotO;
            entity.setYRot(oldYRot);
            entity.setXRot(oldXRot);
            entity.yHeadRot = oldHeadRot;
            entity.yHeadRotO = oldHeadRotO;
            graphics.disableScissor();
        }
    }

    /**
     * Clips the portrait to its icon box.
     *
     * <p>{@code GuiGraphics.enableScissor} takes absolute GUI coordinates and
     * ignores the pose stack, while callers pass coordinates relative to that
     * stack: JEI draws every recipe under a translate to the recipe origin.
     * Folding the current pose in keeps the clip on the icon; without it the
     * clip lands elsewhere on the screen and hides the model completely.</p>
     */
    private static void enablePortraitScissor(GuiGraphics graphics, int x, int y, int width, int height) {
        Matrix4f pose = graphics.pose().last().pose();
        float scaleX = pose.m00();
        float scaleY = pose.m11();
        int left = Math.round(pose.m30() + scaleX * x);
        int top = Math.round(pose.m31() + scaleY * y);
        graphics.enableScissor(left, top,
                left + Math.round(scaleX * width), top + Math.round(scaleY * height));
    }

    /**
     * Maps the live cursor into the coordinate space of the current pose.
     *
     * <p>JEI draws every recipe under a translate to the recipe origin, so the
     * absolute cursor has to lose that translate before it can be compared with
     * the recipe-local slot coordinates.</p>
     */
    private static float mouseXInPoseSpace(GuiGraphics graphics) {
        return mouseInPoseSpace(graphics, true);
    }

    private static float mouseYInPoseSpace(GuiGraphics graphics) {
        return mouseInPoseSpace(graphics, false);
    }

    private static float mouseInPoseSpace(GuiGraphics graphics, boolean horizontal) {
        Minecraft minecraft = Minecraft.getInstance();
        Matrix4f pose = graphics.pose().last().pose();
        double cursor = horizontal ? minecraft.mouseHandler.xpos() : minecraft.mouseHandler.ypos();
        double offset = horizontal ? pose.m30() : pose.m31();
        return (float) (cursor / minecraft.getWindow().getGuiScale() - offset);
    }

    public static Component name(EntityType<?> entityType) {
        return entityType.getDescription();
    }

    private static void clearCaches() {
        MODEL_CACHE.clear();
        PORTRAIT_CACHE.clear();
        PORTRAIT_DIMENSIONS.clear();
    }

    private static int legacyScale(LivingEntity entity, EntityType<?> entityType, int width, int height) {
        float size = Math.max(entity.getBbHeight(), entity.getBbWidth());
        int renderSize = Math.max(1, Math.min(width, height) - 4);
        float normalizedSize = size / 1.8f;
        float sizeCurve = (float) Math.pow(normalizedSize, 0.8d);
        float desiredSize = sizeCurve * renderSize * 0.75f;
        float minSize = renderSize * 0.35f;
        float boundedSize = Math.max(minSize, Math.min(renderSize, desiredSize));
        int scale = Math.max(1, Math.round(boundedSize / Math.max(size, 0.1f)));
        return entityType == EntityType.ENDER_DRAGON ? scale * 2 : scale;
    }

    private static int portraitScale(LivingEntity entity, int width, int height, float modelScale) {
        float dimension = PORTRAIT_DIMENSIONS.computeIfAbsent(
                entity.getType(), ignored -> measurePortraitDimension(entity));
        float autoScale = Math.min(BASE_RENDER_SCALE / dimension, MAX_AUTO_RENDER_SCALE);
        int iconSize = Math.max(1, Math.min(width, height));
        return Math.max(1, Math.round(iconSize * modelScale * autoScale));
    }

    /** Measures the real rendered X/Y/Z bounds, matching Create Biotech. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static float measurePortraitDimension(LivingEntity entity) {
        GeometryBounds bounds = new GeometryBounds();
        float oldYRot = entity.getYRot();
        float oldYRotO = entity.yRotO;
        float oldXRot = entity.getXRot();
        float oldXRotO = entity.xRotO;
        float oldBodyRot = entity.yBodyRot;
        float oldBodyRotO = entity.yBodyRotO;
        float oldHeadRot = entity.yHeadRot;
        float oldHeadRotO = entity.yHeadRotO;
        try {
            entity.setYRot(0.0f);
            entity.yRotO = 0.0f;
            entity.setXRot(0.0f);
            entity.xRotO = 0.0f;
            entity.yBodyRot = 0.0f;
            entity.yBodyRotO = 0.0f;
            entity.yHeadRot = 0.0f;
            entity.yHeadRotO = 0.0f;

            EntityRenderer renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
            MultiBufferSource buffers = renderType -> new GeometryBoundsVertexConsumer(bounds);
            RenderSystem.runAsFancy(() -> renderer.render(
                    entity, 0.0f, 1.0f, new PoseStack(), buffers, FULL_BRIGHT));
        } catch (RuntimeException | LinkageError ignored) {
            // Third-party renderers may require a live render target. Their
            // collision dimensions provide a stable fallback.
        } finally {
            entity.setYRot(oldYRot);
            entity.yRotO = oldYRotO;
            entity.setXRot(oldXRot);
            entity.xRotO = oldXRotO;
            entity.yBodyRot = oldBodyRot;
            entity.yBodyRotO = oldBodyRotO;
            entity.yHeadRot = oldHeadRot;
            entity.yHeadRotO = oldHeadRotO;
        }
        float fallback = Math.max(entity.getBbHeight(), entity.getBbWidth());
        return Math.max(MIN_AUTO_SCALE_DIMENSION,
                bounds.hasVertices() ? bounds.largestDimension() : fallback);
    }

    private static final class GeometryBounds {
        private float minX = Float.POSITIVE_INFINITY;
        private float minY = Float.POSITIVE_INFINITY;
        private float minZ = Float.POSITIVE_INFINITY;
        private float maxX = Float.NEGATIVE_INFINITY;
        private float maxY = Float.NEGATIVE_INFINITY;
        private float maxZ = Float.NEGATIVE_INFINITY;

        void include(float x, float y, float z) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
        }

        boolean hasVertices() {
            return minX != Float.POSITIVE_INFINITY;
        }

        float largestDimension() {
            return Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ));
        }
    }

    private static final class GeometryBoundsVertexConsumer implements VertexConsumer {
        private final GeometryBounds bounds;

        private GeometryBoundsVertexConsumer(GeometryBounds bounds) {
            this.bounds = bounds;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            bounds.include((float) x, (float) y, (float) z);
            return this;
        }

        @Override
        public VertexConsumer vertex(Matrix4f matrix, float x, float y, float z) {
            Vector3f transformed = matrix.transformPosition(x, y, z, new Vector3f());
            bounds.include(transformed.x, transformed.y, transformed.z);
            return this;
        }

        @Override public VertexConsumer color(int red, int green, int blue, int alpha) { return this; }
        @Override public VertexConsumer uv(float u, float v) { return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
        @Override public VertexConsumer uv2(int u, int v) { return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { return this; }
        @Override public void endVertex() { }
        @Override public void defaultColor(int red, int green, int blue, int alpha) { }
        @Override public void unsetDefaultColor() { }
    }

    private static LivingEntity create(EntityType<?> entityType) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        if (entityType == EntityType.PLAYER) {
            // EntityType.PLAYER has no ordinary factory; reuse the local player model
            // without changing its live gameplay state.
            return minecraft.player;
        }
        try {
            if (!(entityType.create(minecraft.level) instanceof LivingEntity living)) {
                return null;
            }
            living.setNoGravity(true);
            living.setInvulnerable(true);
            living.setSilent(true);
            living.setPos(0.0, 0.0, 0.0);
            return living;
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
