package com.dupernite.duperautowalk.config;

import com.dupernite.duperautowalk.DuperAutoWalk;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class AutoWalkConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int MIN_ICON_SIZE = 8;
    private static final int MAX_ICON_SIZE = 64;
    private static File configFile = new File("config/duperautowalk.json");

    public enum positionEnum {
        TOP_LEFT,
        TOP_RIGHT,
        MIDDLE_LEFT,
        MIDDLE_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT,
        CUSTOM
    }

    public enum feedbackEnum {
        NONE,
        HUD,
        CHAT
    }

    public enum sizeEnum {
        EIGHT(8),
        SIXTEEN(16),
        THIRTY_TWO(32),
        FORTY_EIGHT(48),
        SIXTY_FOUR(64);

        private final int pixels;

        sizeEnum(int pixels) {
            this.pixels = pixels;
        }

        public int pixels() {
            return pixels;
        }
    }

    private static positionEnum position = positionEnum.TOP_LEFT;
    private static feedbackEnum feedback = feedbackEnum.HUD;
    private static boolean hudFeedback = true;
    private static boolean chatFeedback = false;
    private static boolean walkInGui = true;
    private static sizeEnum size = sizeEnum.SIXTEEN;
    private static int iconSize = sizeEnum.SIXTEEN.pixels();
    private static int coords_x = 16;
    private static int coords_y = 16;
    private static double relativeX = 0.0;
    private static double relativeY = 0.0;
    private static boolean hasRelativeCoords = false;

    private AutoWalkConfig() {
    }

    public static void load(Path configDir) {
        configFile = configDir.resolve("duperautowalk.json").toFile();
        if (!configFile.exists()) {
            save();
            return;
        }

        try (FileReader reader = new FileReader(configFile)) {
            Type type = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> config = GSON.fromJson(reader, type);
            if (config == null) {
                save();
                return;
            }

            position = readEnum(config.get("position"), positionEnum.class, positionEnum.TOP_LEFT);
            feedback = readEnum(config.get("feedback"), feedbackEnum.class, feedbackEnum.HUD);
            hudFeedback = switch (feedback) {
                case HUD -> true;
                case CHAT, NONE -> false;
            };
            chatFeedback = feedback == feedbackEnum.CHAT;
            if (config.get("hud_feedback") instanceof Boolean value) {
                hudFeedback = value;
            }
            if (config.get("chat_feedback") instanceof Boolean value) {
                chatFeedback = value;
            }
            if (config.get("walk_in_gui") instanceof Boolean value) {
                walkInGui = value;
            }
            size = readEnum(config.get("size"), sizeEnum.class, sizeEnum.SIXTEEN);
            iconSize = clamp(readInt(config.get("size_pixels"), size.pixels()), MIN_ICON_SIZE, MAX_ICON_SIZE);
            coords_x = readInt(config.get("coords_x"), 16);
            coords_y = readInt(config.get("coords_y"), 16);
            if (config.get("relative_x") instanceof Number relX && config.get("relative_y") instanceof Number relY) {
                relativeX = clampDouble(relX.doubleValue(), 0.0, 1.0);
                relativeY = clampDouble(relY.doubleValue(), 0.0, 1.0);
                hasRelativeCoords = true;
            } else {
                hasRelativeCoords = false;
            }
        } catch (IOException e) {
            DuperAutoWalk.LOGGER.error("Failed to load config {}", configFile.getAbsolutePath(), e);
        }
    }

    public static void save() {
        File parentDir = configFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        Map<String, Object> config = new HashMap<>();
        config.put("position", position.name());
        config.put("feedback", getFeedback().name());
        config.put("hud_feedback", hudFeedback);
        config.put("chat_feedback", chatFeedback);
        config.put("walk_in_gui", walkInGui);
        config.put("size", size.name());
        config.put("size_pixels", iconSize);
        config.put("coords_x", coords_x);
        config.put("coords_y", coords_y);
        if (hasRelativeCoords) {
            config.put("relative_x", relativeX);
            config.put("relative_y", relativeY);
        }

        try (FileWriter writer = new FileWriter(configFile)) {
            GSON.toJson(config, writer);
        } catch (IOException e) {
            DuperAutoWalk.LOGGER.error("Failed to save config {}", configFile.getAbsolutePath(), e);
        }
    }

    public static Screen createScreen(Screen parent) {
        return new AutoWalkConfigScreen(parent);
    }

    public static feedbackEnum getFeedback() {
        if (chatFeedback) {
            return feedbackEnum.CHAT;
        }
        return hudFeedback ? feedbackEnum.HUD : feedbackEnum.NONE;
    }

    public static boolean isHudFeedbackEnabled() {
        return hudFeedback;
    }

    public static boolean isChatFeedbackEnabled() {
        return chatFeedback;
    }

    public static boolean isWalkInGuiEnabled() {
        return walkInGui;
    }

    public static positionEnum getPosition() {
        return position;
    }

    public static sizeEnum getSize() {
        return size;
    }

    public static int getIconSize() {
        return iconSize;
    }

    public static int getCoords_x() {
        return coords_x;
    }

    public static int getCoords_y() {
        return coords_y;
    }

    public static int resolveX(int screenWidth, int size) {
        int maxX = Math.max(0, screenWidth - size);
        int rawX = switch (position) {
            case TOP_LEFT, MIDDLE_LEFT, BOTTOM_LEFT -> 0;
            case TOP_RIGHT, MIDDLE_RIGHT, BOTTOM_RIGHT -> screenWidth - size - 1;
            case CUSTOM -> hasRelativeCoords
                    ? (int) Math.round(relativeX * maxX)
                    : coords_x;
        };
        return clamp(rawX, 0, maxX);
    }

    public static int resolveY(int screenHeight, int size) {
        int maxY = Math.max(0, screenHeight - size);
        int rawY = switch (position) {
            case TOP_LEFT, TOP_RIGHT -> 1;
            case MIDDLE_LEFT, MIDDLE_RIGHT -> screenHeight / 2 - size / 2;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> screenHeight - size - 1;
            case CUSTOM -> hasRelativeCoords
                    ? (int) Math.round(relativeY * maxY)
                    : coords_y;
        };
        return clamp(rawY, 0, maxY);
    }

    private static void setChatFeedback(boolean value) {
        chatFeedback = value;
        feedback = getFeedback();
        save();
    }

    private static void setHudFeedback(boolean value) {
        hudFeedback = value;
        feedback = getFeedback();
        save();
    }

    private static void setWalkInGui(boolean value) {
        walkInGui = value;
        save();
    }

    private static void setPosition(positionEnum value) {
        position = value;
        save();
    }

    private static void setSize(sizeEnum value) {
        size = value;
        iconSize = value.pixels();
        save();
    }

    private static void setIconSize(int value) {
        iconSize = clamp(value, MIN_ICON_SIZE, MAX_ICON_SIZE);
        size = closestSize(iconSize);
        save();
    }

    private static void setCustomCoords(int x, int y, int screenWidth, int screenHeight) {
        int maxX = Math.max(0, screenWidth - iconSize);
        int maxY = Math.max(0, screenHeight - iconSize);
        coords_x = clamp(x, 0, maxX);
        coords_y = clamp(y, 0, maxY);
        relativeX = maxX > 0 ? clampDouble((double) coords_x / maxX, 0.0, 1.0) : 0.0;
        relativeY = maxY > 0 ? clampDouble((double) coords_y / maxY, 0.0, 1.0) : 0.0;
        hasRelativeCoords = true;
        position = positionEnum.CUSTOM;
        save();
    }

    private static void resetHudLayout() {
        position = positionEnum.TOP_LEFT;
        size = sizeEnum.SIXTEEN;
        iconSize = sizeEnum.SIXTEEN.pixels();
        coords_x = 16;
        coords_y = 16;
        relativeX = 0.0;
        relativeY = 0.0;
        hasRelativeCoords = false;
        save();
    }

    private static void openScreen(Minecraft minecraft, Screen screen) {
        if (minecraft == null) {
            return;
        }
        //? if >=26.2 {
        minecraft.gui.setScreen(screen);
        //?} else {
        /*minecraft.setScreen(screen);
        *///?}
    }

    private static <T extends Enum<T>> T readEnum(Object value, Class<T> enumType, T fallback) {
        if (value instanceof String text) {
            try {
                return Enum.valueOf(enumType, text);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return fallback;
    }

    private static int readInt(Object value, int fallback) {
        return value instanceof Number number ? number.intValue() : fallback;
    }

    private static sizeEnum closestSize(int pixels) {
        sizeEnum closest = sizeEnum.SIXTEEN;
        int closestDistance = Math.abs(closest.pixels() - pixels);
        for (sizeEnum value : sizeEnum.values()) {
            int distance = Math.abs(value.pixels() - pixels);
            if (distance < closestDistance) {
                closest = value;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    private static double clampDouble(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    private static <T extends Enum<T>> T next(T current) {
        T[] values = current.getDeclaringClass().getEnumConstants();
        return values[(current.ordinal() + 1) % values.length];
    }

    private static Component toggleLabel(String key, boolean enabled) {
        return Component.translatable(
                key,
                Component.translatable(enabled ? "duperautowalk.toggle.on" : "duperautowalk.toggle.off")
        );
    }

    private static final class AutoWalkConfigScreen extends Screen {
        private final Screen parent;

        private AutoWalkConfigScreen(Screen parent) {
            super(Component.translatable("config.duperautowalk.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int gap = 8;
            int colWidth = Math.min(150, Math.max(100, (this.width - 24 - gap) / 2));
            int leftX = this.width / 2 - colWidth - gap / 2;
            int rightX = this.width / 2 + gap / 2;
            int buttonHeight = 20;
            int startY = Math.max(44, this.height / 2 - 36);

            addRenderableWidget(Button.builder(hudFeedbackText(), button -> {
                setHudFeedback(!hudFeedback);
                button.setMessage(hudFeedbackText());
            }).bounds(leftX, startY, colWidth, buttonHeight).build());

            addRenderableWidget(Button.builder(chatFeedbackText(), button -> {
                setChatFeedback(!chatFeedback);
                button.setMessage(chatFeedbackText());
            }).bounds(rightX, startY, colWidth, buttonHeight).build());

            addRenderableWidget(Button.builder(walkInGuiText(), button -> {
                setWalkInGui(!walkInGui);
                button.setMessage(walkInGuiText());
            }).bounds(leftX, startY + 24, colWidth, buttonHeight).build());

            addRenderableWidget(Button.builder(positionText(), button -> {
                setPosition(next(position));
                button.setMessage(positionText());
            }).bounds(rightX, startY + 24, colWidth, buttonHeight).build());

            addRenderableWidget(Button.builder(sizeText(), button -> {
                setSize(next(size));
                button.setMessage(sizeText());
            }).bounds(leftX, startY + 48, colWidth, buttonHeight).build());

            addRenderableWidget(Button.builder(
                    Component.translatable("screen.duperautowalk.config.edit_hud"),
                    button -> openScreen(this.minecraft, new HudPositionEditorScreen(this))
            ).bounds(rightX, startY + 48, colWidth, buttonHeight).build());

            int doneWidth = Math.min(200, this.width - 24);
            int doneY = Math.max(startY + 78, Math.min(this.height - 28, startY + 92));
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                    .bounds(this.width / 2 - doneWidth / 2, doneY, doneWidth, buttonHeight)
                    .build());
        }

        //? if >=26.4 {
        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics) {
            super.extractRenderState(graphics);
            graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        }
        //?} else {
        /*@Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            super.extractRenderState(graphics, mouseX, mouseY, delta);
            graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        }
        *///?}

        @Override
        public void onClose() {
            openScreen(this.minecraft, parent);
        }

        private static Component hudFeedbackText() {
            return toggleLabel("screen.duperautowalk.config.hud_feedback", hudFeedback);
        }

        private static Component chatFeedbackText() {
            return toggleLabel("screen.duperautowalk.config.chat_feedback", chatFeedback);
        }

        private static Component walkInGuiText() {
            return toggleLabel("screen.duperautowalk.config.walk_in_gui", walkInGui);
        }

        private static Component positionText() {
            return Component.translatable(
                    "screen.duperautowalk.config.position",
                    Component.translatable("duperautowalk.position." + position.name().toLowerCase())
            );
        }

        private static Component sizeText() {
            return Component.translatable("screen.duperautowalk.config.size", iconSize, iconSize);
        }
    }

    private static final class HudPositionEditorScreen extends Screen {
        private static final int HANDLE_SIZE = 8;
        private static final int PREVIEW_MARGIN = 10;
        private static final int SNAP_TOLERANCE = 4;
        private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
                DuperAutoWalk.MOD_ID,
                "textures/gui/autowalk.png"
        );

        private final Screen parent;
        private int previewX;
        private int previewY;
        private boolean dragging;
        private boolean resizing;
        private int dragOffsetX;
        private int dragOffsetY;
        private int resizeStartSize;
        private double resizeStartDistance;

        private Button resetButton;
        private Button doneButton;
        private Button helpButton;

        private HudPositionEditorScreen(Screen parent) {
            super(Component.translatable("screen.duperautowalk.editor.title"));
            this.parent = parent;
            this.previewX = coords_x;
            this.previewY = coords_y;
        }

        @Override
        protected void init() {
            syncPreviewWithPosition();

            int buttonWidth = 76;
            int helpWidth = 20;
            int buttonHeight = 20;
            int gap = 6;
            int totalWidth = buttonWidth * 2 + helpWidth + gap * 2;
            int startX = this.width / 2 - totalWidth / 2;
            int y = this.height - 28;

            resetButton = addRenderableWidget(Button.builder(
                    Component.translatable("screen.duperautowalk.editor.reset"),
                    button -> {
                        resetHudLayout();
                        syncPreviewWithPosition();
                    }
            ).bounds(startX, y, buttonWidth, buttonHeight).build());

            doneButton = addRenderableWidget(Button.builder(
                    Component.translatable("gui.done"),
                    button -> onClose()
            ).bounds(startX + buttonWidth + gap, y, buttonWidth, buttonHeight).build());

            helpButton = addRenderableWidget(Button.builder(
                    Component.literal("?"),
                    button -> {}
            )
                    .bounds(startX + (buttonWidth + gap) * 2, y, helpWidth, buttonHeight)
                    .tooltip(Tooltip.create(Component.translatable("screen.duperautowalk.editor.help")))
                    .build());

            setControlsVisible(!dragging && !resizing);
        }

        //? if >=26.4 {
        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics) {
            super.extractRenderState(graphics);
            int mouseX = (int) this.minecraft.mouseHandler.getScaledXPos(this.minecraft.getWindow());
            int mouseY = (int) this.minecraft.mouseHandler.getScaledYPos(this.minecraft.getWindow());
            extractEditorOverlay(graphics, mouseX, mouseY);
        }
        //?} else {
        /*@Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            super.extractRenderState(graphics, mouseX, mouseY, delta);
            extractEditorOverlay(graphics, mouseX, mouseY);
        }
        *///?}

        private void extractEditorOverlay(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            if (dragging && !Minecraft.getInstance().hasShiftDown()) {
                drawGuides(graphics);
            }
            drawPreview(graphics, mouseX, mouseY);
            drawStatusBanner(graphics);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
            if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && isInsidePreview(event.x(), event.y())) {
                setHudFeedback(!hudFeedback);
                return true;
            }
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && isInsidePreview(event.x(), event.y())) {
                if (isInsideResizeHandle(event.x(), event.y())) {
                    startResize(event.x(), event.y());
                    setControlsVisible(false);
                    return true;
                }
                dragging = true;
                dragOffsetX = (int) event.x() - previewX;
                dragOffsetY = (int) event.y() - previewY;
                setControlsVisible(false);
                return true;
            }
            return super.mouseClicked(event, doubled);
        }

        @Override
        public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
            if (resizing && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                resizePreview(event.x(), event.y());
                return true;
            }
            if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                movePreview((int) event.x() - dragOffsetX, (int) event.y() - dragOffsetY, !event.hasShiftDown());
                return true;
            }
            return super.mouseDragged(event, deltaX, deltaY);
        }

        @Override
        public boolean mouseReleased(MouseButtonEvent event) {
            if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                dragging = false;
                setControlsVisible(true);
                setCustomCoords(previewX, previewY, this.width, this.height);
                return true;
            }
            if (resizing && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                resizing = false;
                setControlsVisible(true);
                setIconSize(iconSize);
                setCustomCoords(previewX, previewY, this.width, this.height);
                return true;
            }
            return super.mouseReleased(event);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            int keyCode = event.key();
            int step = event.hasShiftDown() ? 5 : 1;
            boolean handled = false;
            if (keyCode == InputConstants.KEY_LEFT) {
                movePreview(previewX - step, previewY, false);
                handled = true;
            } else if (keyCode == InputConstants.KEY_RIGHT) {
                movePreview(previewX + step, previewY, false);
                handled = true;
            } else if (keyCode == InputConstants.KEY_UP) {
                movePreview(previewX, previewY - step, false);
                handled = true;
            } else if (keyCode == InputConstants.KEY_DOWN) {
                movePreview(previewX, previewY + step, false);
                handled = true;
            }

            if (handled) {
                setCustomCoords(previewX, previewY, this.width, this.height);
                return true;
            }
            return super.keyPressed(event);
        }

        @Override
        public void onClose() {
            openScreen(this.minecraft, parent);
        }

        private void setControlsVisible(boolean visible) {
            //? if >=26.4 {
            if (resetButton != null) {
                resetButton.setVisible(visible);
            }
            if (doneButton != null) {
                doneButton.setVisible(visible);
            }
            if (helpButton != null) {
                helpButton.setVisible(visible);
            }
            //?} else {
            /*if (resetButton != null) {
                resetButton.visible = visible;
            }
            if (doneButton != null) {
                doneButton.visible = visible;
            }
            if (helpButton != null) {
                helpButton.visible = visible;
            }
            *///?}
        }

        private void drawStatusBanner(GuiGraphicsExtractor graphics) {
            boolean activeEdit = dragging || resizing;
            Component status = Component.translatable("screen.duperautowalk.editor.status", previewX, previewY, iconSize, iconSize);

            int pillWidth = Math.min(this.width - 16, this.font.width(status) + 14);
            int pillHeight = 16;
            int pillX = (this.width - pillWidth) / 2;
            int pillY = previewY < 40
                    ? this.height - (activeEdit ? 26 : 50)
                    : 10;

            graphics.fill(pillX, pillY, pillX + pillWidth, pillY + pillHeight, 0x88000000);
            graphics.centeredText(this.font, status, this.width / 2, pillY + 4, 0xFFFFFFFF);
        }

        private void drawPreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int sizePixels = iconSize;
            int right = previewX + sizePixels;
            int bottom = previewY + sizePixels;
            boolean hovering = isInsidePreview(mouseX, mouseY);
            boolean resizingHover = isInsideResizeHandle(mouseX, mouseY);

            int backgroundColor = hudFeedback ? 0xAA2B2B2B : 0x552B2B2B;
            int borderColor = hudFeedback ? 0xFFFFFFFF : 0x88FFFFFF;
            graphics.fill(previewX, previewY, right, bottom, backgroundColor);
            graphics.fill(previewX, previewY, right, previewY + 1, borderColor);
            graphics.fill(previewX, bottom - 1, right, bottom, borderColor);
            graphics.fill(previewX, previewY, previewX + 1, bottom, borderColor);
            graphics.fill(right - 1, previewY, right, bottom, borderColor);
            //? if >=26.4 {
            graphics.blit(GuiPipeline.TEXTURED, TEXTURE, previewX, previewY, 0.0F, 0.0F, sizePixels, sizePixels, 16, 16, 16, 16, hudFeedback ? 0xFFFFFFFF : 0x75FFFFFF);
            //?} else {
            /*graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, previewX, previewY, 0.0F, 0.0F, sizePixels, sizePixels, 16, 16, 16, 16, hudFeedback ? 0xFFFFFFFF : 0x75FFFFFF);
            *///?}

            if (hovering || dragging || resizing) {
                int handleX = right - HANDLE_SIZE / 2;
                int handleY = bottom - HANDLE_SIZE / 2;
                graphics.fill(handleX, handleY, handleX + HANDLE_SIZE, handleY + HANDLE_SIZE, resizingHover || resizing ? 0xFF40FF40 : 0xC020FF20);
            }
        }

        private void drawGuides(GuiGraphicsExtractor graphics) {
            int centerX = this.width / 2;
            int centerY = this.height / 2;
            int sizePixels = iconSize;
            int previewCenterX = previewX + sizePixels / 2;
            int previewCenterY = previewY + sizePixels / 2;
            int previewRight = previewX + sizePixels;
            int previewBottom = previewY + sizePixels;

            if (Math.abs(previewCenterX - centerX) <= 3) {
                graphics.fill(centerX, 0, centerX + 1, this.height, 0x60FF4080);
            }
            if (Math.abs(previewCenterY - centerY) <= 3) {
                graphics.fill(0, centerY, this.width, centerY + 1, 0x60FF4080);
            }
            if (Math.abs(previewX - PREVIEW_MARGIN) <= SNAP_TOLERANCE) {
                graphics.fill(PREVIEW_MARGIN, 0, PREVIEW_MARGIN + 1, this.height, 0x70FFAA00);
            }
            if (Math.abs(previewRight - (this.width - PREVIEW_MARGIN)) <= SNAP_TOLERANCE) {
                int x = this.width - PREVIEW_MARGIN;
                graphics.fill(x, 0, x + 1, this.height, 0x70FFAA00);
            }
            if (Math.abs(previewY - PREVIEW_MARGIN) <= SNAP_TOLERANCE) {
                graphics.fill(0, PREVIEW_MARGIN, this.width, PREVIEW_MARGIN + 1, 0x70FFAA00);
            }
            if (Math.abs(previewBottom - (this.height - PREVIEW_MARGIN)) <= SNAP_TOLERANCE) {
                int y = this.height - PREVIEW_MARGIN;
                graphics.fill(0, y, this.width, y + 1, 0x70FFAA00);
            }
        }

        private void movePreview(int x, int y, boolean snap) {
            int maxX = Math.max(0, this.width - iconSize);
            int maxY = Math.max(0, this.height - iconSize);
            int nextX = clamp(x, 0, maxX);
            int nextY = clamp(y, 0, maxY);

            if (snap) {
                int centerX = this.width / 2 - iconSize / 2;
                int centerY = this.height / 2 - iconSize / 2;
                int rightX = this.width - PREVIEW_MARGIN - iconSize;
                int bottomY = this.height - PREVIEW_MARGIN - iconSize;
                nextX = snap(nextX, PREVIEW_MARGIN);
                nextX = snap(nextX, centerX);
                nextX = snap(nextX, rightX);
                nextY = snap(nextY, PREVIEW_MARGIN);
                nextY = snap(nextY, centerY);
                nextY = snap(nextY, bottomY);
            }

            previewX = clamp(nextX, 0, maxX);
            previewY = clamp(nextY, 0, maxY);
        }

        private boolean isInsidePreview(double mouseX, double mouseY) {
            int sizePixels = iconSize;
            return mouseX >= previewX && mouseX <= previewX + sizePixels && mouseY >= previewY && mouseY <= previewY + sizePixels;
        }

        private boolean isInsideResizeHandle(double mouseX, double mouseY) {
            int handleX = previewX + iconSize - HANDLE_SIZE / 2;
            int handleY = previewY + iconSize - HANDLE_SIZE / 2;
            return mouseX >= handleX && mouseX <= handleX + HANDLE_SIZE && mouseY >= handleY && mouseY <= handleY + HANDLE_SIZE;
        }

        private void startResize(double mouseX, double mouseY) {
            resizing = true;
            resizeStartSize = iconSize;
            double dx = mouseX - previewX;
            double dy = mouseY - previewY;
            resizeStartDistance = Math.max(1.0, Math.sqrt(dx * dx + dy * dy));
        }

        private void resizePreview(double mouseX, double mouseY) {
            double dx = mouseX - previewX;
            double dy = mouseY - previewY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            int nextSize = clamp((int) Math.round(resizeStartSize * (distance / resizeStartDistance)), MIN_ICON_SIZE, MAX_ICON_SIZE);
            iconSize = nextSize;
            size = closestSize(iconSize);
            movePreview(previewX, previewY, false);
        }

        private void syncPreviewWithPosition() {
            previewX = resolveX(this.width, iconSize);
            previewY = resolveY(this.height, iconSize);
        }

        private static int snap(int value, int target) {
            return Math.abs(value - target) <= SNAP_TOLERANCE ? target : value;
        }
    }
}
