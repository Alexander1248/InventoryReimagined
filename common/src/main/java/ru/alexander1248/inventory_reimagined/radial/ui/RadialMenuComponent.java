package ru.alexander1248.inventory_reimagined.radial.ui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

public class RadialMenuComponent {
    private static final float HALF_PI = (float) (Math.PI / 2.0d);

    private final List<ItemStack> items;
    private final List<Float> slotAlphas;
    private final IntConsumer onSelect;
    private final Settings settings;
    private long openedAt;
    private int hoveredIndex = -1;
    private int centerX;
    private int centerY;
    private SelectionMode selectionMode = SelectionMode.DIRECTIONAL;

    public RadialMenuComponent(ItemStack... items) {
        this(Arrays.asList(items), index -> {}, Settings.defaults());
    }

    public RadialMenuComponent(List<ItemStack> items) {
        this(items, index -> {}, Settings.defaults());
    }

    public RadialMenuComponent(List<ItemStack> items, IntConsumer onSelect) {
        this(items, onSelect, Settings.defaults());
    }

    public RadialMenuComponent(List<ItemStack> items, IntConsumer onSelect, Settings settings) {
        this.items = items;
        this.slotAlphas = new ArrayList<>(Collections.nCopies(items.size(), 1.0f));
        this.onSelect = onSelect;
        this.settings = settings;
    }

    public void open() {
        this.openedAt = System.currentTimeMillis();
    }

    public void setCenter(int centerX, int centerY) {
        this.centerX = centerX;
        this.centerY = centerY;
    }

    public void setSelectionMode(SelectionMode selectionMode) {
        this.selectionMode = selectionMode;
    }

    public SelectionMode getSelectionMode() {
        return selectionMode;
    }

    public Settings getSettings() {
        return settings;
    }

    public void setItem(int index, ItemStack stack) {
        this.ensureMetadataSize();
        this.items.set(index, stack);
    }

    public List<ItemStack> getItems() {
        return this.items;
    }

    public void setSlotAlpha(int index, float alpha) {
        this.ensureMetadataSize();
        this.slotAlphas.set(index, Mth.clamp(alpha, 0.0f, 1.0f));
    }

    public void resetSlotAlphas() {
        this.ensureMetadataSize();
        Collections.fill(this.slotAlphas, 1.0f);
    }

    public int findIndexAt(double mouseX, double mouseY) {
        return this.findHoveredIndex(mouseX, mouseY);
    }

    public int replaceItemAt(double mouseX, double mouseY, ItemStack stack) {
        int index = this.findHoveredIndex(mouseX, mouseY);
        if (index < 0) {
            return -1;
        }
        this.items.set(index, stack.copy());
        return index;
    }

    public void render(GuiGraphics guiGraphics, Font font, int mouseX, int mouseY, float partialTick) {
        this.ensureMetadataSize();
        this.hoveredIndex = this.findHoveredIndex(mouseX, mouseY);
        float openProgress = this.getOpenProgress();
        float easedOpenProgress = 1.0f - (float) Math.pow(1.0f - openProgress, 3.0d);
        float pulse = 0.5f + 0.5f * Mth.sin((System.currentTimeMillis() % 1000L) / 1000.0f * Mth.TWO_PI);

        float innerRadius = settings.innerRadius * (settings.introInnerRadiusScale + (1.0f - settings.introInnerRadiusScale) * easedOpenProgress);
        float outerRadius = settings.outerRadius * easedOpenProgress;

        this.drawGeometry(guiGraphics, innerRadius, outerRadius, pulse);

        for (int index = 0; index < this.items.size(); index++) {
            boolean hovered = index == this.hoveredIndex;
            float hoverBoost = hovered ? (settings.hoverScaleBoost + pulse * settings.hoverScalePulse) : 0.0f;
            float sectorOuterRadius = outerRadius * (1.0f + hoverBoost);
            float sectorInnerRadius = innerRadius * (hovered ? settings.hoverInnerScale : 1.0f);
            AngularSlice slice = this.getRenderSlice(index);

            ItemStack stack = this.items.get(index);
            float centerAngle = (slice.startAngle() + slice.endAngle()) / 2.0f;
            float itemRadius = Mth.lerp(0.5f, sectorInnerRadius, sectorOuterRadius) + (hovered ? settings.hoverItemOffset : 0.0f);
            int itemCenterX = centerX + Mth.floor(Mth.cos(centerAngle) * itemRadius);
            int itemCenterY = centerY + Mth.floor(Mth.sin(centerAngle) * itemRadius);
            if (!stack.isEmpty()) {
                this.renderStack(guiGraphics, font, stack, itemCenterX, itemCenterY, easedOpenProgress, this.slotAlphas.get(index));
            }

            this.renderSlotLabel(guiGraphics, font, index, itemCenterX, itemCenterY, this.slotAlphas.get(index));
        }

        ItemStack hoveredStack = this.getHoveredStack();
        if (!hoveredStack.isEmpty()) {
            guiGraphics.renderTooltip(font, hoveredStack, mouseX, mouseY);
        }
    }

