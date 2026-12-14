/*
 * Copyright (c) 2026 Metallurgists of Create
 *
 * Code is licensed under the MIT NON-AI License. Assets under src/main/resources/assets/ are All Rights Reserved.
 * Full license: https://metallurgists.dev/about-us/licence
 */

package com.drmangotea.tfmg.integration.jei.category;

import com.drmangotea.tfmg.base.lang.TFMGLang;
import com.drmangotea.tfmg.recipes.HotBlastRecipe;
import com.drmangotea.tfmg.registry.TFMGGuiTextures;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
public class HotBlastCategory extends CreateRecipeCategory<HotBlastRecipe> {
    public HotBlastCategory(Info<HotBlastRecipe> info) {
        super(info);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, HotBlastRecipe recipe, IFocusGroup focuses) {
        addFluidSlot(builder, 18, 52, recipe.getFluidIngredients().get(0));
        addFluidSlot(builder, 18, 74, recipe.getFluidIngredients().get(1));

        addFluidSlot(builder, 105, 51, recipe.getFluidResults().get(0));
        addFluidSlot(builder, 105, 75, recipe.getFluidResults().get(1));
    }

    @Override
    public void draw(HotBlastRecipe recipe, IRecipeSlotsView iRecipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        TFMGGuiTextures.BLAST_STOVE.render(graphics, 10, 0);
        AllGuiTextures.JEI_ARROW.render(graphics, 56, 55);
        AllGuiTextures.JEI_ARROW.render(graphics, 56, 78);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<HotBlastRecipe> recipe, IFocusGroup focuses) {
        builder.addTooltipArea(56, 55, 42, 33)
                .setTooltip(List.of(
                        TFMGLang.translate("goggles.blast_furnace.modifier", StringUtil.formatTickDuration(recipe.value().getProcessingDuration(), Minecraft.getInstance().level.tickRateManager().tickrate())).component(),
                        TFMGLang.translate("recipe.at_size", 1).component()));
    }
}
