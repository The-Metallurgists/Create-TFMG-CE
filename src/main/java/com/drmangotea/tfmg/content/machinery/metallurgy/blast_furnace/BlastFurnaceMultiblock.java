/*
 * Copyright (c) 2026 Metallurgists of Create
 *
 * Code is licensed under the MIT NON-AI License. Assets under src/main/resources/assets/ are All Rights Reserved.
 * Full license: https://metallurgists.dev/about-us/licence
 */

package com.drmangotea.tfmg.content.machinery.metallurgy.blast_furnace;

import com.drmangotea.tfmg.base.blocks.UpwardsBlockPattern;
import com.drmangotea.tfmg.config.TFMGConfigs;
import com.drmangotea.tfmg.registry.TFMGBlocks;
import com.drmangotea.tfmg.registry.TFMGTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

import javax.annotation.Nullable;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public class BlastFurnaceMultiblock {
    private final BlastFurnaceOutputBlockEntity master;
    private @Nullable BlockPos tuyerePos;
    private @Nullable BlastFurnaceHatchBlockEntity tuyere;
    private @Nullable BlockPos topHatchPos;
    private @Nullable BlastFurnaceHatchBlockEntity topHatch;
    private int size = 0;
    private boolean reinforced = false;

    public BlastFurnaceMultiblock(BlastFurnaceOutputBlockEntity master) {
        this.master = master;
    }

    public void setTuyere(@Nullable BlockPos pos) {
        if (pos == null) {
            this.tuyere = null;
        } else {
            reevaluateTuyere(pos);
        }
        this.tuyerePos = pos;
    }

    public void setTopHatch(@Nullable BlockPos pos) {
        if (pos == null) {
            this.topHatch = null;
        } else {
            reevaluateTopHatch(pos);
        }
        this.topHatchPos = pos;
    }

    public void reevaluateTuyere(BlockPos pos) {
        if (master.getLevel() == null) return;
        BlockEntity potentialTuyere = master.getLevel().getBlockEntity(pos);
        if (potentialTuyere instanceof BlastFurnaceHatchBlockEntity hatch) {
            this.tuyere = hatch;
            hatch.setTuyere();
        } else {
            this.tuyere = null;
            setTuyere(null);
        }
    }

    public void reevaluateTopHatch(BlockPos pos) {
        if (master.getLevel() == null) return;
        BlockEntity potentialTopHatch = master.getLevel().getBlockEntity(pos);
        if (potentialTopHatch instanceof BlastFurnaceHatchBlockEntity hatch) {
            this.topHatch = hatch;
            hatch.setTopHatch();
        } else {
            this.topHatch = null;
            setTopHatch(null);
        }
    }

    void setSize(int size) {
        this.size = size;
    }

    void setReinforced(boolean reinforced) {
        this.reinforced = reinforced;
    }

    @Nullable
    public BlockPos getTuyere() {
        return this.tuyerePos;
    }

    @Nullable
    public BlastFurnaceHatchBlockEntity getTuyereBlockEntity() {
        return this.tuyere;
    }

    @Nullable
    public BlockPos getTopHatch() {
        return this.topHatchPos;
    }

    @Nullable
    public BlastFurnaceHatchBlockEntity getTopHatchBlockEntity() {
        return this.topHatch;
    }

    public int getSize() {
        return this.size;
    }

    public boolean isReinforced() {
        return this.reinforced;
    }

    public void evaluate() {
        setTuyere(null);
        setTopHatch(null);
        setSize(0);
        if (master.getLevel() == null) return;
        if (validateBase(master.getLevel())) {
            setSize(0);
            validateColumns(master.getLevel());
        } else {
            setReinforced(false);
            return;
        }

        //Do this last cuz we need the size
        BlockPos topHatchPos = master.getBlockPos().relative(master.getBlockState().getValue(FACING).getOpposite()).above(getSize());
        if (master.getLevel().getBlockEntity(topHatchPos) instanceof BlastFurnaceHatchBlockEntity) {
            setTopHatch(topHatchPos);
        }
    }

    public boolean validateBase(Level level) {
        if (reinforcedBasePattern.find(level, master.getBlockPos()) != null) {
            setReinforced(true);
            return true;
        } else return basePattern.find(level, master.getBlockPos()) != null;
    }

    //TODO: Tuyere invalidates the structure.
    public void validateColumns(Level level) {
        int constructed = getSize();
        for (int i = 0; i < TFMGConfigs.common().machines.blastFurnaceMaxHeight.get(); i++) {
            BlockPos checkedPos = master.getBlockPos().above(i);
            if (reinforcedColumnPattern.find(level, checkedPos) != null) {
                constructed += 1;
            } else if (columnPattern.find(level, checkedPos) != null) {
                setReinforced(false);
                constructed += 1;
            } else {
                break;
            }
        }
        setSize(constructed);
    }

    public BlockType wallType(BlockInWorld blockInWorld) {
        if (master.getLevel() == null) return BlockType.INVALID;
        if (blockInWorld.getState().is(TFMGBlocks.BLAST_FURNACE_HATCH.get())) {
            if (getTuyere() != null && getTuyere() != blockInWorld.getPos())
                return BlockType.INVALID;
            setTuyere(blockInWorld.getPos());
            return BlockType.REINFORCED;
        }
        return BlockType.forWall(blockInWorld.getState());
    }

    public BlockType supportType(BlockInWorld blockInWorld) {
        if (master.getLevel() == null) return BlockType.INVALID;
        return BlockType.forSupport(blockInWorld.getState());
    }

    protected void read(CompoundTag beData, String key, HolderLookup.Provider registries, boolean clientPacket) {
        CompoundTag compound = beData.getCompound(key);
        if (compound.contains("Tuyere")) {
            setTuyere(NbtUtils.readBlockPos(compound, "Tuyere").orElse(null));
        }
        if (compound.contains("TopHatch")) {
            setTopHatch(NbtUtils.readBlockPos(compound, "TopHatch").orElse(null));
        }
        setReinforced(compound.getBoolean("Reinforced"));
        setSize(compound.getInt("Size"));
    }

    public CompoundTag write(HolderLookup.Provider registries, boolean clientPacket) {
        CompoundTag compound = new CompoundTag();
        if (getTuyere() != null) {
            compound.put("Tuyere", NbtUtils.writeBlockPos(getTuyere()));
        }
        if (getTopHatch() != null) {
            compound.put("TopHatch", NbtUtils.writeBlockPos(getTopHatch()));
        }
        compound.putBoolean("Reinforced", isReinforced());
        compound.putInt("Size", getSize());
        return compound;
    }

    public enum BlockType {
        INVALID,
        VALID,
        REINFORCED;

        public boolean valid() {
            return this != INVALID;
        }

        public boolean reinforced() {
            return this == REINFORCED;
        }

        public static BlockType forWall(BlockState state) {
            if (state.is(TFMGTags.Blocks.REINFORCED_BLAST_FURNACE_WALL.tag))
                return REINFORCED;
            if (state.is(TFMGTags.Blocks.BLAST_FURNACE_WALL.tag))
                return VALID;
            return INVALID;
        }

        public static BlockType forSupport(BlockState state) {
            if (state.is(TFMGTags.Blocks.REINFORCED_BLAST_FURNACE_SUPPORT.tag))
                return REINFORCED;
            if (state.is(TFMGTags.Blocks.BLAST_FURNACE_SUPPORT.tag))
                return VALID;
            return INVALID;
        }
    }

    private final BlockPattern basePattern = UpwardsBlockPattern.of(BlockPatternBuilder.start()
            .aisle("SWS")
            .aisle("WWW")
            .aisle("SOS")
            .where('S', block -> supportType(block) != BlockType.INVALID)
            .where('W', block -> wallType(block) != BlockType.INVALID)
            .where('O', block -> block.getState().is(TFMGBlocks.BLAST_FURNACE_OUTPUT))
    );

    private final BlockPattern reinforcedBasePattern = UpwardsBlockPattern.of(BlockPatternBuilder.start()
            .aisle("##R##")
            .aisle("#SWS#")
            .aisle("RWWWR")
            .aisle("#SOS#")
            .where('R', block -> supportType(block) == BlockType.REINFORCED)
            .where('S', block -> supportType(block) == BlockType.REINFORCED)
            .where('W', block -> wallType(block) != BlockType.INVALID)
            .where('O', block -> block.getState().is(TFMGBlocks.BLAST_FURNACE_OUTPUT))
            .where('#', BlockInWorld.hasState(BlockStatePredicate.ANY))
    );

    private final BlockPattern columnPattern = UpwardsBlockPattern.of(BlockPatternBuilder.start()
            .aisle("SWS")
            .aisle("W~W")
            .aisle("SWS")
            .where('S', block -> supportType(block) != BlockType.INVALID)
            .where('W', block -> wallType(block) != BlockType.INVALID)
            .where('~', block -> block.getState().isAir())
    );

    private final BlockPattern reinforcedColumnPattern = UpwardsBlockPattern.of(BlockPatternBuilder.start()
            .aisle("##R##")
            .aisle("#SWS#")
            .aisle("RW~WR")
            .aisle("#SWS#")
            .aisle("##R##")
            .where('R', block -> supportType(block) == BlockType.REINFORCED)
            .where('S', block -> supportType(block) != BlockType.INVALID)
            .where('W', block -> wallType(block) != BlockType.INVALID)
            .where('~', block -> block.getState().isAir())
            .where('#', BlockInWorld.hasState(BlockStatePredicate.ANY))
    );
}
