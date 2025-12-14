import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static Map<String, PrintWriter> clients = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Chat server started...");
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            while (true) {
                new ClientHandler(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void broadcastUserList() {
        String userList = String.join(",", clients.keySet());
        synchronized (clients) {
            for (PrintWriter writer : clients.values()) {
                writer.println("USERS:" + userList);
            }
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter output;
        private BufferedReader input;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                output = new PrintWriter(socket.getOutputStream(), true);

                String message;
                while ((message = input.readLine()) != null) {
                    if (message.startsWith("JOIN:")) {
                        username = message.substring(5);
                        synchronized (clients) {
                            clients.put(username, output);
                        }
                        System.out.println("User joined: " + username);
                        broadcastUserList();
                    } else if (message.startsWith("MSG:")) {
                        String[] parts = message.substring(4).split(":", 2);
                        if (parts.length == 2) {
                            String recipient = parts[0];
                            String content = parts[1];
                            synchronized (clients) {
                                PrintWriter recipientWriter = clients.get(recipient);
                                if (recipientWriter != null) {
                                    recipientWriter.println("MSG:" + username + ":" + content);
                                }
                            }
                        }
                    } else if (message.startsWith("QUIT:")) {
                        break;
                    }
                }
            } catch (IOException e) {
                System.out.println("Error handling client: " + e.getMessage());
            } finally {
                if (username != null) {
                    synchronized (clients) {
                        clients.remove(username);
                    }
                    broadcastUserList();
                }
                try {
                    socket.close();
                } catch (IOException e) { }
            }
        }
    }
}
