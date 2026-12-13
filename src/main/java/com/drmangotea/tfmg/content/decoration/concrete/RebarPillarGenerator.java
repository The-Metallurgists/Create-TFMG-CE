package com.drmangotea.tfmg.content.decoration.concrete;

import com.simibubi.create.foundation.data.AssetLookup;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class RebarPillarGenerator {
	
	public static <T extends Block & ConcreteloggedBlock> void generate (
		DataGenContext<Block, T> c,
		RegistrateBlockstateProvider p
	) {
		ModelFile file = AssetLookup.partialBaseModel(c, p);
		p.getVariantBuilder(c.get())
			.forAllStatesExcept(state -> {
				Direction dir = state.getValue(BlockStateProperties.FACING);
				return ConfiguredModel.builder()
					.modelFile(file)
					.rotationX(dir == Direction.DOWN ? 180 : dir.getAxis().isHorizontal() ? 90 : 0)
					.rotationY(dir.getAxis().isVertical() ? 0 : (((int) dir.toYRot()) + 180) % 360)
					.build();
			}, ConcreteloggedBlock.CONCRETELOGGED, ConcreteloggedBlock.CONCRETE_COLOR);
	}
	
}
