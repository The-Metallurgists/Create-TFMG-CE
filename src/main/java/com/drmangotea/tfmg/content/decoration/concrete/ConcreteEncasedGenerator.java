package com.drmangotea.tfmg.content.decoration.concrete;

import com.drmangotea.tfmg.base.dyes.OptionalDye;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;

import java.util.HashSet;
import java.util.Set;

import static com.drmangotea.tfmg.content.decoration.concrete.ConcreteloggedBlock.CONCRETE_COLOR;

public class ConcreteEncasedGenerator {
	
	public static <T extends Block & ConcreteloggedBlock> void generate (
		DataGenContext<Block, T> c,
		RegistrateBlockstateProvider p
	) {
		var variant = p.getVariantBuilder(c.get());
		Set<VariantBlockStateBuilder.PartialBlockstate> seen = new HashSet<>();
		for (OptionalDye dye : CONCRETE_COLOR.getPossibleValues()) {
			VariantBlockStateBuilder.PartialBlockstate partialState = variant.partialState()
				.with(CONCRETE_COLOR, dye);
			if (seen.add(partialState)) {
				variant.setModels(partialState, new ConfiguredModel(p.cubeAll(
					dye.asOptional().map(TFMGBlocks.COLORED_CONCRETE::get)
						.orElse(TFMGBlocks.CONCRETE).get().get()
				)));
			}
		}
	}
	
}