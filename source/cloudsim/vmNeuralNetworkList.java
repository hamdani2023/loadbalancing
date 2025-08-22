 

package cloudsim;

import java.util.LinkedList;


/**
 * VirtualMachineList is a list to store virtual machines
 *
 * @author       Rodrigo N. Calheiros
 * @since        CloudSim Toolkit 1.0 Beta
 * @invariant $none
 */
public class vmNeuralNetworkList extends LinkedList {

	private static final long serialVersionUID = 1L;

	/**
	 * Allocates a new VirtualMachineList
	 * @pre $none
	 * @post $none
	 *
	 */
	public vmNeuralNetworkList() {
		super();
	}

	/**
	 * Return a reference to a VirtualMachine object from its ID
	 * @param vmId ID of required VM
	 * @return VirtualMachine with the given ID, $null if not found
	 * @pre $none
	 * @post $none
	 */
	public vmNeuralNetwork getVMbyID(int vmId){
		
		for(int i=0;i<this.size();i++){
			if(((vmNeuralNetwork)this.get(i)).getVmId()==vmId) return (vmNeuralNetwork)this.get(i);
		}
		return null;
	}

}

