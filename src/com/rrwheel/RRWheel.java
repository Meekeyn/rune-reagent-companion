package com.rrwheel;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "rrcompanion", dist = Dist.CLIENT)
public final class RRWheel {
    public RRWheel(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, WheelConfig.SPEC, "rrwheel-client.toml"); // same file as before the merge
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new WheelScreen(parent));
        KeyMapping open = new KeyMapping("key.rrwheel.open", InputConstants.KEY_O, "key.categories.rrwheel");
        bus.addListener((RegisterKeyMappingsEvent event) -> event.register(open));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            Minecraft mc = Minecraft.getInstance();
            while (open.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new WheelScreen(null));
            }
        });
    }
}
