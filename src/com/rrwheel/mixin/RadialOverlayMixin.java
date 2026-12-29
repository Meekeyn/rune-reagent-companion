package com.rrwheel.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.rrwheel.WheelConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The wheel is a 164 px texture: a middle of radius 42, a gold rim to 45, the powder band to 74 and a frame to 81.
 * The ring offset widens the powder band itself, so it always fills the space between the rim and the frame.
 */
@Mixin(targets = "com.runeandreagent.client.pouch.RadialOverlay", remap = false)
public abstract class RadialOverlayMixin {
    @Shadow private static DynamicTexture wheel;
    @Shadow private static int[] paintedFills;

    @Unique private static int rrwheel$paintedRing;

    @Inject(method = "wheel", at = @At("HEAD"))
    private static void rrwheel$resize(CallbackInfo info) {
        if (rrwheel$paintedRing != WheelConfig.ring()) {
            rrwheel$paintedRing = WheelConfig.ring();
            wheel = null; // registering the new texture closes the old one
            paintedFills = null;
        }
    }

    @ModifyConstant(method = {"wheel", "paint"}, constant = @Constant(intValue = 164))
    private static int rrwheel$size(int size) {
        return size + 2 * WheelConfig.ring();
    }

    @ModifyConstant(method = "wheel", constant = @Constant(intValue = 82))
    private static int rrwheel$half(int half) {
        return half + WheelConfig.ring();
    }

    @ModifyConstant(method = "paint", constant = @Constant(doubleValue = 82.0))
    private static double rrwheel$centre(double half) {
        return half + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 74.0))
    private static double rrwheel$out74(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 75.0))
    private static double rrwheel$out75(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 77.0))
    private static double rrwheel$out77(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 78.0))
    private static double rrwheel$out78(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 79.0))
    private static double rrwheel$out79(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 80.0))
    private static double rrwheel$out80(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 81.0))
    private static double rrwheel$out81(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = "pixel", constant = @Constant(doubleValue = 29.0))
    private static double rrwheel$out29(double radius) {
        return radius + WheelConfig.ring();
    }

    @ModifyConstant(method = {"renderMaterials", "renderImprints"}, constant = @Constant(doubleValue = 60.0))
    private static double rrwheel$icons(double radius) {
        return radius + WheelConfig.ring() / 2.0; // icons keep their size and sit mid-band
    }

    @ModifyConstant(method = "renderImprints", constant = @Constant(intValue = 82))
    private static int rrwheel$below(int half) {
        return half + WheelConfig.ring(); // the strip under the wheel moves down with its edge
    }

    @ModifyArg(method = "render", index = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 0))
    private static float rrwheel$keepOnScreen(float y) {
        var window = Minecraft.getInstance().getWindow();
        return WheelConfig.centreY(y, window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    @ModifyArg(method = "render", index = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private static float rrwheel$scaleX(float scale) {
        return rrwheel$scaled(scale);
    }

    @ModifyArg(method = "render", index = 1,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private static float rrwheel$scaleY(float scale) {
        return rrwheel$scaled(scale);
    }

    @Unique
    private static float rrwheel$scaled(float scale) {
        var window = Minecraft.getInstance().getWindow();
        return scale * WheelConfig.fittedScale(window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }
}
