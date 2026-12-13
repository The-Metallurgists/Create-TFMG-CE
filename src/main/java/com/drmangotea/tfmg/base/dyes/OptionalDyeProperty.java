package com.drmangotea.tfmg.base.dyes;

import com.drmangotea.tfmg.base.annotation.NothingNullByDefault;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.*;

@NothingNullByDefault
public class OptionalDyeProperty extends Property<OptionalDye> {
	
	Map<String, OptionalDye> values;
	
	public OptionalDyeProperty(String name) {
		super(name, OptionalDye.class);
		values = new HashMap<>();
		values.put("empty", new OptionalDye(null));
		for (DyeColor color : DyeColor.values()) {
			var dye = new OptionalDye(color);
			values.put(dye.getSerializedName(), dye);
		}
	}
	
	@Override
	public Collection<OptionalDye> getPossibleValues() {
		return values.values();
	}
	
	@Override
	public String getName(OptionalDye value) {
		return value.getSerializedName();
	}
	
	@Override
	public Optional<OptionalDye> getValue(String value) {
		return Optional.ofNullable(values.get(value));
	}
	
}