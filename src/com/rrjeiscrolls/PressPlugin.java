package com.rrjeiscrolls;

import com.runeandreagent.spell.Composition;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shows every Rune & Reagent spell scroll in JEI as a Scroll Press recipe. */
@JeiPlugin
public final class PressPlugin implements IModPlugin {
    record Print(ResourceLocation id, Composition spell, List<ItemStack> inputs, ItemStack scroll) {}

    private static final RecipeType<Print> TYPE = RecipeType.create("rrjeiscrolls", "scroll_press", Print.class);

    private static ResourceLocation rr(String path) {
        return ResourceLocation.fromNamespaceAndPath("runeandreagent", path);
    }

    private static Item item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.get(id);
    }

    private static ItemStack scroll(ResourceLocation spell) {
        ItemStack stack = new ItemStack(item(rr("spell_scroll")));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString("spell", spell.toString()));
        return stack;
    }

    private static List<Print> prints() {
        var level = Minecraft.getInstance().level;
        if (level == null) return List.of();
        var registry = level.registryAccess().registryOrThrow(Composition.REGISTRY_KEY);
        List<Print> out = new ArrayList<>();
        for (var entry : registry.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            Map<ResourceLocation, Integer> powders = new LinkedHashMap<>();
            for (ResourceLocation layer : entry.getValue().canonicalLayers()) powders.merge(layer, 1, Integer::sum);
            List<ItemStack> inputs = new ArrayList<>();
            inputs.add(new ItemStack(Items.PAPER));
            inputs.add(new ItemStack(Items.LAPIS_LAZULI));
            powders.forEach((material, count) -> inputs.add(new ItemStack(
                    item(ResourceLocation.fromNamespaceAndPath(material.getNamespace(), material.getPath() + "_powder")), count)));
            out.add(new Print(id, entry.getValue(), inputs, scroll(id)));
        }
        out.sort(Comparator.comparing(p -> p.id().toString()));
        return out;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("rrjeiscrolls", "jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, item(rr("spell_scroll")), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                CustomData data = stack.get(DataComponents.CUSTOM_DATA);
                return data == null ? null : data.copyTag().getString("spell");
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                Object data = getSubtypeData(stack, context);
                return data == null ? "" : data.toString();
            }
        });
    }

    @Override
    public void registerExtraIngredients(IExtraIngredientRegistration registration) {
        registration.addExtraItemStacks(prints().stream().map(Print::scroll).toList());
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(TYPE, prints());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(item(rr("research_table")), TYPE);
    }

    private static final class Category implements IRecipeCategory<Print> {
        private final IDrawable icon;
        private final IDrawable slot;
        private final IDrawable arrow;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(new ItemStack(item(rr("research_table"))));
            slot = gui.getSlotDrawable();
            arrow = gui.getRecipeArrow();
        }

        @Override public RecipeType<Print> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.translatable("rrjeiscrolls.scroll_press"); }
        @Override public IDrawable getIcon() { return icon; }
        @Override public int getWidth() { return 170; }
        @Override public int getHeight() { return 170; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Print recipe, IFocusGroup focuses) {
            // Ingredients in two rows of six, then the press, then the scroll it prints.
            for (int i = 0; i < recipe.inputs().size(); i++) {
                builder.addInputSlot(1 + (i % 6) * 18, 1 + (i / 6) * 18)
                        .setBackground(slot, -1, -1)
                        .addItemStack(recipe.inputs().get(i));
            }
            builder.addSlot(RecipeIngredientRole.CATALYST, 118, 2)
                    .addItemStack(new ItemStack(item(rr("research_table"))));
            builder.addOutputSlot(153, 10).setBackground(slot, -1, -1).addItemStack(recipe.scroll());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, Print recipe, IFocusGroup focuses) {
            builder.addScrollBoxWidget(170, 130, 0, 40).setContents(ScrollInfo.of(recipe.id(), recipe.spell()));
        }

        @Override
        public void draw(Print recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView view,
                         net.minecraft.client.gui.GuiGraphics graphics, double mouseX, double mouseY) {
            arrow.draw(graphics, 114, 20);
        }
    }
}
