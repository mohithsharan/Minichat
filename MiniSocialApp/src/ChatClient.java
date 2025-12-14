import java.io.*;
import java.net.*;
import java.util.*;

public class ChatClient {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private String username;
    private ChatListener listener;
    private Thread receiveThread;

    public interface ChatListener {
        void onMessageReceived(String from, String message);
        void onUserListUpdated(List<String> users);
    }

    public ChatClient(String username, ChatListener listener) {
        this.username = username;
        this.listener = listener;
        
        try {
            socket = new Socket("localhost", 12345);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);
            
            // Send username to server
            output.println("JOIN:" + username);
            
            // Start receiving messages
            receiveThread = new Thread(this::receiveMessages);
            receiveThread.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void receiveMessages() {
        try {
            String message;
            while ((message = input.readLine()) != null) {
                if (message.startsWith("USERS:")) {
                    // Handle user list update
                    String[] parts = message.substring(6).split(",");
                    List<String> users = Arrays.asList(parts);
                    if (listener != null) {
                        listener.onUserListUpdated(users);
                    }
                } else if (message.startsWith("MSG:")) {
                    // Handle chat message
                    String[] parts = message.substring(4).split(":", 2);
                    if (parts.length == 2 && listener != null) {
                        listener.onMessageReceived(parts[0], parts[1]);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String recipient, String message) {
        if (output != null) {
            output.println("MSG:" + recipient + ":" + message);
        }
    }

    public void disconnect() {
        try {
            if (receiveThread != null) {
                receiveThread.interrupt();
            }
            if (output != null) {
                output.println("QUIT:" + username);
                output.close();
            }
            if (input != null) input.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
