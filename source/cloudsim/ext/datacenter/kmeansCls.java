package cloudsim.ext.datacenter;
 
 
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.ObjectInputStream;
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
import java.util.Scanner;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.stream.Collectors;

import org.jfree.util.SortedConfigurationWriter;

import cloudsim.vmNeuralNetwork;
import weka.classifiers.meta.FilteredClassifier;
import weka.clusterers.SimpleKMeans;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.OptionHandler;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.Remove;
import weka.filters.unsupervised.attribute.StringToNominal;
 
public class kmeansCls {
	
	private int  numberOfClusters; 
	private int  seed; 
	private SimpleKMeans kmeans;
	private Instances data;
 
	public  kmeansCls(int n, int s) {
		this.numberOfClusters =n;
		this.seed = s;
	}
	
	public static BufferedReader readDataFile(String filename) {
		BufferedReader inputReader = null;
		
		try {
			inputReader = new BufferedReader(new FileReader(filename));
		} catch (FileNotFoundException ex) {
			System.err.println("File not found: " + filename);
		}
 
		return inputReader;
	}
 
	public void  training() throws Exception {
		
	//	PrintStream  fileWeihtsClusters = new PrintStream(new FileOutputStream("fcl//weihts_clusters.txt"));
		this.kmeans = new SimpleKMeans();
		
		
		kmeans.setPreserveInstancesOrder(true);//important parameter to set: preserver order, number of cluster.
		
		this.kmeans.setSeed(seed);
		
		kmeans.setNumClusters(numberOfClusters);
		
	//	System.err.println("Number of clusters  : " + numberOfClusters );
	//	System.err.println("seed  : " + seed );
		BufferedReader datafile = readDataFile("fcl/clustersData.arff"); 
		 this.data = new Instances(datafile);
 			
	     StringToNominal filter = new StringToNominal();
	    //NumericToNominal filter = new NumericToNominal();
	    filter.setInputFormat(data);     
	    //filter.setOptions("-R 1");
	    String[] opts = { "-R", "last" };
	    
	    filter.setOptions(opts);
	    //filter.setAttributeRange("first");
	    data = Filter.useFilter(data, filter);
	 	 
		kmeans.buildClusterer(data);
		this.numberOfClusters = kmeans.getNumClusters();
	}
	
	
	public  ArrayList<List<Entry<Integer, Double>>> getStoredClusters() throws Exception {
		 
		training();		         
	
		//numberOfClusters = kmeans.getNumClusters();
	    	
	    ArrayList <List<Entry<Integer, Double>>> aListClusters =
	  			new ArrayList<List<Entry<Integer, Double>> >(); 
	
	  	// get list of centroids	
	    Map<Integer, Double> mapCentroids = new HashMap<Integer, Double>();
	    for (int i=0; i< getCentroids().size(); i++) {		
	    	String string =  getCentroids().get(i).toString();
	    	String[] parts = string.split(",", 2);
		 	
	    	double wt = Double.parseDouble(parts[0]); 	    	
	    	mapCentroids.put(i, wt);
	    }	    

	    //sorting centroids by weight
	    List<Entry<Integer  ,Double >> stMap =
	         new LinkedList<Map.Entry<Integer , Double> >(mapCentroids.entrySet());
		 	 Collections.sort(stMap, new Comparator<Map.Entry<Integer  ,Double >>() {
	                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
	                          return  -(o1.getValue()).compareTo(o2.getValue());
		            }
		     }); 		 	 
		
		 	//sorting clusters by weight basis of sorted list of centroids	 using function getCluster(position)
		 for (int i=0; i<stMap.size(); i++) {
             String string =stMap.get(i).toString();
             String[] parts = string.split("=", 2);	 
	 
             int ps =Integer.parseInt(parts[0]);
             
             aListClusters.add ( getCluster(ps));
		}
		 	
		   
	     		 
		return   aListClusters;
  }
	
	
	public  List<Instance>    getCentroids() throws Exception {
	 
	    
	  //  training();
		
	    List<Instance> list = new ArrayList<Instance>(); 
		 
		 
		for(int i=0;i<kmeans.getClusterCentroids().size();i++) {
			 //System.out.println("centroid test" + kmeans.getClusterCentroids().get(i));
			//double d =Double.parseDouble( kmeans.getClusterCentroids().get(i).toString());
		Instance d=	kmeans.getClusterCentroids().get(i);
			list.add(d);
		} 
		return list;
	}
	
	public  List<Entry<Integer, Double>>   getCluster(int clusterId) throws Exception {
	
      //  training();
        
		List<Instance> list = new ArrayList<Instance>(); 
		
		 
		//list = new HashMap<Instance,Integer >();
		int[] assignments = kmeans.getAssignments();
		int i=0;
		
		Map<Integer,Double> mapInFile = new HashMap<Integer,Double>();
		for(int clusterNum : assignments) {							
			 if (clusterNum == clusterId ) {
			    list.add(data.get(i) );			
			   
				String string =data.get(i).toString();
	          	String[] parts = string.split(",", 2);	 
	 
	          	double wt  =Double.parseDouble( parts[0]);
	          	int id = Integer.parseInt(parts[1]); 
	       
	            mapInFile.put(id,wt); 
			 }
			 			
			 i++;
	     } 
		   
		 
 
	List<Entry<Integer  ,Double >> listClusterSorted =
	         new LinkedList<Map.Entry<Integer , Double> >(mapInFile.entrySet());
		 	 Collections.sort(listClusterSorted, new Comparator<Map.Entry<Integer  ,Double >>() {
	                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
	                          return  -(o1.getValue()).compareTo(o2.getValue());
		            }
		     }); 
		
 
	return listClusterSorted;
}
	
   public  int  getNumberOfClusters()   {		
	  
	  
	   			return numberOfClusters  ;	    
	}
	
	
	public static void main(String[] args) throws Exception {
		
		
		kmeansCls cl = new kmeansCls(3, 10);
		 
		 	cl.getStoredClusters(); 			
		 	
	}
	
 	
}

 
