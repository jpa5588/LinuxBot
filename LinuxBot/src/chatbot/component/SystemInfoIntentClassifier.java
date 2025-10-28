package chatbot.component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SystemInfoIntentClassifier {
	
	private static String[] intentDictionary;
	
	public SystemInfoIntentClassifier() {
		initializeIntentDictionary();
	}
	
	/**
	 * Create a dictionary of intents (under Weather domain)  
	 */
	private void initializeIntentDictionary() {
		intentDictionary = new String[]{"WhatIsLinux", "WhatIsDistribution", "WhatIsKernel", "WhatIsTerminal", "WhatIsOpenSource", "Other"};
		System.out.print("SystemInfo Intents: (");
		for(int i=0;i<intentDictionary.length;i++) {
			System.out.print(intentDictionary[i]);
			if(i!=intentDictionary.length-1) {
				System.out.print(", ");
			}
		}
		System.out.println(")");
	}
	
	/**
	 * Calculate the given meesage's score for each intent. The chatbot will
	 * select the intent with the *highest* score.
	 * 
	 * The initial score of each domain is 0.0.
	 * 
	 * @param nowInputText	An English message sent from the user.
	 * @return				An Double array that contains the score of each
	 * 						intent.
	 */
	private Double[] calculateIntentScores(String nowInputText) {
		
		//DO NOT change the following 4 lines
		//initiate all the scores to 0.0 
		Double[] scoreArray = new Double[intentDictionary.length];
		for(int i=0;i<scoreArray.length;i++) {
			scoreArray[i] = Double.valueOf(0.0);
		}
		
		//============= Please Modify Here (begins) =============== 
		
		//The following is the part you need to modify.
		
		//Create a list of sets different strings that contains different categories of weather
		List<Set<String>> systemInfoIntentKeywords = new ArrayList<>();
		
		//Add to the list variables an ArrayList of strings stored in hashset to collect each list of unique values
		//To add each list to the set of strings that matches to the assumed intent of our intent array list
		systemInfoIntentKeywords.add(new HashSet<>(Arrays.asList("linux", "linux os", "linux operating system", "define linux", "explain linux")));
		systemInfoIntentKeywords.add(new HashSet<>(Arrays.asList("distro", "distribution")));
		systemInfoIntentKeywords.add(new HashSet<>(Arrays.asList("kernel")));
		systemInfoIntentKeywords.add(new HashSet<>(Arrays.asList("terminal", "command line", "cli")));
		systemInfoIntentKeywords.add(new HashSet<>(Arrays.asList("open source", "opensource", "free software", "source code")));
		systemInfoIntentKeywords.add(new HashSet<>()); 
		
        //Take the entire input, trim the whitespace, convert to lower case letters
        //Split each string into an array of tokens, while removing non-word charters using our regex of \\W+
		String normalizedInput = nowInputText.trim().toLowerCase().replaceAll("[^a-z0-9\\s\\-\\.]", "");
		
		//boolean flag to determine if a valid match was found, initialize as false to start
		boolean anyMatchFound = false;
		
		//Loop through each of our lists of intent keywords excluding the last one with is Other and blank
		for (int i = 0; i < systemInfoIntentKeywords.size() - 1; i++) {
			
			//Loop through each keyword against our current list of intent keywords
		    for (String keyword : systemInfoIntentKeywords.get(i)) {
		        
		    	//If input equals a keyword then up the scoreArray by one and set boolean flag to true
		        if (normalizedInput.equals(keyword)) {
		            scoreArray[i] += 0.01;
		            anyMatchFound = true;
		            
		        //Test for partial matches but stay within the contents of our word
		        } else {
		            // Regex word/phrase boundary match
		            Pattern pattern = Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b");
		            Matcher matcher = pattern.matcher(normalizedInput);
		            if (matcher.find()) {
		                scoreArray[i] += 0.01;
		                anyMatchFound = true;
		            }
		        }
		    }
		}
		
		//If no match to token was found, grab the Other list of sets which is blank and set the other intent score to 0.01
		//This will only happen if no valid intent was found in the input
	    if (!anyMatchFound) {
	        int otherIndex = systemInfoIntentKeywords.size() - 1; 
	        scoreArray[otherIndex] = 0.01; 
	    }

		//============= Please Modify Here (ends) =============== 
		
		//do not change the following lines
		if(scoreArray.length!=intentDictionary.length) {
			System.err.println("The score array size does not equal to the intent array size.");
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
	 * 	the label (intent) name string
	 * 
	 * @param nowInputText	An English message sent from the user.
	 * @return 				The name of the intent.
	 * 
	 */
	public String getLabel(String nowInputText) {
		Double[] intentScores = calculateIntentScores(nowInputText);
		Double nowMaxScore = null;
		int nowMaxIndex = -1;
		System.out.print("Intent Scores: (");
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
		return intentDictionary[nowMaxIndex];
	}

}
