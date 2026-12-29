package com.rrwheel.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the settings screen draw the mod's own wheel, so the preview is exactly what you get in game. */
@Mixin(targets = "com.runeandreagent.client.pouch.RadialOverlay", remap = false)
public interface RadialOverlayInvoker {
    @Invoker("renderMaterials")
    static void rrwheel$renderMaterials(GuiGraphics graphics, Minecraft minecraft, ItemStack pouch, int x, int y) {
        throw new AssertionError();
    }
}
