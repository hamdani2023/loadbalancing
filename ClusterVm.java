 
 
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jfree.util.SortedConfigurationWriter;

import cloudsim.vmNeuralNetwork;
import weka.clusterers.SimpleKMeans;
import weka.core.Instance;
import weka.core.Instances;
 
public class ClusterVm {
 
	public static BufferedReader readDataFile(String filename) {
		BufferedReader inputReader = null;
 
		try {
			inputReader = new BufferedReader(new FileReader(filename));
		} catch (FileNotFoundException ex) {
			System.err.println("File not found: " + filename);
		}
 
		return inputReader;
	}
 
	public static void main(String[] args) throws Exception {
		PrintStream fileClusters;	
		SimpleKMeans kmeans = new SimpleKMeans();
	   Map<Double, String> clVm =   new HashMap<>();
	   Map<String ,Integer > listTest =   new HashMap<>();
		fileClusters = new PrintStream(new FileOutputStream("fcl//clusters_VM.txt"));
 
		kmeans.setSeed(10);
 
		//important parameter to set: preserver order, number of cluster.
		kmeans.setPreserveInstancesOrder(true);
		kmeans.setNumClusters(5);
 
		BufferedReader datafile = readDataFile("fcl/clusters.txt"); 
		
		
		
		
		Instances data = new Instances(datafile);
 
		
		kmeans.buildClusterer(data);
 
		// This array returns the cluster number (starting with 0) for each instance
		// The array has as many elements as the number of instances.
		
		int[] assignments = kmeans.getAssignments();
        System.out.println("centroid *" + kmeans.getClusterCentroids());
		int i=0;
		for(int clusterNum : assignments) {
		    System.out.printf("Instance %d -> Cluster %d    \n", i, clusterNum      );
		    System.out.println(" hmd " + kmeans.toString());
		    i++;
		}
		
		  i=0;
		for(int clusterNum : assignments) {
			 
			
			 String s = "Cluster " + clusterNum;
			 String d = data.get(i).toString()  ;
			 double d1 =  Double.parseDouble(d);
			 clVm.put(d1,s );
			  fileClusters. printf("Cluster %d ,  %s \n" ,   clusterNum ,data.get(i)   );
			
			 i++;
	     }

		   List<Entry<Double, String>> list =
	                new LinkedList<Map.Entry<Double, String>>(clVm.entrySet());
		  Collections.sort(list, new Comparator<Map.Entry<Double, String>>() {
	            public int compare(Map.Entry<Double, String> o1,
	                               Map.Entry<Double, String> o2) {
	                return -(o1.getKey()).compareTo(o2.getKey());
	            }
	        });
		 
                	 	 System.out.println (   " ---> clusters triés : " +  list.toString()     );
                		
                	 	 for(i=0;i<list.size(); i++) {
                	 		listTest.put(list.get(i).getValue(), i);
                	 	 }
                	 	 
                	// 	 for(i=0;i<listTest.size(); i++) {
                	 		 
                //	 	 }
                	 		
                	 		 List<Entry<String ,Integer >> list2 =
                		                new LinkedList<Map.Entry<String ,Integer > >(listTest.entrySet());
                			  Collections.sort(list2, new Comparator<Map.Entry<String ,Integer >>() {
                		            public int compare(Map.Entry<String ,Integer > o1,
                		                               Map.Entry<String ,Integer > o2) {
                		                return  (o1.getValue()).compareTo(o2.getValue());
                		            }
                		        });
                			  System.out.println (   " ---> cluster only : " +  list2.toString()     );
                		
                			  
                			  Map<Double, Integer> clusterVeryHigh =   new HashMap<>();
                			  
                			 
                			 
                			  for(i=0;i<list .size(); i++) {	 
                			  		if (    list2.get(0).getKey().toString().trim(). equals(list.get(i).getValue().toString().trim())) {
                			  			clusterVeryHigh.put( Double.parseDouble(list.get(i).getKey().toString()), i);
                			  		//	System.out.println (   " ---> cluster hiiiii : " + list2.get(1).getValue().toString());
                    			  		
                			  		}
                			  	}
                			  	
                			  	System.out.println (   " ---> cluster hiiiii : " +  clusterVeryHigh.toString()     );
	}
	
	
}
