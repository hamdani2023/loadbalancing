package cloudsim.ext.datacenter;
 
 
import java.awt.Container;
import java.awt.GridLayout;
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

import javax.swing.JFrame;

import org.jfree.util.SortedConfigurationWriter;

import cloudsim.vmNeuralNetwork;
import weka.classifiers.meta.FilteredClassifier;
import weka.clusterers.SimpleKMeans;
import weka.core.DistanceFunction;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.OptionHandler;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.Remove;
import weka.filters.unsupervised.attribute.StringToNominal;
import weka.gui.hierarchyvisualizer.HierarchyVisualizer;
 
public class kmeansExample {
	
	private int  numberOfClusters; 
	private int  seed;
	private int maxIteration;
	
	private SimpleKMeans kmeans;
	private Instances data;
	public  kmeansExample(int n, int s) {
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
		
		PrintStream  fileWeihtsClusters = new PrintStream(new FileOutputStream("fcl//weihts_clusters.txt"));
		this.kmeans = new SimpleKMeans();
		this.kmeans.setSeed(seed);
		kmeans.setPreserveInstancesOrder(true);//important parameter to set: preserver order, number of cluster.
		kmeans.setNumClusters(numberOfClusters);
        numberOfClusters =getNumberOfClusters()  ;
		//this.seed =10  ;
		BufferedReader datafile = readDataFile("fcl/exampleData.arff"); 
		 data = new Instances(datafile);
 			
	     StringToNominal filter = new StringToNominal();
	    //NumericToNominal filter = new NumericToNominal();
	    filter.setInputFormat(data);    //w  w  w . j a  v a2 s . co m 
	    //filter.setOptions("-R 1");
	    String[] opts = { "-R", "last" };
	    
	    filter.setOptions(opts);
	    //filter.setAttributeRange("first");
	    data = Filter.useFilter(data, filter);
	 	 
		kmeans.buildClusterer(data);
		maxIteration= kmeans.getMaxIterations() ;
		this.numberOfClusters = kmeans.getNumClusters();
	}
	
	
	public      ArrayList<List<Entry<Integer, Double>>> getStoredClusters() throws Exception {
		 
		training();
		         
		 	numberOfClusters = kmeans.getNumClusters();
	   
		//System.out.println("Nuber of cluster  : " + numberOfClusters);
	  	
	    ArrayList <List<Entry<Integer, Double>>> aList =
	  			new ArrayList<List<Entry<Integer, Double>> >(); 
	
	  	//System.out.println("listoflist    : "+ aList ); 
	  	//System.out.println("centroid : " + cl.getCentroids());	 
		
	    Map<Integer, Double> map = new HashMap<Integer, Double>();
	    for (int i=0; i< getCentroids().size(); i++) {		
	    	String string =  getCentroids().get(i).toString();
	    	String[] parts = string.split(",", 2);
		 	
	    	double wt = Double.parseDouble(parts[0]); 
	    	int id =Integer.parseInt(parts[1]);
	    	map.put(i, wt);
	    }

	    //System.out.println("centroid map : " + map);	 

	    List<Entry<Integer  ,Double >> stMap =
	         new LinkedList<Map.Entry<Integer , Double> >(map.entrySet());
		 	 Collections.sort(stMap, new Comparator<Map.Entry<Integer  ,Double >>() {
	                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
	                          return  -(o1.getValue()).compareTo(o2.getValue());
		            }
		     }); 
		 	 
		// System.out.println("sttored centroid map : " + stMap);
		 			 	
		 	for (int i=0; i<stMap.size(); i++) {
                String string =stMap.get(i).toString();
              	String[] parts = string.split("=", 2);	 
	 
              	int ps =Integer.parseInt(parts[0]);
              	//System.out.println("datByCluster   " + i + " : "+ cl.getCluster(ps));
			    aList.add ( getCluster(ps));
			 }
		 	
		 //	System.out.println("list trieres   "  + aList );  
	     		 
