package chatbot.component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

public class DialogueManager {
	
	private List<String> dialogueStateHistory;
	
	private List<String> domainHistory;
	private List<String> intentHistory;
	private List<Hashtable<String, String>> slotHistory;
	
	public DialogueManager() {
		
		this.dialogueStateHistory = new ArrayList<String>();
		dialogueStateHistory.add("START-STATE");
		
		this.domainHistory = new ArrayList<String>();
		domainHistory.add("StartDomain");
		
		this.intentHistory = new ArrayList<String>();
		intentHistory.add("StartIntent");
		
		this.slotHistory = new ArrayList<Hashtable<String, String>>();
		slotHistory.add(new Hashtable<String, String>());
		
		
	}
	
	public String getNextState(String nowDomain, String nowIntent, Map<String, String> extractedSlotValues) {
	    System.out.println("------------ Dialogue Management Log---------------------");
	    System.out.println("Dialogue State BEFORE Message:" + dialogueStateHistory.get(dialogueStateHistory.size() - 1));

	    //Add our current domain to the history
	    domainHistory.add(nowDomain);
	    
	    //Initialize the current intent or last intent that was processed into the chat
	    String lastIntent = intentHistory.get(intentHistory.size() - 1);

	    //If our intent is either null or empty set to other for tracking purposes 
	    if (nowIntent == null || nowIntent.isEmpty()) {
	        nowIntent = "Other";
	    }
	    //Add our current intent to the intent history
	    intentHistory.add(nowIntent);

	    //If our intent does not equal Other and does not match the last intent
	    //Clear out slot history and reset, this avoids assuming we are working on the same intent as before
	    if (!nowIntent.equals("Other") && !lastIntent.equals(nowIntent)) {
	        slotHistory.clear();
	        slotHistory.add(new Hashtable<>());
	    }

	    //Update our latestSlots with the new extracted values
	    Hashtable<String, String> latestSlots = new Hashtable<>();
	    
	    //If slot history is not empty, then copy them and hold on them
	    if (!slotHistory.isEmpty()) {
	        latestSlots.putAll(slotHistory.get(slotHistory.size() - 1));
	    }

	    //For any conflicting value remove them from the slot
	    //This is done in the case of similar slots having the same meaning
	    //Only in the cases of RelativeDate and DayOfWeek because they could mean the same thing
	    for (String key : extractedSlotValues.keySet()) {
	    	
	        //Update the slot with the latest value
	        latestSlots.put(key, extractedSlotValues.get(key));
	    }
	    
	    //If slotHistory is empty then add the latestSlots to the history
	    //Else just update the history starting from the end onwards
	    if (slotHistory.isEmpty()){
	    	
	        slotHistory.add(latestSlots);
	    } else {
	    	
	        slotHistory.set(slotHistory.size() - 1, latestSlots);
	    }

	    //Calculate the next dialogue state and record it
	    String nowNextStateLabel = calculateNextState();
	    dialogueStateHistory.add(nowNextStateLabel);

	    //return our dialogue state
	    return nowNextStateLabel;
	}
			

	/*
	 * Task: Use all the information (including dialogueStateHistory, domainHistory,
	 * intentHistory, and slotHistory) to decide the next dialogue state.  
	 * 
	 */
	private String calculateNextState() {
		
	    String latestIntent = getLatestNonNullIntent();

	    switch (latestIntent) {
        case "ListFiles":
            if (!hasSlotValue("Target")) return "ASK-TARGET";
            if (!hasSlotValue("Flag")) return "ASK-FLAG";
            return "ANSWER-LIST-FILES";

        case "SearchFiles":
        	if (!hasSlotValue("FileType")) return "ASK-FILETYPE";
            if (!hasSlotValue("SearchPattern")) return "ASK-PATTERN";
            return "ANSWER-SEARCH-FILES";

        case "CreateFolder":
        	if (!hasSlotValue("Destination")) return "ASK-FOLDER-LOCATION";
            if (!hasSlotValue("Target")) return "ASK-FOLDER-NAME";
            return "ANSWER-CREATE-FOLDER";
        case "CopyFiles":
            if (!hasSlotValue("Target")) return "ASK-TARGET";
            if (!hasSlotValue("Destination")) return "ASK-DESTINATION";
            return "ANSWER-COPY-FILES";
        case "MoveFiles":
            if (!hasSlotValue("Target")) return "ASK-FILE-NAME";
            if (!hasSlotValue("Destination")) return "ASK-DESTINATION";
            return "ANSWER-MOVE-FILES";

        case "DeleteFiles":
            if (!hasSlotValue("Target")) return "ASK-DELETE-TARGET";
            if (!hasSlotValue("Flag")) return "ASK-DELETE-RECURSIVE";
            return "ANSWER-DELETE-FILES";

        case "RequestHelp":
            return "ANSWER-HELP";

        case "WhatIsKernel":
            return "ANSWER-SYSTEM-INFO";

        case "Quit":
            return "GOODBYE";

        case "Other":
            return "CHIT-CHAT";

        case "StartIntent":
            return (dialogueStateHistory.size() > 1) ? "CHIT-CHAT" : "GREETING";

        default:
            System.err.println("Invalid intent detected: " + latestIntent);
            return "CHIT-CHAT";
	    }
	}

	//Helper method to determine if the slot value or key is filled
	private boolean hasSlotValue(String key) {
		
		//Loop through each set of slots in the slotHistory variable
	    for(Hashtable<String, String> nowSlotValues: slotHistory) {
	    	
	    	//If our slot value is not null and not an empty then return true meaning a value was found
	    	//That matches our slot values
	        if(nowSlotValues.get(key) != null && !nowSlotValues.get(key).trim().isEmpty()) {
	            return true;
	        }
	    }
	    
	    //Only return if no slot value matches
	    return false;
	}

	//Helper method to get the latest non null intent
	private String getLatestNonNullIntent() {
		
		//Loop through the intent history starting at the end
		for(int i=intentHistory.size()-1;i>=0;i--) {
			
			//If our intent history value is not null and does not equal other
			//Then return the intentHistory at this index
			if(intentHistory.get(i)!=null&&!intentHistory.get(i).equals("Other")) {
				return intentHistory.get(i);
			}
		
		}
		
		//Return other if not intent matches
		return "Other";
	}

	public String executeStateAndGetResponse(String nextState) {
		return DialogueStateTable.execute(nextState, slotHistory);
	}
	
	
	
	
	

}

