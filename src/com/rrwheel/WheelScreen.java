package com.rrwheel;

import com.rrwheel.mixin.RadialOverlayInvoker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Two sliders with a live preview of the wheel. */
public final class WheelScreen extends Screen {
    private final Screen parent;

    public WheelScreen(Screen parent) {
        super(Component.translatable("rrwheel.title"));
        this.parent = parent;
    }

    private static final int PANEL = 160;

    @Override
    protected void init() {
        // A narrow panel on the left, so the wheel stays where it appears in game.
        int w = PANEL - 16, y = height / 2 - 48;
        addRenderableWidget(new Slider(8, y, w, "rrwheel.scale", WheelConfig.SCALE,
                WheelConfig.SCALE_MIN, WheelConfig.SCALE_MAX));
        addRenderableWidget(new Slider(8, y + 24, w, "rrwheel.ring", WheelConfig.RING,
                WheelConfig.RING_MIN, WheelConfig.RING_MAX));
        addRenderableWidget(Button.builder(Component.translatable("rrwheel.reset"), button -> {
            WheelConfig.SCALE.set(100);
            WheelConfig.RING.set(0);
            rebuildWidgets();
        }).bounds(8, y + 52, w, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(8, y + 76, w, 20).build());
    }

    /** No blur: the world and the wheel must stay sharp while the sliders move. */
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, width, height, 0x28000000, 0x40000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        drawWheel(graphics);
        // Above the wheel's icons and labels, should a very large wheel reach the panel.
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        graphics.fill(4, height / 2 - 66, PANEL - 4, height / 2 + 52, 0xC0101018);
        graphics.drawCenteredString(font, Component.translatable("rrwheel.heading"), PANEL / 2, height / 2 - 60, 0xFFFFFF);
        for (var widget : renderables) widget.render(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    private void drawWheel(GuiGraphics graphics) {
        if (minecraft.player == null) {
            graphics.drawCenteredString(font, Component.translatable("rrwheel.need_world"), (width + PANEL) / 2, height / 2, 0xC0C0C0);
            return;
        }
        // The same placement as the mod's own RadialOverlay.render.
        float base = Math.max(0.5f, Math.min(1f, (height - 43) / 190f));
        int top = Math.max(2, Math.min(Math.round((height - 164f * base) / 2f), height - 41 - Math.round(190f * base)));
        int x = width / 2;
        int y = top + Math.round(82f * base);
        float scale = base * WheelConfig.fittedScale(width, height);
        graphics.pose().pushPose();
        graphics.pose().translate(x, WheelConfig.centreY(y, width, height), 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.pose().translate(-x, -y, 0);
        RadialOverlayInvoker.rrwheel$renderMaterials(graphics, minecraft, sample(), x, y);
        graphics.pose().popPose();
    }

    /** A bottomless pouch: every powder is lit up, whatever the player carries. */
    private static ItemStack sample() {
        return new ItemStack(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("runeandreagent", "bottomless_reagent_pouch")));
    }

    @Override
    public void onClose() {
        WheelConfig.SPEC.save();
        minecraft.setScreen(parent);
    }

    private static final class Slider extends AbstractSliderButton {
        private final String key;
        private final ModConfigSpec.IntValue setting;
        private final int min, max;

        Slider(int x, int y, int width, String key, ModConfigSpec.IntValue setting, int min, int max) {
            super(x, y, width, 20, Component.empty(), (setting.get() - min) / (double) (max - min));
            this.key = key;
            this.setting = setting;
            this.min = min;
            this.max = max;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(key, setting.get()));
        }

        @Override
        protected void applyValue() {
            setting.set(min + (int) Math.round(value * (max - min)));
        }
    }
}
