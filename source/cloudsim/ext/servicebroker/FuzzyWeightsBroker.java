 //Authors :hamdani & aklouf  


package cloudsim.ext.servicebroker;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfWriter;

import cloudsim.CloudletList;
import cloudsim.VirtualMachine;
import cloudsim.VirtualMachineList;
import cloudsim.ext.Constants;
import cloudsim.ext.GeoLocatable;
import cloudsim.ext.InternetCharacteristics;
import cloudsim.ext.datacenter.DatacenterController;
 import gridsim.GridletList;

public class FuzzyWeightsBroker implements   CloudAppServiceBroker {

	protected Map<Integer, List<String>> regionalDataCenterIndex = null;
	protected Map<Integer, List<Double>> regionalDataCenterWeight = null;
	//public List<DataCenterInfo> dci = new ArrayList<DataCenterInfo>();
	//public DataCenterInfo dcf;
	  
	List<String> regionalList1 = null;
	public int  token = 0;
	public FuzzyWeightsBroker(){
		regionalDataCenterIndex = new HashMap<Integer, List<String>>();
		regionalDataCenterWeight = new HashMap<Integer, List<Double>>();
		init();
	}
	 
	
	protected void init(){ //aklouf & hamdani
	    Runnable task = () -> {
		List<GeoLocatable> allInternetEntities = InternetCharacteristics.getInstance().getAllEntities();
		 int  region =0;
	 
		double w;
		      
		       
		for (GeoLocatable entity : allInternetEntities){ 			 
			if (entity instanceof DatacenterController){
				
				
			    region = entity.getRegion();
				w = ((DatacenterController) entity).getWDCperf();  	
				
				    
				List<String> l = regionalDataCenterIndex.get(region);
				if (l == null){ 
					l = new ArrayList<String>();
					regionalDataCenterIndex.put(region, l);
				}
				 
				l.add(entity.get_name());
				
				 
			     List<Double> l2 = regionalDataCenterWeight.get(region);
				if (l2 == null){ 
					l2 = new ArrayList<Double>();
					regionalDataCenterWeight.put(region, l2);
				}
				 
				l2.add(w); 
				
			}  
		  }	};
		  task.run();

		  Thread thread = new Thread(task);
		  //thread.setPriority(6); 
		  thread.start();
	}
	
	public String getDestination(GeoLocatable inquirer) {
		
		List<Integer> proximityList = InternetCharacteristics.getInstance().getProximityList(inquirer.getRegion());
		
		int region;
		String dcName;
		for (int i = 0; i < proximityList.size(); i++){
			region = proximityList.get(i);
			dcName = getAnyDataCenter(region);
			if (dcName != null){
				return dcName;
			}
		}
	 
		//If it comes here, that means there are no DC's anywhere
		throw new RuntimeException("Looks like you have not configured any Data Centers. Please check the configuration");
	
	}

	protected String getAnyDataCenter(int region) {
		List<String> regionalList = regionalDataCenterIndex.get(region);
		List<Double> regionalWeight = regionalDataCenterWeight.get(region);	
		String dcName = null;
	
		if ((regionalList != null) ){
		   int listSize = regionalList.size();
		   if (listSize == 1){
		      dcName = regionalList.get(0);			 	 							  
		   } else{	
			       Runnable task1 = () -> {
				           for (int i = 0 ; i< regionalWeight.size()-1 ; i++){
				    	        for (int j =  i+1; j< regionalWeight.size(); j++){
				    		        if (regionalWeight.get(i)< regionalWeight.get(j)){ 
				    		    	    double c= regionalWeight.get(i);				    			   			    			   
				    		     	    regionalWeight.set(i, regionalWeight.get(j));
				    			        regionalWeight.set(j, c); 
				    			     			    			         
				    			        String s= regionalList.get(i);				    			   			    			   
				    			        regionalList.set(i, regionalList.get(j));
				    			        regionalList.set(j, s);  
				    			    } 				    		     
				    		    }	
				          }
				   };
				   task1.run();
				   Thread thread = new Thread(task1);						  
				   thread.setPriority(6); 
				   thread.start();				       
				   if (regionalList1 == regionalList ) {	
					   token ++;
			           if (token >= regionalList1.size() )
			               token = 0;
		           } else 
		        	   token = 0;
			
			    dcName = regionalList.get(token); 				          						 	            
		  }				 
	  }			
	  regionalList1 = regionalList;
					
	  return dcName;
	}
	
	 
}
