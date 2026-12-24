package com.drmangotea.tfmg.content.electricity.simulation;

import com.drmangotea.tfmg.content.electricity.simulation.nodes.ElectricalNode;

import java.util.List;

public abstract class ElectricalComponent {

    public ElectricalComponent() { }

    public int getExtraRows() {
        return 0;
    }
	
	//by default does nothing, but should be in this class to make solving a bit more flexible
	public void setIndex(int idx) { }

    public abstract List<ElectricalNode> getConnectedNodes();

    public abstract void stamp(ComplexValue[][] G, ComplexValue[] I, int extraRowOffset);
}
