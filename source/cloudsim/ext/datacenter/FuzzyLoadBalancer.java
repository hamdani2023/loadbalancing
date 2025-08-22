package cloudsim.ext.datacenter;
import java.util.ArrayList;
//author: HAMDANI
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import cloudsim.VMCharacteristics;
import cloudsim.VirtualMachine;
import cloudsim.VirtualMachineList;
import cloudsim.ext.Constants;
import cloudsim.ext.event.CloudSimEvent;
import cloudsim.ext.event.CloudSimEventListener;
import cloudsim.ext.event.CloudSimEvents;
import cloudsim.ext.gui.DataCenterUIElement;
import eduni.simjava.Sim_event;
import gridsim.GridSim;


public class FuzzyLoadBalancer extends VmLoadBalancer implements CloudSimEventListener {
	 
	private Map<Integer, Integer> currentAllocationCounts;
//	ArrayList <List<Entry<Integer, Double>>> vmClusters;
 
	private Map<Integer, VirtualMachineState> vmStatesList; 
	private Map<Integer, Double> vmWeightList;
	
	public FuzzyLoadBalancer(DatacenterController dcb){
		dcb.addCloudSimEventListener(this);
		 
		this.vmStatesList = dcb.getVmStatesList();
		this.currentAllocationCounts = Collections.synchronizedMap(new HashMap<Integer, Integer>());
		 
		this.vmWeightList = dcb.getVmWeightsList(); 
	 	 
	}

	 
	@Override
	public int getNextAvailableVm(){
 		int vmId = -1;
 		double weight = -10;
		
	 	//Find the vm with the max weight and with least number of allocations
		
		//If all available vms are not allocated, allocated the new ones with max wight
	 	
		
 	if (currentAllocationCounts.size() < vmStatesList.size()){
	   for (int availableVmId : vmStatesList.keySet()){
			if ((!currentAllocationCounts.containsKey(availableVmId)) ){
				 vmId = availableVmId;
			    break; 
			}				
		}
	}else {  //find the vm with min count
			    int currCount;  	 	
				int minCount = Integer.MAX_VALUE;
				for (int thisVmId : currentAllocationCounts.keySet()){
				    currCount = currentAllocationCounts.get(thisVmId) ;		 
					if ( currCount < minCount)    {
						minCount = currCount;
			    		weight    = vmWeightList.get(thisVmId) ; 
			    		vmId = thisVmId;
					}	
						//find the vm with min found and max weight
					if (currCount == minCount)  {
					   if  (weight <= vmWeightList.get(thisVmId) ) {
						   weight    = vmWeightList.get(thisVmId) ; 
				    	   vmId = thisVmId;
					    }					
			     	} //end if			
	      
	             }//end for
	} //end else
			
	allocatedVm(vmId);
   		
	return vmId;
		
   }
	
	public void cloudSimEventFired(CloudSimEvent e) {
		if (e.getId() == CloudSimEvents.EVENT_CLOUDLET_ALLOCATED_TO_VM){
			int vmId = (Integer) e.getParameter(Constants.PARAM_VM_ID);
			 
			Integer currCount = currentAllocationCounts.remove(vmId);
			if (currCount == null){
				currCount = 1;
			} else {
				currCount++;
			}
			
			currentAllocationCounts.put(vmId, currCount);
			
		} else if (e.getId() == CloudSimEvents.EVENT_VM_FINISHED_CLOUDLET){
			int vmId = (Integer) e.getParameter(Constants.PARAM_VM_ID);
			Integer currCount = currentAllocationCounts.remove(vmId);
			if (currCount != null){
				currCount--;
				currentAllocationCounts.put(vmId, currCount);
			}
		}
	}
	


}
