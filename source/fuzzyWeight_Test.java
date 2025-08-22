import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import cloudsim.vmNeuralNetwork;
import net.sourceforge.jFuzzyLogic.FIS;

public class fuzzyWeight_Test {

	 public static void main (String[] argv) throws FileNotFoundException
	  {
	    String fileName = "fcl/tipper.fcl";
        FIS fis = FIS.load(fileName,true);
    
        if( fis == null ) { 
         System.err.println("Can't load file: '" 
                                + fileName + "'");
         //return ;
      }
       
        fis.setVariable("speed", 4500000 );
        fis.setVariable("processorsNumber",6);
        fis.setVariable("memory", 9600000 );
      
        	   final PrintStream fileRBase = new PrintStream(new FileOutputStream("fcl//rBase.txt"));
        	   final PrintStream fileFuzzyInference = new PrintStream(new FileOutputStream("fcl//fuzzyInference.txt"));
        	      String RAM[] = new String[] {
        	    		  					"verySmall"  ,
        	    		  					"small" ,
        	    		  					"medium"  ,
        	    		  					"large"  ,
        	    		  					" veryLarge"   
                   }; 
        	      
        	      String processorsNumber[] = new String[] {
        	    		  "veryLow",
        	    		  "low",
        	    		  "medium",
        	    		  "high",
        	    		  "veryHigh",
        	      	}; 
        	      String speed[] = new String[] {
        	    		 "verySlow", 
        	    		 "slow",
        	    		 "medium",
        	    		 "fast",
        	    		 "veryFast"
        	    		  
        	      	}; 
        	      
        	       
        	    /*  int nbr = 1;
        	      for(int i=0;i<5;i++) {
        	        	for(int j=0;j<5;j++) {
        	        		for(int k=0;k<5;k++) {
        	             String s= " RULE "     + nbr + 
        	            		 " : IF (memory IS " + RAM[i] +") AND "+ 
        	        		      "(processorsNumber IS " + processorsNumber[j] + ") AND " + 
        	        		     "(speed IS " + speed[ k] + ") THEN vm IS" ;
        	             nbr++	;
        	  
        	    // fis.evaluate(); 
        	     fileRBase.println( s);
        	     
        	   //  System.out.println("speed :" + i+ ", processorsNumber " + j + " , memo " + k + " ***vm "+  fis.getVariable("vm").defuzzify());
        	    // 
        	        		}}}*/
        	      
        	   //   fileFuzzyInference.println( "memory :" +  ",    speed " +   " , processorsNumber "    + "      vm " );
        	
        	       
       /*  for(int i=0;i<12804800;i=i+10000) {
        	for(int j=0;j<9;j++) {
        		for(int k=0;k<454800;k=k+1000) {
                    fis.setVariable("memory", i );
        			
                    fis.setVariable("processorsNumber",j);
       fis.setVariable("speed",k);
  
     fis.evaluate(); 
     fileFuzzyInference.println( " " + i+ ",  ---  " + j + " ,  --- " + k + " --->   "+  fis.getVariable("vm").defuzzify());
     
   //  System.out.println("speed :" + i+ ", processorsNumber " + j + " , memo " + k + " ***vm "+  fis.getVariable("vm").defuzzify());
    // 
        		}}} */
     
        	      // fis.chart();
     fis.getVariable("vm").chartDefuzzifier(true);
    // fis.chart();
	  } 
}
