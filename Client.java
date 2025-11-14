import java.io.*;
import java.net.Socket;

public class Client {
    private String host;
    private int port;
    private User user;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread receiverThread;
    private volatile boolean running;
    private MessageListener messageListener;

    public interface MessageListener {
        void onMessageReceived(Message message);
        void onConnectionClosed();
    }

    public Client(String host, int port, String username) {
        this.host = host;
        this.port = port;
        this.user = new User(username, host, port);
        this.running = false;
    }

    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }

    public boolean connect() {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            out.writeObject(user);
            out.flush();

            running = true;

            receiverThread = new Thread(this::receiveMessages);
            receiverThread.start();

            System.out.println("Connected to server at " + host + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect: " + e.getMessage());
            return false;
        }
    }

    private void receiveMessages() {
        try {
            while (running) {
                Object obj = in.readObject();
                if (obj instanceof Message) {
                    Message message = (Message) obj;

                    if (message.getType() == Message.MessageType.FILE) {
                        handleFileMessage(message);
                    }

                    if (messageListener != null) {
                        messageListener.onMessageReceived(message);
                    }
                }
            }
        } catch (EOFException e) {
            System.out.println("Connection closed by server");
        } catch (IOException | ClassNotFoundException e) {
            if (running) {
                System.err.println("Error receiving message: " + e.getMessage());
            }
        } finally {
            disconnect();
            if (messageListener != null) {
                messageListener.onConnectionClosed();
            }
        }
    }

    public void sendMessage(String content) {
        if (!running || out == null) {
            System.err.println("Not connected to server");
            return;
        }

        try {
            Message message = new Message(user.getUsername(), content, Message.MessageType.TEXT);
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Failed to send message: " + e.getMessage());
        }
    }

    public void sendFile(File file) {
        if (!running || out == null) {
            System.err.println("Not connected to server");
            return;
        }

        try {
            byte[] fileData = readFileToBytes(file);
            Message fileMessage = new Message(user.getUsername(), file.getName(), fileData);
            out.writeObject(fileMessage);
            out.flush();
            System.out.println("File sent: " + file.getName() + " (" + fileData.length + " bytes)");
        } catch (IOException e) {
            System.err.println("Failed to send file: " + e.getMessage());
        }
    }

    private byte[] readFileToBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }

    private void handleFileMessage(Message message) {
        if (message.getSender().equals(user.getUsername())) {
            return;
        }

        try {
            File receivedFilesDir = new File("received_files");
            if (!receivedFilesDir.exists()) {
                receivedFilesDir.mkdirs();
            }

            File outputFile = new File(receivedFilesDir, message.getFileName());
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                fos.write(message.getFileData());
            }
            System.out.println("File received and saved: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save received file: " + e.getMessage());
        }
    }

    public void disconnect() {
        running = false;

        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }

        if (receiverThread != null && receiverThread.isAlive()) {
            receiverThread.interrupt();
        }

        System.out.println("Disconnected from server");
    }

    public boolean isConnected() {
        return running && socket != null && socket.isConnected() && !socket.isClosed();
    }

    public User getUser() {
        return user;
    }
}
