import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // First message received from client is always their username
            out.println("Enter your username:");
            username = in.readLine();
            if (username == null || username.trim().isEmpty()) {
                username = "Anonymous_" + System.currentTimeMillis() % 1000;
            }
            
            System.out.println(username + " has joined.");
            ChatServer.broadcast("has joined the chat room!", this);

            String inputLine;
            // Read loop blocks until client sends a message or disconnects
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equalsIgnoreCase("/quit")) {
                    break;
                }
                ChatServer.broadcast(inputLine, this);
            }
        } catch (IOException e) {
            // Handles abrupt client disconnects (SocketException / Connection reset)
            System.err.println("Connection lost with " + username + " (" + e.getMessage() + ")");
        } finally {
            closeConnection();
        }
    }

    public String getUsername() {
        return username;
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void closeConnection() {
        ChatServer.removeClient(this);
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }
}