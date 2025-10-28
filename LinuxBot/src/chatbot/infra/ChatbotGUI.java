package chatbot.infra;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import java.awt.Font;

import chatbot.infra.Chatbot;

public class ChatbotGUI extends JFrame {

	static private Chatbot nowChatbot;
	
	static private JFrame nowGUIFrame;
	
	static private JTextField inputTextBox;
	static private JTextPane chatHistoryPane;
	static private JScrollPane scroll;
	
	static private JButton psuButton;
	
	public ChatbotGUI(Chatbot nowChatbot) {
		
		this.nowChatbot = nowChatbot;
		
		/*
		 * Task 1: Make the interface prettier!
		 * 
		 * As you can see, this graphical interface (GUI) is not pretty. Please
		 * modify the following codes to move the components around or change
		 * their appearances, such as color or size, to make the interface
		 * looks nicer. Please explain what you did in your video.
		 */
		
		//create the frame of chatbot
		//Passed in the BorderLayout() function to remove the task of manually setting each component in the layout
		//Commented out setVisible as it won't function correctly once BorderLayout is passed in, moved to end of class to get final result
		nowGUIFrame = new JFrame();
		nowGUIFrame.setDefaultCloseOperation(EXIT_ON_CLOSE);
		//nowGUIFrame.setVisible(true);
		nowGUIFrame.setResizable(false);
		nowGUIFrame.setLayout(new BorderLayout());
		nowGUIFrame.setSize(600, 600);
		nowGUIFrame.setTitle("Terminal -  "+nowChatbot.getBotName()+"");
		
		//create JTextPane
		//Commented out the add, size, & location to format chatbot differently using borderLayout
		//Create setFocusable(false) to prevent writing in the chatHistoryPane
		//Implemented the scroll bar to the panel and added to the center of the chatHistoryPane window to focus the window in the center
		chatHistoryPane = new JTextPane();
		chatHistoryPane.setFocusable(false);
		chatHistoryPane.setBackground(Color.BLACK); // terminal black
        chatHistoryPane.setForeground(Color.GREEN);  // fallback text color
		scroll = new JScrollPane(chatHistoryPane);
		nowGUIFrame.add(scroll, BorderLayout.CENTER);
		//nowGUIFrame.add(chatHistoryPane);
		//chatHistoryPane.setSize(500, 400);
		//chatHistoryPane.setLocation(2, 2);
		
		//create JTextField
		//Removed the add, size & location to set the text field somewhere differently on the page
		//Hardcoded the text field to be 40 columns long
		inputTextBox = new JTextField(40);
		inputTextBox.setBackground(Color.DARK_GRAY);
        inputTextBox.setForeground(Color.CYAN);
        inputTextBox.setCaretColor(Color.CYAN);
        inputTextBox.setFont(new Font("Monospaced", Font.BOLD, 14));
		//nowGUIFrame.add(inputTextBox);
		//inputTextBox.setSize(540, 30);
		//inputTextBox.setLocation(2, 410);
		inputTextBox.addActionListener(new InputTextListener(inputTextBox, chatHistoryPane, this));
		
		/* Task 2: Connect the "Send" button to the chatbot and show the
		 * response on the chat pane
		 * 
		 * For now, when the user clicks the "Send" button, the GUI only shows
		 * a message "Send" to the chat pane. Please modify the
		 * actionPerformed() method in the ButtonListener class so that the
		 * code will execute the following three steps each time the button
		 * is clicked:
		 *     (1) Pass the message that the user typed in the input box (i.e.,
		 *         the "user message") to the chatbot and receive its response
		 *         (i.e., the "bot response").
		 *     (2) Display "[USER NAME]: [user message]" in the chat pane.
		 *     (3) Display "[BOT NAME]: [bot response]" in the chat pane.
		 *     
		 * [Hint] You can take a look at the actionPerformed() in the
		 * InputTextListener class.
		 */
		
		//create JButton
		//Removed the add & set bounds to format the button differently on the page
		//Set a color for the button, CYAN was the most pleasing I could find
		psuButton = new JButton("Send");
        psuButton.setBackground(new Color(0, 128, 0)); // deep green
        psuButton.setForeground(Color.WHITE);
        psuButton.addActionListener(new ButtonListener(inputTextBox, chatHistoryPane, this));
		
		//Set Input fields on the window
		//Created a separate panel to group the input fields and using FlowLayout to format them horizontally in a row
		//Added my input fields to the panel, inputTextBox & psuButton
		//Added the inputPanel to the GUIFrame and set it at the bottom of the border or south
		JPanel inputPanel = new JPanel(new FlowLayout());
		inputPanel.setBackground(Color.BLACK);
        inputPanel.add(inputTextBox);
        inputPanel.add(psuButton);
        nowGUIFrame.add(inputPanel, BorderLayout.SOUTH);
        
        //Make the GUIFrame Visible to properly display the chatbot new design
        nowGUIFrame.setVisible(true);
			
	}

