package chatbot.component;

import java.util.Hashtable;
import java.util.List;
import java.util.Random;

public class DialogueStateTable {

	public DialogueStateTable() {
		
	}
	
	//Dialogue cases to respond based on what the user inputs to the chat
	public static String execute(String dialogueStateName, List<Hashtable<String, String>> slotHistory) {
		
		String response = "I am not sure. Could you say more?";
		
		//Each slot value we have stored as its own variable with the helper method of getLatestSlotValueByKey
		String command = getLatestSlotValueByKey("Command", slotHistory);
	    String flag = getLatestSlotValueByKey("Flag", slotHistory);
	    String target = getLatestSlotValueByKey("Target", slotHistory);
	    String fileType = getLatestSlotValueByKey("FileType", slotHistory);
	    String searchPattern = getLatestSlotValueByKey("SearchPattern", slotHistory);
	    String action = getLatestSlotValueByKey("Action", slotHistory);
	    String destination = getLatestSlotValueByKey("Destination", slotHistory);
		
	    switch (dialogueStateName) {
        case "GREETING":
            String[] greetings = {
                "Hello! How can I assist you with Linux commands?",
                "Hi there! Ask me anything about Linux.",
                "Hey! Ready to explore some commands?"
            };
            Random r = new Random();        
		    int randomNumber = r.nextInt(greetings.length);
		    response = greetings[randomNumber];	  
            break;

        case "CHIT-CHAT":
            response = "I'm here to help with Linux. Try asking me about listing files, deleting something, or moving files.";
            break;

        case "GOODBYE":
            response = "Goodbye! Let me know if you need help with Linux again.";
            break;

        //ASK States
        case "ASK-TARGET":
            response = "What are you trying to work with — files, folders, or both?";
            break;

        case "ASK-FLAG":
            response = "Do you want to include any options like hidden files (-a) or long format (-l)?";
            break;

        case "ASK-PATTERN":
            response = "What pattern or keyword are you searching for?";
            break;

        case "ASK-FILETYPE":
            response = "What type of file are you looking for? (.txt, .log, etc.)";
            break;

        case "ASK-FILE-NAME":
            response = "What is the name of the file or folder you're referring to?";
            break;

        case "ASK-DESTINATION":
            response = "Where would you like it to go — home, downloads, or somewhere else?";
            break;

        case "ASK-DELETE-TARGET":
            response = "What would you like to delete?";
            break;

        case "ASK-DELETE-RECURSIVE":
            response = "Do you want to delete everything inside too? If so, you'll need the -r flag.";
            break;
        case "ASK-FOLDER-LOCATION":
            response = "Do you want to create it in your current directory or somewhere else";
            break;
        case "ASK-FOLDER-NAME":
            response = "What would you like to call the new folder?";
            break;

        //ANSWER States
        case "ANSWER-LIST-FILES":
            if ("-a".equals(flag)) {
                response = "Use `ls -a` to list all files, including hidden ones.";
            } else if ("-1".equals(flag) && "files".equals(target)) {
                response = "Use `ls -1` to list file names in a single column.";
            } else {
                response = "Use `ls` to list files. You can add options like `-a` for hidden files or `-l` for detailed view.";
            }
            break;

        case "ANSWER-SEARCH-FILES":
            response = "Use `find . -iname \"*" + searchPattern + "*" + target + "\"` to search for files.";
            break;
        case "ANSWER-COPY-FILES":
            response = "Use `cp " + target + " ~/" + destination + "` to copy your file.";
            break;
        case "ANSWER-CREATE-FOLDER":
            response = "Use `mkdir " + target + "` to create a new folder" +
                       (destination.equals("unknown") ? "." : " in " + destination + ".");
            break;

        case "ANSWER-MOVE-FILES":
            response = "Use `mv " + target + " " + destination + "` to move your file.";
            break;

        case "ANSWER-DELETE-FILES":
            if ("-r".equals(flag)) {
                response = "Use `rm -r " + target + "` to delete a folder and its contents.";
            } else {
                response = "Use `rm " + target + "` to delete the file.";
            }
            break;

        case "ANSWER-HELP":
            response = "Sure! Try asking: 'How do I copy a file?' or 'What's the command to list hidden files?'.";
            break;

        case "ANSWER-SYSTEM-INFO":
            response = "The terminal is your interface to Linux. You can check your kernel using `uname -r`, or explore other system info with `neofetch` if installed.";
            break;

        default:
            System.err.println("Invalid dialogueStateName: " + dialogueStateName);
    		System.exit(1);
    		//throw new IllegalArgumentException("Invalid dialogueStateName: " + dialogueStateName);
        		
		}
		
		return response;
		
	}
	//Helper method to get the latest slot value based on user input and history
	private static String getLatestSlotValueByKey(String key, List<Hashtable<String, String>> slotHistory) {
		
		//Loop through the slotHistory backwards to check the latest slot value
	    for(int i = slotHistory.size() - 1; i >= 0; i--){
	    	
	    	//Get the current table of slots starting our our index
	        Hashtable<String, String> nowSlotValues = slotHistory.get(i);
	        
	        //Verify if the table of our current slot of i, contains the matching key of a user input
	        //And its not null and is not an empty string
	        //If successful get the latest value
	        if(nowSlotValues.containsKey(key) && nowSlotValues.get(key) != null && !nowSlotValues.get(key).isEmpty()) {
	            return nowSlotValues.get(key);
	        }
	    }
	    
	    //If nothing matches then return unknown
	    //This should never output, if it does then something went terrible wrong
	    return "unknown";
	}
	
	
	
}
