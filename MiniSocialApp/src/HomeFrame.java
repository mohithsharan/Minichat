import java.awt.*;
import java.util.List;
import javax.swing.*;

public class HomeFrame extends JFrame implements ChatClient.ChatListener {
    private String username;
    private ChatClient client;
    private DefaultListModel<String> userListModel;
    private JTextArea chatArea;
    private JTextField chatInput;
    private JTextArea postArea;
    private DefaultListModel<String> postListModel;

    public HomeFrame(String username) {
        this.username = username;
        setTitle("Mini Social App - " + username);
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use tabbed layout: one tab for Posts, one for Chat
        JTabbedPane tabs = new JTabbedPane();

        // === POSTS TAB ===
        JPanel postPanel = new JPanel(new BorderLayout(10, 10));

        // Post input area
        postArea = new JTextArea(3, 30);
        JButton postButton = new JButton("Post");

        // List of posts
        postListModel = new DefaultListModel<>();
        JList<String> postList = new JList<>(postListModel);

        postButton.addActionListener(e -> {
            String content = postArea.getText().trim();
            if (!content.isEmpty()) {
                postListModel.addElement(username + ": " + content);
                postArea.setText("");
            }
        });

        JPanel postInputPanel = new JPanel(new BorderLayout());
        postInputPanel.add(new JScrollPane(postArea), BorderLayout.CENTER);
        postInputPanel.add(postButton, BorderLayout.EAST);

        postPanel.add(postInputPanel, BorderLayout.NORTH);
        postPanel.add(new JScrollPane(postList), BorderLayout.CENTER);

        tabs.addTab("Posts", postPanel);

        // === CHAT TAB ===
        JPanel chatPanel = new JPanel(new BorderLayout(10, 10));

        // Left: list of online users
        userListModel = new DefaultListModel<>();
        JList<String> userList = new JList<>(userListModel);
        userList.setPreferredSize(new Dimension(150, 0));
        chatPanel.add(new JScrollPane(userList), BorderLayout.WEST);

        // Center: chat messages
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        // Bottom: message input
        JPanel inputPanel = new JPanel(new BorderLayout());
        chatInput = new JTextField();
        JButton sendButton = new JButton("Send");

        inputPanel.add(chatInput, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> {
            String recipient = userList.getSelectedValue();
            String msg = chatInput.getText().trim();
            if (recipient != null && !msg.isEmpty()) {
                client.sendMessage(recipient, msg);
                chatArea.append("You to " + recipient + ": " + msg + "\n");
                chatInput.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Select a user and type a message!");
            }
        });

        tabs.addTab("Chat", chatPanel);

        // Add both tabs to main frame
        add(tabs);

        // Connect chat client
        client = new ChatClient(username, this);
    }

    // === Chat listener callbacks ===
    @Override
    public void onMessageReceived(String from, String message) {
        SwingUtilities.invokeLater(() -> chatArea.append(from + ": " + message + "\n"));
    }

    @Override
    public void onUserListUpdated(List<String> users) {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            for (String user : users) {
                if (!user.equals(username)) {
                    userListModel.addElement(user);
                }
            }
        });
    }
}
