/*
 * Copyright (c) 2026 DrMangoTea
 *
 * Code is licensed under the MIT NON-AI License. Assets under src/main/resources/assets/ are All Rights Reserved.
 * Full license: https://metallurgists.dev/about-us/licence
 */

package com.drmangotea.tfmg.content.decoration.concrete;

import com.drmangotea.tfmg.base.MaterialSet;
import com.drmangotea.tfmg.base.dyes.OptionalDye;
import com.drmangotea.tfmg.base.dyes.OptionalDyeProperty;
import com.drmangotea.tfmg.base.fluid.ConcreteFluid;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.drmangotea.tfmg.registry.TFMGFluids;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.*;

public interface ConcreteloggedBlock {
    BooleanProperty CONCRETELOGGED = BooleanProperty.create("concretelogged");
	OptionalDyeProperty CONCRETE_COLOR = new OptionalDyeProperty("concrete_color");
	
	static FluidEntry<?> getFluid(OptionalDye dye) {
		return dye.asOptional().map(TFMGFluids.COLOURED_CONCRETE::get)
			.orElse(TFMGFluids.LIQUID_CONCRETE);
	}
	
	static MaterialSet getMaterial(OptionalDye dye) {
		return dye.asOptional().map(TFMGBlocks.COLORED_CONCRETE::get)
			.orElse(TFMGBlocks.CONCRETE);
	}
	
	static MaterialSet getRebarMaterial(OptionalDye dye) {
		return dye.asOptional().map(TFMGBlocks.COLORED_REBAR_CONCRETE::get)
			.orElse(TFMGBlocks.REBAR_CONCRETE);
	}
	
    default FluidState fluidState(BlockState state) {
        return !state.getValue(CONCRETELOGGED) ? Fluids.EMPTY.defaultFluidState() : getFluid(state.getValue(CONCRETE_COLOR)).get().getSource(false);
    }

    default void updateConcrete(LevelAccessor level, BlockState state, BlockPos pos) {
		if (!state.getValue(CONCRETELOGGED)) return;
		Fluid fluid = getFluid(state.getValue(CONCRETE_COLOR)).get();
		
		level.scheduleTick(pos, fluid, fluid.getTickDelay(level));
    }
	
    default ItemInteractionResult onClicked(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if(state.getValue(CONCRETELOGGED)) {
            if(stack.is(Items.BUCKET)) {
                level.setBlock(pos, state.setValue(CONCRETELOGGED, false),3);
                if(!player.isCreative())
					player.setItemInHand(hand, getFluid(state.getValue(CONCRETE_COLOR)).getBucket().orElseThrow().getDefaultInstance());
                player.playSound(SoundEvents.BUCKET_FILL, 1F, 1.0F + player.getRandom().nextFloat() * 0.4F);
                return ItemInteractionResult.SUCCESS;
            }
        } else {
			if (stack.getItem() instanceof BucketItem bucket && bucket.content instanceof ConcreteFluid liquid) {
				level.setBlock(pos, state
					.setValue(CONCRETELOGGED, true)
					.setValue(CONCRETE_COLOR, new OptionalDye(liquid.getDyeColor())), 3);
                if(!player.isCreative())
                    player.setItemInHand(hand, Items.BUCKET.getDefaultInstance());
                player.playSound(SoundEvents.BUCKET_EMPTY, 1F, 1.0F + player.getRandom().nextFloat() * 0.4F);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    default void tickDrying(Level level, BlockState state, BlockState newState, BlockPos pos, RandomSource random) {
        if (!state.getValue(CONCRETELOGGED)) return;

        if(random.nextInt(7) == 2) {
            level.setBlock(pos, newState, 3);
        }
    }

    default BlockState withConcrete(BlockState placementState, BlockPlaceContext ctx) {
        return withConcrete(ctx.getLevel(), placementState, ctx.getClickedPos());
    }

    static BlockState withConcrete(LevelAccessor level, BlockState placementState, BlockPos pos) {
        if (placementState == null)
            return null;
        FluidState ifluidstate = level.getFluidState(pos);
        if (placementState.isAir())
            return ifluidstate.getType() == TFMGFluids.LIQUID_CONCRETE.getSource() ? ifluidstate.createLegacyBlock() : placementState;
		
		if (ifluidstate.getType() instanceof ConcreteFluid f) {
			return placementState
				.setValue(CONCRETELOGGED, true)
				.setValue(CONCRETE_COLOR, new OptionalDye(f.getDyeColor()));
		}
		
        return placementState;
    }
}
