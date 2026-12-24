/*
 * Copyright (c) 2026 DrMangoTea
 *
 * Code is licensed under the MIT NON-AI License. Assets under src/main/resources/assets/ are All Rights Reserved.
 * Full license: https://metallurgists.dev/about-us/licence
 */

package com.drmangotea.tfmg.content.electricity.content.power_transmission.cables;

import com.drmangotea.tfmg.base.TFMGShapes;
import com.drmangotea.tfmg.base.annotation.NothingNullByDefault;
import com.drmangotea.tfmg.base.dyes.OptionalDye;
import com.drmangotea.tfmg.content.decoration.concrete.ConcreteloggedBlock;
import com.drmangotea.tfmg.content.electricity.IElectric;
import com.drmangotea.tfmg.registry.TFMGBlockEntities;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Objects;

@NothingNullByDefault
public class DiagonalCableBlock extends Block implements ConcreteloggedBlock, IWrenchable, IBE<DiagonalCableBlockEntity> {
	public static final MapCodec<DiagonalCableBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		propertiesCodec(),
		Codec.BOOL.fieldOf("concrete_encased").forGetter(p -> p.concreteEncased)
	).apply(i, DiagonalCableBlock::new));
	
	public final boolean concreteEncased;

	public static final DirectionProperty FACING_PRIMARY = DirectionProperty.create("facing_primary");
	public static final DirectionProperty FACING_SECONDARY = DirectionProperty.create("facing_secondary");
	
	public DiagonalCableBlock(Properties properties, boolean concreteEncased) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(CONCRETELOGGED, Boolean.FALSE)
			.setValue(CONCRETE_COLOR, new OptionalDye(null))
			.setValue(FACING_PRIMARY, Direction.NORTH)
			.setValue(FACING_SECONDARY, Direction.DOWN));
		this.concreteEncased = concreteEncased;
	}

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONCRETELOGGED, CONCRETE_COLOR, FACING_PRIMARY, FACING_SECONDARY);
	}
	
	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource) {
		if (state.is(TFMGBlocks.DIAGONAL_CABLE_BLOCK.get()))
			tickDrying(level, state, TFMGBlocks.CONCRETE_ENCASED_DIAGONAL_CABLE_BLOCK.getDefaultState()
				.setValue(FACING_PRIMARY, state.getValue(FACING_PRIMARY))
				.setValue(FACING_SECONDARY, state.getValue(FACING_SECONDARY))
				.setValue(CONCRETELOGGED, false)
				.setValue(CONCRETE_COLOR, state.getValue(CONCRETE_COLOR)), pos, randomSource);
	}
	
	@Override
	public void tickDrying(Level level, BlockState state, BlockState newState, BlockPos pos, RandomSource random) {
		if (!state.getValue(CONCRETELOGGED)) return;
		
		if(random.nextInt(7) == 2) {
			level.setBlock(pos, newState, 3);
			withBlockEntityDo(level, pos, IElectric::onPlace);
		}
	}
	
	@Override
	public boolean isRandomlyTicking(BlockState p_49921_) {
		return true;
	}

	@Override
	public FluidState getFluidState(BlockState blockState) {
		return fluidState(blockState);
	}

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
		withBlockEntityDo(level, pos, IElectric::onPlace);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
        super.onRemove(state,level,pos,newState,isMoving);
    }

	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (concreteEncased) return super.getShape(state, world, pos, context);
		
		Direction primary = state.getValue(FACING_PRIMARY);
		Direction secondary = state.getValue(FACING_SECONDARY);
		
		// Determine which axis is vertical (if any)
		boolean primaryIsVertical = primary.getAxis() == Direction.Axis.Y;
		boolean secondaryIsVertical = secondary.getAxis() == Direction.Axis.Y;
		
		if (primaryIsVertical || secondaryIsVertical) {
			// Vertical cable case (UP/DOWN + horizontal)
			Direction vertical = primaryIsVertical ? primary : secondary;
			Direction horizontal = primaryIsVertical ? secondary : primary;
			
			return vertical == Direction.UP
				? TFMGShapes.DIAGONAL_CABLE_BLOCK_UP.get(horizontal)
				: TFMGShapes.DIAGONAL_CABLE_BLOCK_DOWN.get(horizontal);
		} else {
			// Horizontal cable case (two horizontal directions)
			Direction shapeDirection = isClockwisePair(primary, secondary) ? primary : secondary;
			return TFMGShapes.DIAGONAL_CABLE_BLOCK_HORIZONTAL.get(shapeDirection);
		}
	}

	private boolean isClockwisePair(Direction a, Direction b) {
		// Check if the pair follows the clockwise NE, ES, SW, WN sequence
		return (a == Direction.NORTH && b == Direction.EAST) ||
			(a == Direction.EAST && b == Direction.SOUTH) ||
			(a == Direction.SOUTH && b == Direction.WEST) ||
			(a == Direction.WEST && b == Direction.NORTH);
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		if (concreteEncased) return InteractionResult.PASS;
		
		InteractionResult result = IWrenchable.super.onWrenched(state, context);
		if (!result.consumesAction()) {
			return result;
		}
		
		Direction clickedFace = context.getClickedFace();
		Direction primary = state.getValue(FACING_PRIMARY);
		Direction secondary = state.getValue(FACING_SECONDARY);
		
		BlockState newState = calculateRotatedState(state, clickedFace, primary, secondary);
		
		context.getLevel().setBlock(context.getClickedPos(), newState, Block.UPDATE_ALL);
		IWrenchable.playRotateSound(context.getLevel(), context.getClickedPos());
		
		return result;
	}
	
	private BlockState calculateRotatedState(
		BlockState currentState, Direction clickedFace, Direction primary, Direction secondary
	) {
		// Flip primary if clicking it
		if (clickedFace == primary) {
			return currentState.setValue(FACING_PRIMARY, clickedFace.getOpposite());
		}
		
		// Flip secondary if clicking it
		if (clickedFace == secondary) {
			return currentState.setValue(FACING_SECONDARY, clickedFace.getOpposite());
		}
		
		// Rotate secondary around primary axis
		if (clickedFace == primary.getOpposite()) {
			return currentState.setValue(FACING_SECONDARY, rotateAroundAxis(secondary, primary.getAxis()));
		}
		
		// Rotate primary around secondary axis
		if (clickedFace == secondary.getOpposite()) {
			return currentState.setValue(FACING_PRIMARY, rotateAroundAxis(primary, secondary.getAxis()));
		}
		
		// Rotate both around clicked axis
		return currentState
			.setValue(FACING_PRIMARY, rotateAroundAxis(primary, clickedFace.getAxis()))
			.setValue(FACING_SECONDARY, rotateAroundAxis(secondary, clickedFace.getAxis()));
	}
	
	private Direction rotateAroundAxis(Direction direction, Direction.Axis axis) {
		// Skip rotation if already aligned with the axis
		if (direction.getAxis() == axis) {
			return direction;
		}
		return direction.getClockWise(axis);
	}

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (concreteEncased) updateConcrete(level, state, pos);
		
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = Objects.requireNonNull(context.getPlayer()).getDirection();
        Direction clickedFace = context.getClickedFace();

		Direction primary, secondary;
		if (context.getPlayer() != null) {
			if (clickedFace.getAxis() == Direction.Axis.Y) {
				primary = clickedFace.getOpposite();
				secondary = facing;
			} else {
				primary = facing;
				secondary = facing.getClockWise(Direction.Axis.Y);
			}
		} else {
			primary = Direction.UP;
			secondary = facing;
		}
		
		BlockState state = defaultBlockState()
			.setValue(FACING_PRIMARY, primary)
			.setValue(FACING_SECONDARY, secondary);
		
		return concreteEncased ? state : withConcrete(state, context);
	}
	
	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		return concreteEncased ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : onClicked(level, pos, state, player, hand);
	}

    @Override
    public Class<DiagonalCableBlockEntity> getBlockEntityClass() {
        return DiagonalCableBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DiagonalCableBlockEntity> getBlockEntityType() {
       return TFMGBlockEntities.DIAGONAL_CABLE_BLOCK.get();
    }
}