    private void drawGeometry(GuiGraphics guiGraphics, float innerRadius, float outerRadius, float pulse) {
        float easedOpenProgress = this.getOpenProgressEased();
        this.drawTexturedQuad(
                guiGraphics,
                settings.centralTexture,
                centerX - settings.centerRadius, centerY - settings.centerRadius, 0.0f, 0.0f,
                centerX - settings.centerRadius, centerY + settings.centerRadius, 0.0f, 1.0f,
                centerX + settings.centerRadius, centerY + settings.centerRadius, 1.0f, 1.0f,
                centerX + settings.centerRadius, centerY - settings.centerRadius, 1.0f, 0.0f
        );

        for (int index = 0; index < this.items.size(); index++) {
            boolean hovered = index == this.hoveredIndex;
            float hoverBoost = hovered ? (settings.hoverScaleBoost + pulse * settings.hoverScalePulse) : 0.0f;
            float sectorOuterRadius = outerRadius * (1.0f + hoverBoost);
            float sectorInnerRadius = innerRadius * (hovered ? settings.hoverInnerScale : 1.0f);
            AngularSlice slice = this.getRenderSlice(index);
            this.drawSegment(guiGraphics, centerX, centerY, sectorInnerRadius, sectorOuterRadius, slice.startAngle(), slice.endAngle(), hovered);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        int index = this.findHoveredIndex(mouseX, mouseY);
        if (index < 0) {
            return false;
        }
        this.onSelect.accept(index);
        return true;
    }

    public int getHoveredIndex() {
        return hoveredIndex;
    }

    public ItemStack getHoveredStack() {
        if (hoveredIndex < 0 || hoveredIndex >= this.items.size()) {
            return ItemStack.EMPTY;
        }
        return this.items.get(hoveredIndex);
    }

    private int findHoveredIndex(double mouseX, double mouseY) {
        if (this.items.isEmpty()) {
            return -1;
        }
        if (this.selectionMode == SelectionMode.INTERSECTION || this.selectionMode == SelectionMode.HYBRID) {
            int intersectionIndex = this.findIntersectionIndex(mouseX, mouseY);
            if (intersectionIndex >= 0 || this.selectionMode == SelectionMode.INTERSECTION) {
                return intersectionIndex;
            }
        }
        if (this.selectionMode == SelectionMode.DIRECTIONAL || this.selectionMode == SelectionMode.HYBRID) {
            return this.findDirectionalIndex(mouseX, mouseY);
        }
        return -1;
    }

    private int findDirectionalIndex(double mouseX, double mouseY) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < settings.deadzoneRadius || distance > settings.outerRadius + settings.selectionOuterPadding) {
            return -1;
        }

        float angle = (float) Math.atan2(dy, dx);
        float normalizedAngle = angle + HALF_PI;
        if (normalizedAngle < 0.0f) {
            normalizedAngle += Mth.TWO_PI;
        }

