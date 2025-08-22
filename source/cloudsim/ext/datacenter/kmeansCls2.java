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
 
public class kmeansCls2 {
	
	private int  numberOfClusters; 
	 
	private SimpleKMeans kmeans;
	Instances data;
 
	
	public  kmeansCls2() throws Exception {
//		this.fileWeihtsClusters = new PrintStream(new FileOutputStream("fcl//weihts_clusters.txt"));
		this.kmeans = new SimpleKMeans();
		this.kmeans.setSeed(10);
		kmeans.setPreserveInstancesOrder(true);//important parameter to set: preserver order, number of cluster.
		kmeans.setNumClusters(3);
		this.numberOfClusters =3  ;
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
		
		BufferedReader datafile = readDataFile("fcl/clustersData.arff"); 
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
		this.numberOfClusters = kmeans.getNumClusters();
	}
	
	
	public  Map<Double, String>  StoredClusters() throws Exception {
		 
		training();
		
	    Map<Double, String> clVm =   new HashMap<>();
	    Map<String ,Integer > listTest =   new HashMap<>();
	  
	    
		
		
		int[] assignments = kmeans.getAssignments();
  
	/* 	int i=0;
		for(int clusterNum : assignments) {
		    System.out.printf("Instance %d -> Cluster %d    \n", i, clusterNum      );
		    System.out.println(" hmd " + kmeans.toString());
		    i++;
		} */
		
		int   i=0;
	 	for(int clusterNum : assignments) {			 
			
			 String s = "Cluster " + clusterNum;
			 String d = data.get(i).toString()  ;
			 double d1 =  Double.parseDouble(d);
			 clVm.put(d1,s );
			 // fileWeihtsClusters. printf("%s , %s\n" ,  data.get(i) , s     );
			
			 i++;
	     } 
	 	
	/*	//Sort Clusters by weights
	 	List<Entry<Double, String>> listSortedClusters =
		new LinkedList<Map.Entry<Double, String>>(clVm.entrySet());
		
		Collections.sort(listSortedClusters, new Comparator<Map.Entry<Double, String>>() {
	        public int compare(Map.Entry<Double, String> o1, Map.Entry<Double, String> o2) {
	              return -(o1.getKey()).compareTo(o2.getKey());
	        }
	     });
		 
	 	 System.out.println (" ---> clusters triés : " +  listSortedClusters.toString()     );
		
	  for(i=0;i<listSortedClusters.size(); i++) {
	 		 listTest.put(listSortedClusters.get(i).getValue(), i);
	 	 }   
	 	 
	 	 /*
	 	 List<Entry<String ,Integer >> listClustersName =
         new LinkedList<Map.Entry<String ,Integer > >(listTest.entrySet());
	 	 Collections.sort(listClustersName, new Comparator<Map.Entry<String ,Integer >>() {
                public int compare(Map.Entry<String ,Integer > o1, Map.Entry<String ,Integer > o2) {
                          return  (o1.getValue()).compareTo(o2.getValue());
	            }
	     });
	 	 System.out.println (   " ---> cluster only : " +  listClustersName.toString()     );
	      */
		 
		 
    return clVm;
  }
	
	
	public  List<Instance>    getCentroids() throws Exception {
	 
	    
	    training();
		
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

        training();
        
		List<Instance> list = new ArrayList<Instance>(); 
		
		 
		//list = new HashMap<Instance,Integer >();
		int[] assignments = kmeans.getAssignments();
		int i=0;
		
		for(int clusterNum : assignments) {			 
				
			 String s = "Cluster " + clusterNum;
			// double d = Double.parseDouble(data.get(i).toString())  ;
			   
			
			 if (clusterNum == clusterId ) 
			 { list.add(data.get(i) );
			    
			 }
		 	
			
			 i++;
	     } 
		  
		for(  i=0; i<list.size();i++) {
		  fileWeihtsClusters. println(list.get(i)   );
		 
		}
		
		HashMap<Integer,Double> mapInFile = null;
		try {
	        File toRead=new File("fcl/weihts_clusters.txt");
	        FileInputStream fis=new FileInputStream(toRead);

	        Scanner sc=new Scanner(fis);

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
		
	}
 
		  List<Entry<Integer  ,Double >> listClustersName =
		         new LinkedList<Map.Entry<Integer , Double> >(mapInFile.entrySet());
			 	 Collections.sort(listClustersName, new Comparator<Map.Entry<Integer  ,Double >>() {
		                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
		                          return  -(o1.getValue()).compareTo(o2.getValue());
			            }
			     }); 
		
			 	for(  i=0; i<listClustersName.size();i++) {
					  fileWeihtsClusters. println(listClustersName.get(i).getKey()+","+listClustersName.get(i).getValue()   );
					 
					}
		
		return listClustersName;
	}
	
   public  int  getNumberOfClusters()   {		
	  
	  
	   			return numberOfClusters  ;	    
	}
	
	
	public static void main(String[] args) throws Exception {
		
		
		kmeansCls2 cl = new kmeansCls2();
		 System.out.println("Nuber of cluster  : " + cl.getNumberOfClusters());
	  	ArrayList <List<Entry<Integer, Double>>> aList =  
                new ArrayList<List<Entry<Integer, Double>> >(); 
		 					
		 System.out.println("listoflist    : "+ aList ); 
		
		 
	System.out.println("centroid : " + cl.getCentroids());	 
		
 	 Map<Integer, Double> map = new HashMap<Integer, Double>();
 	for (int i=0; i<cl.getCentroids().size(); i++) {
 		
 		String string = cl.getCentroids().get(i).toString();
 		String[] parts = string.split(",", 2);
 		String part1 = parts[0].toString(); // 004-
 		String part2 = parts[1].toString(); 
 		
 		double wt = Double.parseDouble(parts[0]); 
 		int id =Integer.parseInt(parts[1]);
 		map.put(i, wt);
 	}

 	System.out.println("centroid map : " + map);	 	
	 //	System.out.println("centroid : " + cl.getCluster(0));
		//System.out.println("StoredClusters : " + cl.StoredClusters()); 
				
 	
 	 List<Entry<Integer  ,Double >> stMap =
	         new LinkedList<Map.Entry<Integer , Double> >(map.entrySet());
		 	 Collections.sort(stMap, new Comparator<Map.Entry<Integer  ,Double >>() {
	                public int compare(Map.Entry<Integer  ,Double > o1, Map.Entry<Integer  ,Double > o2) {
	                          return  -(o1.getValue()).compareTo(o2.getValue());
		            }
		     }); 
		 	 
		 	System.out.println("sttored centroid map : " + stMap);
		 	
		 	
		 	for (int i=0; i<stMap.size(); i++) {

  
                 String string =stMap.get(i).toString();
               	String[] parts = string.split("=", 2);
 	 
	 
	int ps =Integer.parseInt(parts[0]);


		 		
				   System.out.println("datByCluster   " + i + " : "+ cl.getCluster(ps));
			    aList.add (cl.getCluster(ps));
			    }
		 	
		 	 System.out.println("list trieres   "  + aList );
				
		 	
	}
	
 	
}

 
