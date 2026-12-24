package com.drmangotea.tfmg.base.dyes;

import com.drmangotea.tfmg.base.annotation.NothingNullByDefault;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;

import javax.annotation.Nullable;
import java.util.Optional;

// This only exists because you cant have Property<Optional<DyeColor>>
@NothingNullByDefault
public record OptionalDye (@Nullable DyeColor color) implements Comparable<OptionalDye>, StringRepresentable {
	
	public boolean isEmpty() {
		return color == null;
	}
	
	public Optional<DyeColor> asOptional() {
		return Optional.ofNullable(color);
	}
	
	@Override
	public String getSerializedName() {
		return asOptional().map(DyeColor::getSerializedName).orElse("empty");
	}
	
	@Override
	public int compareTo(OptionalDye o) {
		return 0;
	}
	
}