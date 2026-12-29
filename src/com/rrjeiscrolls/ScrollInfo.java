package com.rrjeiscrolls;

import com.runeandreagent.spell.Composition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** The text shown under a scroll's recipe: what the spell does, its numbers and how to use it. */
final class ScrollInfo {
    private ScrollInfo() {}

    static List<FormattedText> of(ResourceLocation id, Composition spell) {
        List<FormattedText> out = new ArrayList<>();
        String key = "spell." + id.getNamespace() + "." + id.getPath();
        out.add(Component.translatable("item.runeandreagent.spell_scroll.of", Component.translatable(key))
                .withStyle(ChatFormatting.BOLD));
        var params = spell.spell();
        String circle = !spell.anchorable() ? "hand" : params.requiresAnchor() ? "anchored" : "any";
        out.add(dim(Component.translatable("rrjeiscrolls.tier", spell.canonicalLayers().size(),
                Component.translatable("rrjeiscrolls.circle." + circle))));

        out.add(heading("rrjeiscrolls.what"));
        out.add(Component.translatable(key + ".description"));

        out.add(heading("rrjeiscrolls.stats"));
        for (Component line : params.describe()) out.add(Component.literal("• ").append(line));
        spell.invocation().ifPresent(stone -> out.add(Component.literal("• ")
                .append(Component.translatable("rrjeiscrolls.cooldown", seconds(stone.cooldown())))));

        out.add(heading("rrjeiscrolls.use"));
        out.add(Component.translatable("scroll.runeandreagent.use"));

        out.add(heading("rrjeiscrolls.print"));
        for (int i = 1; i <= 3; i++) out.add(Component.translatable("grimoire.runeandreagent.discovery.press." + i));
        return out;
    }

    private static String seconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : Double.toString(ticks / 20.0);
    }

    private static MutableComponent heading(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD);
    }

    private static MutableComponent dim(MutableComponent text) {
        return text.withStyle(ChatFormatting.DARK_GRAY);
    }
}
