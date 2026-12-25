package com.drmangotea.tfmg.content.decoration.concrete;

import com.drmangotea.tfmg.base.annotation.NothingNullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

@NothingNullByDefault
public interface ReinforcedBlock extends IBlockExtension {
	BlockState withoutConcrete(BlockState state);

    @Override
    default void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        // TODO: When the explosion is sufficiently powerful, destroy the rebar too.
        // A nuke probably shouldn't leave behind rebar floating above a crater.
        BlockState newState;
		if (explosion.radius() > 5) { //charged creepers have a radius of 6
			//TODO: make configurable
			//TODO: make less binary? maybe distract distance from the radius
			newState = Blocks.AIR.defaultBlockState();
		} else {
			newState = withoutConcrete(state);
		}
        level.setBlock(pos, newState, Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
    }
}
