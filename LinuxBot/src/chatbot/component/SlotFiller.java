/*
 * SlotFiller.java is added for Assignment 1-3 (Language Understanding)
 */

package chatbot.component;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SlotFiller {

	/*
	 * Task 1: Build the Slot Filler (extractSlotValues() in SlotFiller.java)
	 * 
	 * [Input] 
	 * One user message (e.g., "What's the weather in State College?")
	 * 
	 * [Output]
	 * A hash table that contains a set of (key, value) tuples, where the "key"
	 * is the name of the slot (e.g., "location") and "value" is the extracted
	 * value (e.g., "State College").
	 * 
	 */
	public Map<String, String> extractSlotValues(String nowInputText) {
		
		//initialize the hash table. You do not need to change this line of code.
		Map<String, String> result = new Hashtable<String, String>();
		
		//-------------- Modify Code Here (Assignment 1-3) Begins ---------------
		
		//Read the input and first replaceAll special characters excluding : with ""
		//Trim any extra whitespace, convert word to uppercase and split each value based on whitespace
		String[] nowInputWords = nowInputText.replaceAll("[^a-zA-Z0-9\\s\\-\\.]", "").trim().toLowerCase().split("[\\s]+");
		
		//initialize our arrays 
		String[] commandList = {"ls", "rm", "mkdir", "mv", "cp", "grep", "find", "chmod", "cat", "touch"};
		String[] flagList = {"-a", "-l", "-r", "-R", "--help", "--version", "-v", "all", "hidden", "recursive", "long format", "with files inside", "names only"};
		String[] targetList = {"file", "files", "folders", "directories", "terminal", "kernel", "projects"};
		String[] fileTypeList = {".txt", ".log", ".sh", ".conf", ".md", ".json"};
		String[] searchPatternList = {"*", "error", "pattern", "config", "report", "log"};
		String[] actionList = {"create", "delete", "move", "copy", "remove", "make"};
		String[] destinationList = {"home", "downloads", "documents", "directory", "current directory"};

		
		//Test if any value matches our  arrays, if they do push out the slot value with matching values
        List<String> command = findSlotValue("Command", commandList, nowInputWords);
        if (!command.isEmpty()) {
            result.put("Command", String.join(", ", new LinkedHashSet<>(command)));
        }
        
        List<String> flag = findSlotValue("Flag", flagList, nowInputWords);
        if (!flag.isEmpty()) {
        	result.put("Flag", String.join(", ", new LinkedHashSet<>(flag)));
        }
        
        List<String> target = findSlotValue("Target", targetList, nowInputWords);
        if (!target.isEmpty()) {
            result.put("Target", String.join(", ", new LinkedHashSet<>(target)));
        }
        
        List<String> fileType = findSlotValue("FileType", fileTypeList, nowInputWords);
        if (!fileType.isEmpty()) {
            result.put("FileType", String.join(", ", new LinkedHashSet<>(fileType)));
        }
        
        List<String> searchPattern = findSlotValue("SearchPattern", searchPatternList, nowInputWords);
        if (!searchPattern.isEmpty()) {
            result.put("SearchPattern", String.join(", ", new LinkedHashSet<>(searchPattern)));
        }
        
        List<String> action = findSlotValue("Action", actionList, nowInputWords);
        if (!action.isEmpty()) {
            result.put("Action", String.join(", ", new LinkedHashSet<>(action)));
        }
        
        List<String> destination = findSlotValue("Destination", destinationList, nowInputWords);
        if (!destination.isEmpty()) {
            result.put("Destination", String.join(", ", new LinkedHashSet<>(destination)));
        }
        
		//-------------- Modify Code Here (Assignment 1-3) Ends ---------------
		
		//return the result hash table. You do not need to change this part of code.
		return result;
	}
	
	//Determine if our slot values match our predefined list of words
	private List<String> findSlotValue(String slotListName, String[] slotList, String[] inputWords) {
		
		//initialize a list of strings to store each match value
	    List<String> matchedSlots = new ArrayList<>();
	    
	    //Take the inputs word stored as a single string putting spaces at the beginning and end of line
	    //This helps prevent partial matches
	    //In short ensures that matches are exact and not just partial matches
	    String inputText = " " + String.join(" ", inputWords) + " "; 

	    //Loop through each phrase in our list of predefined dictionary
	    for (String slotPhrase : slotList) {
	    	
	    	//initialize a string to ensure that when the loop runs it finds an exact match
	    	//This ensures no partial matches like hidden words match incorrectly
	        String phraseWithSpaces = " " + slotPhrase + " ";

	        //Case 1: Full phrase match
	        //If our input text matches exactly defined phrase add to match list
	        if (inputText.contains(phraseWithSpaces)) {
	            // Map user-friendly flag phrases to actual flags
	        	if (slotListName.equals("Flag")) {
	                switch (slotPhrase) {
	                    case "all":
	                        matchedSlots.add("-a");
	                        break;
	                    case "recursive":
	                        matchedSlots.add("-r");
	                        break;
	                    case "with files inside":
	                        matchedSlots.add("-r");
	                        break;
	                    case "long format":
	                        matchedSlots.add("-l");
	                        break;
	                    case "names only":
	                        matchedSlots.add("-1");
	                        break;
	                    default:
	                        matchedSlots.add(slotPhrase);
	                }
	            } else {
	                matchedSlots.add(slotPhrase);
	            }
	        }
	        //Case 2: Partial match, but only if the first full word matches
	        //If our input text has a valid first word match, test if the next word matches up
	        else {
	        	//initialize array to split each word delimited by space to setup testing
	            String[] phraseWords = slotPhrase.split(" ");
	            
	            //If our phraseWords length is greater than 1, then test match
	            //e.g -> ["STATE", "COLLEGE"] or ["NEW", "YORK", "CITY"]
	            if (phraseWords.length > 1) {
	            	
	            	//initialize string with a space at the beginning of the first word and a space after it for testing
	            	//e.g -> " STATE "
	                String firstWordWithSpace = " " + phraseWords[0] + " ";
	                
	                //If the inputText has a word inside firstWordWithSpace
	                //And has a word that contains a match with the next value in our array
	                //Then add phrase to matched list
	                if (inputText.contains(firstWordWithSpace) && inputText.contains(phraseWords[1])) {
	                	
	                    matchedSlots.add(slotPhrase);
	                }
	            }
	        }
	     // Case 3: Filename matching for Target slot
	        if (slotListName.equals("Target") && matchedSlots.isEmpty()) {
	            for (String word : inputWords) {
	                if (word.matches(".*\\.(txt|log|sh|conf|csv|json|xml|md|py|java|cpp|c|rb|html|js)")) {
	                    matchedSlots.add(word);
	                    break;
	                }
	            }
	        }
	        
	    }
	    return matchedSlots;
	}
}