		 	 return   aList;
  }
	
	
	public  List<Instance>    getCentroids() throws Exception {
	 
	    
	    //training();
		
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
		PrintStream fileWeihtsClusters = null ;
	    try {
		  fileWeihtsClusters = new PrintStream(new FileOutputStream("fcl/weihts_clusters.txt"));
	     }     catch (FileNotFoundException ex) {
		System.err.println("File not found: "  );
	}

        //training();
        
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
	 
	          	double wt=Double.parseDouble( parts[0]);
	          	int id=Integer.parseInt(parts[1]);
	          	
	          	System.out.println(" Vm  - W = " + id + "  - " + wt);
	       
	            mapInFile.put(id,wt); 
			 }
			 			
			 i++;
	     } 
		  
		/*for(  i=0; i<list.size();i++) {
		  fileWeihtsClusters. println(list.get(i)   );
		 
		}
		
		 HashMap<Integer,Double> mapInFile = null;
		try {
	        File toRead=new File("fcl/weihts_clusters.txt");
	        FileInputStream fis=new FileInputStream(toRead);

	        Scanner sc/new Scanner(fis);

	        mapInFile=new HashMap<Integer,Double>();

	        //read data from file line by line:
	        String currentLine;
	        while(sc.hasNextLine()) {
	            currentLine=sc.nextLine();
	            //now tokenize the currentLine:
	            StringTokenizer st=new StringTokenizer(currentLine,",",false);
	            //put tokens ot currentLine in map
	            double w = Double.parseDouble( st.nextToken());
	            int vmId = Integer.parseInt( st.nextToken());
	            mapInFile.put(vmId,w);
	        }
	        fis.close();
	} catch(Exception e) {
		
	} */
	  

		
		 
	List<Entry<Integer  ,Double >> listClustersName =
	         new LinkedList<Map.Entry<Integer , Double> >(mapInFile.entrySet());
		 	 Collections.sort(listClustersName, new Comparator<Map.Entry<Integer  ,Double >>() {
	                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
	                          return  -(o1.getValue()).compareTo(o2.getValue());
		            }
		     }); 
		
 /*	for(  i=0; i<listClustersName.size();i++)  
 		 fileWeihtsClusters. println(listClustersName.get(i).getKey()+","+listClustersName.get(i).getValue()   );
			*/
	 return listClustersName;
}
	
   public  int  getNumberOfClusters()   {		
	  
	  
	   			return numberOfClusters  ;	    
	}
   
   public  void  setNumberOfClusters(int n)   {		
		  
		  
			this.numberOfClusters = n  ;	    
}

	
	
	public   void runExplOfClustering() throws Exception {
		
		PrintStream fileWeihtsClusters = new PrintStream(new FileOutputStream("fcl//exampleClustering.txt"));
		 
		 training();
		fileWeihtsClusters. println(" **************** Clustering Using Kmeans Algorithm  ************" );
		fileWeihtsClusters. println();
		fileWeihtsClusters. println("Number of cluster :  " +  getNumberOfClusters()     );
		fileWeihtsClusters. println(" - - - - - - - - - - - - -- - - - - - - - - - - - - - - - - - - - - - - - - - ");
		fileWeihtsClusters. println();
	
		fileWeihtsClusters. println("Max-iteration : " +  maxIteration); 			
		fileWeihtsClusters. println(" - - - - - - - - - - - - -- - - - - - - - - - - - - - - - - - - - - - - - - - ");
		fileWeihtsClusters. println();

		fileWeihtsClusters. println("Centroids : ");
		for(int i=0; i< getCentroids().size();i++)
		fileWeihtsClusters. println("  Centroid "+ i +" : "+  getCentroids().get(i));
		 fileWeihtsClusters. println(" - - - - - - - - - - - - -- - - - - - - - - - - - - - - - - - - - - - - - - - ");
		 fileWeihtsClusters. println();
	
		fileWeihtsClusters. println("Clusters (vmId, Weight): ");

		for(int i=0; i< getNumberOfClusters();i++)
		    fileWeihtsClusters. println("  Cluster   "+ i +" : " +	 getCluster(i)); 
	
		//fileWeihtsClusters. println();
		 fileWeihtsClusters. println(" - - - - - - - - - - - - -- - - - - - - - - - - - - - - - - - - - - - - - - - ");
		 fileWeihtsClusters. println();
		
		fileWeihtsClusters. println("Sorting  Clusters by Weight (vmId, Weight) : ");
	
		for(int i=0; i< getNumberOfClusters();i++)
			fileWeihtsClusters. println("  Cluster "+ i +" : "	+  getStoredClusters().get(i)); 			

	}
	
 	
}

 