	public ChatbotGUI() {
		
	}
	
	public Chatbot getChatbot() {
		return nowChatbot;
	}
	
	public static void appendToPane(JTextPane nowPane, String senderName, String message, Color color) {
	    String prefix = senderName.equals(nowChatbot.getUserName()) ? senderName + ":~$ " : senderName + ":~$ ";
	    String nowMsg = prefix + message + "\n";

	    StyleContext sc = StyleContext.getDefaultStyleContext();
	    AttributeSet aset = sc.addAttribute(SimpleAttributeSet.EMPTY, StyleConstants.Foreground, color);
	    aset = sc.addAttribute(aset, StyleConstants.FontFamily, "Monospaced");
	    aset = sc.addAttribute(aset, StyleConstants.FontSize, 14);
	    aset = sc.addAttribute(aset, StyleConstants.Background, Color.BLACK); // ensure bg stays black

	    int len = nowPane.getDocument().getLength();
	    nowPane.setCaretPosition(len);
	    nowPane.setCharacterAttributes(aset, false);
	    nowPane.replaceSelection(nowMsg);
	}

class ButtonListener implements ActionListener{
	
	private ChatbotGUI chatbotUtil;
	private JTextField nowInputTextBox;
	
	//private JTextField nowInputTextBox;
	private JTextPane nowChatHistoryPane;
	
	public ButtonListener(JTextField inputTextBox, JTextPane chatHistoryPane, ChatbotGUI chatbotUtil) {
		this.chatbotUtil = chatbotUtil;
		nowInputTextBox = inputTextBox;
		nowChatHistoryPane = chatHistoryPane;
		//nowUserName = userName;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		//Old response
		//ChatbotGUI.appendToPane(nowChatHistoryPane, chatbotUtil.getChatbot().getUserName(), "Send", Color.BLUE);
		
		//Updated response
		String nowInputText = nowInputTextBox.getText();
		ChatbotGUI.appendToPane(nowChatHistoryPane, chatbotUtil.getChatbot().getUserName(), nowInputText, Color.RED);
		
		String nowChatbotResponse = chatbotUtil.getChatbot().getResponse(nowInputText);
		ChatbotGUI.appendToPane(nowChatHistoryPane, chatbotUtil.getChatbot().getBotName(), nowChatbotResponse, Color.RED);
		
		
		//Reset text box. You can keep this line of code here. 
		nowInputTextBox.setText("");
		
	}
	
}

class InputTextListener implements ActionListener{
	
	private ChatbotGUI chatbotUtil;
	
	private JTextField nowInputTextBox;
	private JTextPane nowChatHistoryPane;
	
	public InputTextListener(JTextField inputTextBox, JTextPane chatHistoryPane, ChatbotGUI chatbotUtil) {
		this.chatbotUtil = chatbotUtil;
		nowInputTextBox = inputTextBox;
		nowChatHistoryPane = chatHistoryPane;
		//nowUserName = userName;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		String nowInputText = nowInputTextBox.getText();
		ChatbotGUI.appendToPane(nowChatHistoryPane, chatbotUtil.getChatbot().getUserName(), nowInputText, Color.CYAN);
		
		String nowChatbotResponse = chatbotUtil.getChatbot().getResponse(nowInputText);
		ChatbotGUI.appendToPane(nowChatHistoryPane, chatbotUtil.getChatbot().getBotName(), nowChatbotResponse, Color.GREEN);
		
		nowInputTextBox.setText("");
		
	}
		

}
}

