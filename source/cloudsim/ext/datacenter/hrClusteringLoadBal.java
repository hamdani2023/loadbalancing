package cloudsim.ext.datacenter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Scanner;
import java.util.StringTokenizer;

import javax.swing.JList;

import com.lowagie.text.pdf.PRStream;

import cloudsim.VMCharacteristics;
import cloudsim.VirtualMachine;
import cloudsim.VirtualMachineList;
import cloudsim.vmNeuralNetwork;
import cloudsim.vmNeuralNetworkList;
import cloudsim.ext.Constants;
import cloudsim.ext.event.CloudSimEvent;
import cloudsim.ext.event.CloudSimEventListener;
import cloudsim.ext.event.CloudSimEvents;
import cloudsim.ext.gui.DataCenterUIElement;
import eduni.simjava.Sim_event;
import gridsim.GridSim;
 
     /* 05 clusters obtenus après la classification des poids 
  	  If all available vms are not allocated, allocated the new ones
 
	  Cluster 4 VM ( veryLow)
	  Cluster 3 VM ( low)
      Cluster 2 VM ( medium)
      Cluster 1 VM (high)
      Cluster 0 VM (veryHigh) */

public class hrClusteringLoadBal extends VmLoadBalancer implements CloudSimEventListener {
	 
	private Map<Integer, Integer> currentAllocationCounts;
	private ArrayList <List<Entry<Integer, Double>>> vmClusters;
	private Map<Integer, VirtualMachineState> vmStatesList;
	private Map<Integer, Double> vmWeightList;
	 
	public hrClusteringLoadBal(DatacenterController dcb){
		dcb.addCloudSimEventListener(this);	 
		this.vmStatesList = dcb.getVmStatesList();
		this.currentAllocationCounts = Collections.synchronizedMap(new HashMap<Integer, Integer>());
	 	vmClusters = dcb.getVmClusters();	
	 	vmWeightList = dcb.getVmWeightsList(); 
	}
	
	@Override
	public int getNextAvailableVm(){
			
	   int vmId = -1; 
 		 
		//If all available vms are not allocated, allocated the new ones
				
		if (currentAllocationCounts.size() < vmStatesList.size()){				
			for (int availableVmId : vmStatesList.keySet()){		 			
				if ((!currentAllocationCounts.containsKey(availableVmId))   ){
				  		vmId  = availableVmId;
					break;
				}				
			}			
		} 
		else { 
			 
		     vmId = vmClusteringFuzzyWeights();		     
		}
		
		allocatedVm(vmId);	 
		return vmId;		
	}
	
	
   int vmClusteringFuzzyWeights() {				
		
	int vmId = -1;
	int vmTemp = -1;
	int currCount ;   
	double weight = -1;  	 //weigts used bellow are obtained after execution of fuzzy logic processing 	  	 	 
	int minCount  ;
	int countFetchClusters = 0;
	
	int maxMinCount = 4; //if all vm in th cluster have maxMinCount(ex 5) allocations then
	                    // go to the next cluster
	
//	System.out.println("hamdaniVmcluster : "+ vmClusters);
	  		
	List<Entry<Integer, Double>> lCluster = null;
	for (int i =0 ; i<vmClusters.size(); i++) {
		minCount = Integer.MAX_VALUE;	 		
		lCluster = vmClusters.get(i); //clusters are sorted by weight		
		for(int j=0; j<lCluster.size();j++)   { // start withe the perfomant clusters
			int thisVmId = lCluster.get(j).getKey();
				
			if (currentAllocationCounts.get(thisVmId)!= null ) {
				currCount = currentAllocationCounts.get(thisVmId) ;
				double thisWeight = lCluster.get(j).getValue();					 
				if (currCount < minCount){
					minCount = currCount;							 			 
					vmTemp = thisVmId;
					weight = thisWeight;						 	     
				}
				
				//if there is a lot of VM with the same minCount, 
				//choos the most weighted one
				if (currCount == minCount) {
					if (thisWeight > weight)  {
						vmTemp = thisVmId;
						weight = thisWeight;
					}
				}							 
		       
			} //end if currentcount 
		} //end for(j)
	
		if( minCount <= maxMinCount  ) {				
			vmId  =  vmTemp;
			break;        //if this cluster   is not loaded ( minCount <= maxMinCount),
						  //breek, for choosing this cluster another time, else, breek for choosing another cluster 	 
		} 
	
		countFetchClusters ++; 		//counting the number of loope by cluster to avoid loopback
	} // end for i 
	 //choose the vm with the mincount allocation and max weight		 
	if (countFetchClusters>lCluster.size()  ){ 
		minCount = Integer.MAX_VALUE;
		for (int thisVmId : currentAllocationCounts.keySet()){
			currCount = currentAllocationCounts.get(thisVmId) ;		 
			if ( currCount < minCount)    {
				minCount = currCount;
				weight    = vmWeightList.get(thisVmId) ; 
				vmId = thisVmId;
			}	
			//find the vm with min count allocations and max weight
			if (currCount == minCount)  {
				if  (weight <= vmWeightList.get(thisVmId) ) {
					weight    = vmWeightList.get(thisVmId) ; 
					vmId = thisVmId;
				}					
			} //end if			
	  
		}//end for	
	} //end if
		
	return vmId;
  }
   
	
  public void cloudSimEventFired(CloudSimEvent e) {
		if (e.getId() == CloudSimEvents.EVENT_CLOUDLET_ALLOCATED_TO_VM){
			int vmId = (Integer) e.getParameter(Constants.PARAM_VM_ID);
			//((VirtualMachine)e.get(1)).getCharacteristics().getWDC_perf();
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
