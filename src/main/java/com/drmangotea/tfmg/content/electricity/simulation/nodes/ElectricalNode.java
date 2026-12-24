package com.drmangotea.tfmg.content.electricity.simulation.nodes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class ElectricalNode {
    public int networkId;
    public NodePos pos;

	public ElectricalNode(BlockPos pos, int localId) {
        this(new NodePos(pos, localId));
    }
	
	protected ElectricalNode(BlockPos pos, Vec3 offset, int localId) {
		this(new NodePos(pos, offset, localId));
	}
	
	protected ElectricalNode(NodePos pos) {
		this.networkId = 0;
		this.pos = pos;
	}

    public int getNetworkId() {
        return networkId;
    }

    public int getLocalId() {
        return pos.localId();
    }
}