        float step = Mth.TWO_PI / this.items.size();
        return Mth.floor(normalizedAngle / step) % this.items.size();
    }

    private int findIntersectionIndex(double mouseX, double mouseY) {
        float innerRadius = settings.innerRadius;
        float outerRadius = settings.outerRadius;

        for (int index = 0; index < this.items.size(); index++) {
            AngularSlice slice = this.getSlice(index);
            float centerAngle = (slice.startAngle() + slice.endAngle()) / 2.0f;
            float itemRadius = Mth.lerp(0.5f, innerRadius, outerRadius);
            int itemCenterX = centerX + Mth.floor(Mth.cos(centerAngle) * itemRadius);
            int itemCenterY = centerY + Mth.floor(Mth.sin(centerAngle) * itemRadius);
            int half = settings.hitboxSize / 2;

            if (mouseX >= itemCenterX - half && mouseX < itemCenterX + half
                    && mouseY >= itemCenterY - half && mouseY < itemCenterY + half) {
                return index;
            }
        }

        return -1;
    }

    private void renderStack(GuiGraphics guiGraphics, Font font, ItemStack stack, int centerX, int centerY, float openProgress, float alpha) {
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(centerX, centerY, 0.0f);
        float introScale = settings.itemIntroScaleMin + (settings.itemIntroScaleMax - settings.itemIntroScaleMin) * openProgress;
        pose.scale(introScale, introScale, 1.0f);
        int itemX = -settings.itemSize / 2;
        int itemY = -settings.itemSize / 2;
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha);
        guiGraphics.renderItem(stack, itemX, itemY);
        guiGraphics.renderItemDecorations(font, stack, itemX, itemY);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private void renderSlotLabel(GuiGraphics guiGraphics, Font font, int index, int anchorX, int anchorY, float alpha) {
        String label = this.formatSlotLabel(index);
        if (label.isEmpty()) {
            return;
        }

        int x = anchorX - font.width(label) / 2 + settings.slotLabelOffsetX;
        int y = anchorY + settings.slotLabelOffsetY;
        guiGraphics.drawString(font, label, x, y, this.withAlpha(settings.slotLabelColor, alpha), settings.slotLabelShadow);
    }

    private void drawSegment(GuiGraphics guiGraphics, int centerX, int centerY, float innerRadius, float outerRadius, float startAngle, float endAngle, boolean hovered) {
        var segments = Math.max(1, settings.segmentCount / items.size());
        var angleStep = (endAngle - startAngle) / segments;
        var angle = startAngle;
        for (int i = 0; i < segments; i++) {
            float innerStartX = centerX + Mth.cos(angle) * innerRadius;
            float innerStartY = centerY + Mth.sin(angle) * innerRadius;
            float outerStartX = centerX + Mth.cos(angle) * outerRadius;
            float outerStartY = centerY + Mth.sin(angle) * outerRadius;
            angle += angleStep;
            float outerEndX = centerX + Mth.cos(angle) * outerRadius;
            float outerEndY = centerY + Mth.sin(angle) * outerRadius;
            float innerEndX = centerX + Mth.cos(angle) * innerRadius;
            float innerEndY = centerY + Mth.sin(angle) * innerRadius;
            float u0 = (float) i / segments;
            float u1 = (float) (i + 1) / segments;
            this.drawTexturedQuad(
                    guiGraphics,
                    hovered ? settings.segmentHoverTexture : settings.segmentBaseTexture,
                    innerStartX, innerStartY, u0, 0.0f,
                    outerStartX, outerStartY, u0, 1.0f,
                    outerEndX, outerEndY, u1, 1.0f,
                    innerEndX, innerEndY, u1, 0.0f
            );
        }
    }

    private void drawTexturedQuad(
            GuiGraphics guiGraphics, ResourceLocation texture,
            float x1, float y1, float u1, float v1,
            float x2, float y2, float u2, float v2,
            float x3, float y3, float u3, float v3,
            float x4, float y4, float u4, float v4
    ) {
        Matrix4f matrix = guiGraphics.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
        BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.addVertex(matrix, x1, y1, 0.0f).setUv(u1, v1);
        bufferBuilder.addVertex(matrix, x2, y2, 0.0f).setUv(u2, v2);
        bufferBuilder.addVertex(matrix, x3, y3, 0.0f).setUv(u3, v3);
        bufferBuilder.addVertex(matrix, x4, y4, 0.0f).setUv(u4, v4);
        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }

    private AngularSlice getSlice(int index) {
        float step = Mth.TWO_PI / this.items.size();
        float gap = (float) Math.toRadians(settings.sectorGapDegrees);
        float start = -HALF_PI + step * index + gap * 0.5f;
        float end = -HALF_PI + step * (index + 1) - gap * 0.5f;
        return new AngularSlice(start, end);
    }

    private AngularSlice getRenderSlice(int index) {
        float step = Mth.TWO_PI / this.items.size();
        float gapDegrees = settings.seamlessSegments ? 0.0f : settings.sectorGapDegrees;
        float gap = (float) Math.toRadians(gapDegrees);
        float start = -HALF_PI + step * index + gap * 0.5f;
        float end = -HALF_PI + step * (index + 1) - gap * 0.5f;
        return new AngularSlice(start, end);
    }

    private float getOpenProgress() {
        if (this.openedAt == 0L) {
            return 1.0f;
        }
        return Mth.clamp((System.currentTimeMillis() - this.openedAt) / (float) settings.openAnimationMs, 0.0f, 1.0f);
    }

    private float getOpenProgressEased() {
        float openProgress = this.getOpenProgress();
        return 1.0f - (float) Math.pow(1.0f - openProgress, 3.0d);
    }

    private String formatSlotLabel(int index) {
        String template = settings.slotLabelTemplate;
        if (template == null || template.isBlank()) {
            return "";
        }

        String hotbar = index < 10
                ? (index == 9 ? "0" : Integer.toString(index + 1))
                : Integer.toString(index + 1);
        return template
                .replace("{index}", Integer.toString(index + 1))
                .replace("{slot}", Integer.toString(index + 1))
                .replace("{hotbar}", hotbar)
                .replace("{key}", hotbar);
    }

    private int withAlpha(int color, float alpha) {
        int baseAlpha = (color >>> 24) & 255;
        int finalAlpha = Mth.clamp(Math.round(baseAlpha * Mth.clamp(alpha, 0.0f, 1.0f)), 0, 255);
        return (finalAlpha << 24) | (color & 0x00FFFFFF);
    }

    private int multiplyAlpha(int color, float multiplier) {
        int baseAlpha = (color >>> 24) & 255;
        int scaledAlpha = Mth.clamp(Math.round(baseAlpha * Mth.clamp(multiplier, 0.0f, 1.0f)), 0, 255);
        return (scaledAlpha << 24) | (color & 0x00FFFFFF);
    }
    private int lerpColor(int from, int to, float delta) {
        float clamped = Mth.clamp(delta, 0.0f, 1.0f);
        int a = Mth.floor(Mth.lerp(clamped, (from >>> 24) & 255, (to >>> 24) & 255));
        int r = Mth.floor(Mth.lerp(clamped, (from >>> 16) & 255, (to >>> 16) & 255));
        int g = Mth.floor(Mth.lerp(clamped, (from >>> 8) & 255, (to >>> 8) & 255));
        int b = Mth.floor(Mth.lerp(clamped, from & 255, to & 255));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void ensureMetadataSize() {
        while (this.slotAlphas.size() < this.items.size()) {
            this.slotAlphas.add(1.0f);
        }
        while (this.slotAlphas.size() > this.items.size()) {
            this.slotAlphas.remove(this.slotAlphas.size() - 1);
        }
    }

    private record AngularSlice(float startAngle, float endAngle) {
    }

    public enum SelectionMode {
        DIRECTIONAL,
        INTERSECTION,
        HYBRID
    }

    public static class Settings {
        public int itemSize = 16;
        public float innerRadius = 30.0f;
        public float outerRadius = 82.0f;
        public float deadzoneRadius = 20.0f;
        public int segmentCount = 120;
        public int sectorGapDegrees = 3;
        public boolean seamlessSegments = true;
        public long openAnimationMs = 180L;
        public float hoverScaleBoost = 0.10f;
        public float hoverScalePulse = 0.04f;
        public float hoverInnerScale = 0.92f;
        public float hoverItemOffset = 2.5f;
        public float itemIntroScaleMin = 0.9f;
        public float itemIntroScaleMax = 1.0f;
        public float introInnerRadiusScale = 0.7f;
        public float selectionOuterPadding = 20.0f;
        public int hitboxSize = 28;
        public float centerRadius = 20.0f;
        public String slotLabelTemplate = "";
        public int slotLabelColor = 0xFFFFFFFF;
        public boolean slotLabelShadow = true;
        public int slotLabelOffsetX = 0;
        public int slotLabelOffsetY = -12;
        public ResourceLocation centralTexture = ResourceLocation.fromNamespaceAndPath("inventory_reimagined", "textures/gui/radial_center.png");
        public ResourceLocation segmentBaseTexture = ResourceLocation.fromNamespaceAndPath("inventory_reimagined", "textures/gui/radial_segment_base.png");
        public ResourceLocation segmentHoverTexture = ResourceLocation.fromNamespaceAndPath("inventory_reimagined", "textures/gui/radial_segment_hover.png");

        public static Settings defaults() {
            return new Settings();
        }
    }
}
