import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final int PORT = 12345;
    // Thread-safe list to handle concurrent joins/leaves
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        System.out.println("Chat Server started on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getRemoteSocketAddress());
                
                ClientHandler clientHandler = new ClientHandler(socket);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Server exception: " + e.getMessage());
        }
    }

    // Broadcast to all or route private messages
    public static void broadcast(String message, ClientHandler sender) {
        if (message.startsWith("@")) {
            // Private messaging logic: @Username message
            int firstSpace = message.indexOf(" ");
            if (firstSpace != -1) {
                String targetUser = message.substring(1, firstSpace);
                String privateMsg = message.substring(firstSpace + 1);
                
                boolean found = false;
                for (ClientHandler client : clients) {
                    if (client.getUsername().equalsIgnoreCase(targetUser)) {
                        client.sendMessage("[Private from " + sender.getUsername() + "]: " + privateMsg);
                        sender.sendMessage("[Private to " + targetUser + "]: " + privateMsg);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    sender.sendMessage("Server: User '" + targetUser + "' not found.");
                }
                return;
            }
        }

        // Public Broadcast
        for (ClientHandler client : clients) {
            if (client != sender) { // Don't echo back to the sender
                client.sendMessage(sender.getUsername() + ": " + message);
            }
        }
    }

    public static void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        System.out.println(clientHandler.getUsername() + " has left the chat.");
        broadcast("has left the chat room.", clientHandler);
    }
}