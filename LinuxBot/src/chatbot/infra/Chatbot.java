package chatbot.infra;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import chatbot.component.DomainClassifier;
import chatbot.component.LinuxCommandIntentClassifier;
import chatbot.component.HelpIntentClassifier;
import chatbot.component.SystemInfoIntentClassifier;
import chatbot.component.ExitIntentClassifier;
import chatbot.component.SlotFiller;
import chatbot.component.DialogueManager;

public class Chatbot {
	
	private String userName = "YOUR NAME HERE";
	private String botName = "BOT NAME HERE";
	private DomainClassifier nowDomainClassifier;
	private LinuxCommandIntentClassifier LinuxCommandIntentClassifier;
	private HelpIntentClassifier HelpIntentClassifier;
	private SystemInfoIntentClassifier SystemInfoIntentClassifier;
	private ExitIntentClassifier ExitIntentClassifier;
	private SlotFiller SlotFiller;
	private DialogueManager nowDialogueManager;
	
	
	public Chatbot(String userName, String botName) {
		
		this.userName = userName;
		this.botName = botName;
		this.nowDomainClassifier = new DomainClassifier();
		this.LinuxCommandIntentClassifier = new LinuxCommandIntentClassifier();
		this.HelpIntentClassifier = new HelpIntentClassifier();
		this.SystemInfoIntentClassifier = new SystemInfoIntentClassifier();
		this.ExitIntentClassifier = new ExitIntentClassifier();
		this.SlotFiller = new SlotFiller();
		this.nowDialogueManager = new DialogueManager();
		
	}
	
	/*
	 * Task 3: Add a response in Chatbot.java to respond to user message
	 * 
	 * Please modify the getResponse() method in the Chatbot class to respond
	 * to three or more different user messages meaningfully. I provided one
	 * example in the getResponse().
	 */
	
	public String getResponse(String nowInputText) {
		
		System.out.println("--------------");
	    System.out.println("User Message: "+nowInputText);
	    String nowDomain = nowDomainClassifier.getLabel(nowInputText);
	    System.out.println("Domain: "+nowDomain);
	    String nowIntent = "";
	    
	    Map<String, String> extractedSlotValues = SlotFiller.extractSlotValues(nowInputText);
	    
	    if(!nowDomain.equals("Other")) {//in-domain message
	    	if(nowDomain.equals("LinuxCommands")) {//LinuxCommands domain
	        	nowIntent = LinuxCommandIntentClassifier.getLabel(nowInputText);
	        }else if(nowDomain.equals("Help")) {//Help domain
	        	nowIntent = HelpIntentClassifier.getLabel(nowInputText);
	        
	        }else if(nowDomain.equals("SystemInfo")) {//SystemInfo domain
	        	nowIntent = SystemInfoIntentClassifier.getLabel(nowInputText);
	        
	        }else if(nowDomain.equals("Exit")) {//Exit domain
	        	nowIntent = ExitIntentClassifier.getLabel(nowInputText);
	        
	        }else {//this shouldn't happen
	        	System.err.println("Domain name is incorrect!");
	        	System.exit(1);
	        	return null;
	        }
	    }else {//out-of-domain message.
	        //return "This message is out of the domains of the chatbot.";
	    }
	    
	    /*
	    System.out.println("Intent: "+nowIntent);
	    String nowResponse = "Domain = "+nowDomain+"; Intent = "+nowIntent;
	    
	    nowResponse += slotTableToString(extractedSlotValues);
	    */
	    
	    String nextState = nowDialogueManager.getNextState(nowDomain, nowIntent, extractedSlotValues);
	    System.out.println("nextState: "+nextState);
	    String nowResponse = nowDialogueManager.executeStateAndGetResponse(nextState);
	    System.out.println("nowResponse: "+nowResponse);
	    
	    return nowResponse;
	    
		
	}
	
	/*
	 * Method slotTableToString() is added for Assignment 1-3
	 * 
	 * [Input]
	 * A Hash table returned by extractSlotValues() in
	 * SlotFiller.java
	 * 
	 * [Output]
	 * A string that list all the extracted slot values
	 * 
	 */
	private String slotTableToString(Map<String, String> extractedSlotValues) {
	    String result = " (";		
	    for(String nowKey: extractedSlotValues.keySet()) {
	        String nowValue = extractedSlotValues.get(nowKey);
	        System.out.println(nowKey+"="+nowValue);
	        result += nowKey+"="+nowValue+"; ";
	    }
	    result += ")";
	    return result;	
	}
	
	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getBotName() {
		return botName;
	}

	public void setBotName(String botName) {
		this.botName = botName;
	}

	
	
	

}
