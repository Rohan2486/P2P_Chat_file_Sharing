import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.*;

public class Server {
    private int port;
    private Set<ClientHandler> clients;
    private BlockingQueue<Message> messageQueue;
    private ExecutorService threadPool;
    private volatile boolean running;
    private ChatHistory chatHistory;

    public Server(int port) {
        this.port = port;
        this.clients = Collections.synchronizedSet(new HashSet<>());
        this.messageQueue = new LinkedBlockingQueue<>();
        this.threadPool = Executors.newCachedThreadPool();
        this.running = false;
        this.chatHistory = new ChatHistory();
    }

    public void start() {
        running = true;

        threadPool.execute(this::processMessages);

        threadPool.execute(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port)) {
                System.out.println("Server started on port " + port);

                while (running) {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                    clients.add(clientHandler);
                    threadPool.execute(clientHandler);
                    System.out.println("New client connected. Total clients: " + clients.size());
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Server error: " + e.getMessage());
                }
            }
        });
    }

    private void processMessages() {
        while (running) {
            try {
                Message message = messageQueue.poll(100, TimeUnit.MILLISECONDS);
                if (message != null) {
                    chatHistory.addMessage(message);
                    broadcast(message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void addMessage(Message message) {
        try {
            messageQueue.put(message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Failed to add message to queue: " + e.getMessage());
        }
    }

    public void broadcast(Message message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Client disconnected. Total clients: " + clients.size());
    }

    public void stop() {
        running = false;
        chatHistory.saveToFile();

        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.close();
            }
            clients.clear();
        }

        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("Server stopped");
    }

    public static void main(String[] args) {
        int port = 8888;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number. Using default: 8888");
            }
        }

        Server server = new Server(port);
        server.start();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Type 'quit' to stop the server");
        while (true) {
            String input = scanner.nextLine();
            if ("quit".equalsIgnoreCase(input.trim())) {
                server.stop();
                scanner.close();
                break;
            }
        }
    }
}
