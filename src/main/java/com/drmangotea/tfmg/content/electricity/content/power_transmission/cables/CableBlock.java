package com.drmangotea.tfmg.content.electricity.content.power_transmission.cables;

import com.drmangotea.tfmg.base.TFMGShapes;
import com.drmangotea.tfmg.base.annotation.NothingNullByDefault;
import com.drmangotea.tfmg.base.dyes.OptionalDye;
import com.drmangotea.tfmg.content.decoration.concrete.ConcreteloggedBlock;
import com.drmangotea.tfmg.content.electricity.IElectric;
import com.drmangotea.tfmg.registry.TFMGBlockEntities;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.placement.PoleHelper;
import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.placement.PlacementHelpers;
import net.createmod.catnip.placement.PlacementOffset;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Predicate;

@NothingNullByDefault
public class CableBlock extends RotatedPillarBlock implements IBE<CableBlockEntity>, ConcreteloggedBlock {
	public static final int placementHelperId = PlacementHelpers.register(new PlacementHelper());
	
	public final boolean concreteEncased;
	
    public CableBlock(Properties properties, boolean concreteEncased) {
        super(properties);
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(AXIS, Direction.Axis.Y)
			.setValue(CONCRETELOGGED, false)
			.setValue(CONCRETE_COLOR, new OptionalDye(null)));
		this.concreteEncased = concreteEncased;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
		withBlockEntityDo(level, pos, IElectric::onPlace);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, level, pos, newState);
        super.onRemove(state,level,pos,newState,isMoving);
    }
	
	@Override
	public FluidState getFluidState(BlockState p_60577_) {
		return fluidState(p_60577_);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CONCRETELOGGED, CONCRETE_COLOR);
		super.createBlockStateDefinition(builder);
	}
	
	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource) {
		if (state.is(TFMGBlocks.CABLE.get()))
			tickDrying(level, state, TFMGBlocks.CONCRETE_ENCASED_CABLE.getDefaultState()
				.setValue(AXIS, state.getValue(AXIS))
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
	public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel,
	                              BlockPos pCurrentPos, BlockPos pFacingPos) {
		if(!concreteEncased)
			updateConcrete(pLevel, pState, pCurrentPos);
		return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
	}
	
	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		return concreteEncased ? super.getShape(pState, pLevel, pPos, pContext) : TFMGShapes.CABLE_TUBE.get(pState.getValue(AXIS));
	}
	
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
		
		return concreteEncased ? state : withConcrete(state, context);
	}
	
	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		ItemStack itemInHand = player.getItemInHand(hand);
		
		IPlacementHelper helper = PlacementHelpers.get(placementHelperId);
		if (
			itemInHand.getItem() instanceof BlockItem bi &&
			bi.getBlock() instanceof CableBlock cb &&
			state.is(cb)
		) {
			return helper.getOffset(player, level, state, pos, hitResult)
				.placeInWorld(level, bi, player, hand, hitResult);
		}
		
		return concreteEncased ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : onClicked(level, pos, state, player, hand);
	}

	@Override
    public Class<CableBlockEntity> getBlockEntityClass() {
        return CableBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CableBlockEntity> getBlockEntityType() {
        return TFMGBlockEntities.CABLE.get();
    }
	
	private static class PlacementHelper extends PoleHelper<Direction.Axis> {
		private PlacementHelper() {
			super(
				state -> state.getBlock() instanceof CableBlock,
				state -> state.getValue(AXIS),
				AXIS
			);
		}
		
		@Override
		public Predicate<ItemStack> getItemPredicate() {
			return i -> i.getItem() instanceof BlockItem bi && bi.getBlock() instanceof CableBlock;
		}
		
		@Override
		public PlacementOffset getOffset(
			Player player, Level world, BlockState state, BlockPos pos, BlockHitResult ray
		) {
			PlacementOffset offset = super.getOffset(player, world, state, pos, ray);
			
			/*if (offset.isSuccessful())
				offset.withTransform(offset.getTransform()
					.andThen(s -> state.setValue(AXIS, state.getValue(AXIS))));*/
			return offset;
		}
	}
}
