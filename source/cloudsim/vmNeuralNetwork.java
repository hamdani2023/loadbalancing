package cloudsim;

 

public class vmNeuralNetwork {

	int vmId;
  	double weight;
	int allocationCounts;
	 
	public  vmNeuralNetwork	(int vmId,   	double weight,	int allocationCounts) {
			
			this.vmId = vmId;
			this.weight = weight;
			this.allocationCounts = allocationCounts;
	
	}
	
	public int getVmId (){
		return vmId;
	}

	public void setVmId(int vmId) {
		this.vmId = vmId;
	}
	
	public double getWeight (){
		return weight;
	}

	public void setWeight(double weight) {
		this.weight = weight;
	}
	
	
	public int getAllocationCounts (){
		return allocationCounts;
	}

	public void setAllocationCounts(int allocationCounts) {
		this.allocationCounts = allocationCounts;
	}
	
}
