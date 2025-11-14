import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private Server server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private User user;
    private volatile boolean running;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.running = true;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            Object firstMessage = in.readObject();
            if (firstMessage instanceof User) {
                user = (User) firstMessage;
                System.out.println("User registered: " + user.getUsername());

                Message joinMessage = new Message("SYSTEM",
                        user.getUsername() + " joined the chat",
                        Message.MessageType.USER_JOIN);
                server.addMessage(joinMessage);

                while (running) {
                    Object obj = in.readObject();
                    if (obj instanceof Message) {
                        Message message = (Message) obj;
                        System.out.println("Received: " + message);
                        server.addMessage(message);
                    }
                }
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected: " + (user != null ? user.getUsername() : "Unknown"));
        } catch (IOException | ClassNotFoundException e) {
            if (running) {
                System.err.println("ClientHandler error: " + e.getMessage());
            }
        } finally {
            close();
        }
    }

    public synchronized void sendMessage(Message message) {
        try {
            if (out != null && running) {
                out.writeObject(message);
                out.flush();
            }
        } catch (IOException e) {
            System.err.println("Error sending message to " +
                    (user != null ? user.getUsername() : "client") + ": " + e.getMessage());
            close();
        }
    }

    public void close() {
        running = false;

        if (user != null) {
            Message leaveMessage = new Message("SYSTEM",
                    user.getUsername() + " left the chat",
                    Message.MessageType.USER_LEAVE);
            server.addMessage(leaveMessage);
        }

        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }

        server.removeClient(this);
    }

    public User getUser() {
        return user;
    }
}
