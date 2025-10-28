/*
 * chatbot.component is added for Assignment 3 (Language Understanding)
 * 
 * DomainClassifier.java is added for Assignment 3 (Language
 * Understanding)
 */

package chatbot.component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DomainClassifier {
	
	private static String[] domainDictionary;
	
	public DomainClassifier() {
		initializeDomainDictionary();
	}
	
	/**
	 * Create a dictionary of domains  
	 */
	private void initializeDomainDictionary() {
		
		//list all the domains
		domainDictionary = new String[]{"Other", "LinuxCommands", "Help", "SystemInfo", "Exit"};
		
		//create the display string
		System.out.print("Domains: (");
		for(int i=0;i<domainDictionary.length;i++) {
			System.out.print(domainDictionary[i]);
			if(i!=domainDictionary.length-1) {
				System.out.print(", ");
			}
		}
		System.out.println(")");
		
	}
	
	/**
	 * Calculate the given meesage's score for each domain. The chatbot will
	 * select the domain with the *highest* score.
	 * 
	 * The initial score of each domain is 0.0.
	 * 
	 * @param nowInputText	An English message sent from the user.
	 * @return				An Double array that contains the score of each
	 * 						domain.
	 */
	private Double[] calculateDomainScores(String nowInputText) {
		
		//DO NOT change the following 4 lines
		//initiate all the scores to 0.0 
		Double[] scoreArray = new Double[domainDictionary.length];
		Arrays.fill(scoreArray, 0.0);
	    boolean anyMatchFound = false;
		
		
		
		//============= Please Modify Here (begins) =============== 
		
		//Count key words in each dictionary
		//Initialize our Dictionary and testing variables
		 Map<String, String[]> domainKeywords = new LinkedHashMap<>();
		 domainKeywords.put("Other", new String[]{});
		 domainKeywords.put("LinuxCommands", new String[]{"command", "list", "search", "remove", "delete", "move", "create", "copy", "file", "folder", "directory", "grep", "find", "ls", "rm", "mkdir", "mv", "cp"});
	     domainKeywords.put("Help", new String[]{"example", "show", "demo", "help"});
	     domainKeywords.put("SystemInfo", new String[]{"linux", "distro", "distribution", "kernel", "open", "source", "terminal"});
	     domainKeywords.put("Exit", new String[]{"exit", "quit", "bye", "goodbye", "close", "leave", "thanks"});
		
		//Take the entire input, trim the whitespace, convert to lowercase letters
		//Split each string into an array of tokens, while removing non-word charters excluding the - using our regex of \\W+
	     String normalizedInput = nowInputText.trim().toLowerCase().replaceAll("[^a-z0-9\\s\\-\\.]", "");
		
	     //Loop through each value in our domain dictionary
		for (int i = 1; i < domainDictionary.length; i++) {
			
			//store the current index we are on
	        String domain = domainDictionary[i];
	        
	        //Initialize an array of our domainKeywords with the index
	        String[] keywords = domainKeywords.get(domain);
	        
	        //Loop through each our keywords within our domain dictionary
	        for (String keyword : keywords) {
	        	
	        	//Build a pattern to match the keyword as a whole word only
				Pattern pattern = Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b");
				Matcher matcher = pattern.matcher(normalizedInput);
				
				//If our pattern matches the value we are looking for then update the score value by 0.01
				if(matcher.find()) {
					scoreArray[i] += 0.01;
					anyMatchFound = true;
				}
	        }
	    	
	    }
		
		//If no match to any token was found, set the other intent score to 0.01
		//This will only happen if no valid domain was found in the input
	    if (!anyMatchFound) {
	        scoreArray[0] = 0.01; 
	    }
		
		//============= Please Modify Here (ends) ===============
		
		//Do not change the following lines
		//Check before returning the scoreArray
		if(scoreArray.length!=domainDictionary.length) {
			System.err.println("The score array size does not equal to the domain array size.");
			System.exit(1);
		}
		for(Double nowValue: scoreArray) {
			if(nowValue==null) {
				System.err.println("The score array contains null values.");
				System.exit(1);
			}
		}
		return scoreArray;
	}
	
	
	/**
	 * Input:
	 * 	nowInputText: the message that the user sent to your chatbot
	 * 
	 * Output:
	 * 	the label (domain) name string
	 * 
	 * @param nowInputText	An English message sent from the user.
	 * @return 				The name of the domain.
	 * 
	 */
	public String getLabel(String nowInputText) {
		
		//get the score array
		Double[] intentScores = calculateDomainScores(nowInputText);
		
		//print the scores of each domain
		Double nowMaxScore = null;
		int nowMaxIndex = -1;
		System.out.print("Domain Scores: (");
		for(int i=0;i<intentScores.length;i++){
			System.out.print(intentScores[i].doubleValue());
			if(i!=intentScores.length-1) {
				System.out.print(", ");
			}
			if(nowMaxScore==null||nowMaxIndex==-1||intentScores[i].doubleValue()>nowMaxScore.doubleValue()) {
				nowMaxIndex = i;
				nowMaxScore = intentScores[i].doubleValue();
			}
		}
		System.out.println(")");
		
		return domainDictionary[nowMaxIndex];
	}

}
