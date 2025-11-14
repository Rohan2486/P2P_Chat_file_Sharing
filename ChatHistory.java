import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatHistory {
    private static final String HISTORY_FILE = "chat_history.txt";
    private List<Message> messages;
    private final Object lock = new Object();

    public ChatHistory() {
        this.messages = Collections.synchronizedList(new ArrayList<>());
        loadFromFile();
    }

    public void addMessage(Message message) {
        synchronized (lock) {
            messages.add(message);
        }
    }

    public List<Message> getMessages() {
        synchronized (lock) {
            return new ArrayList<>(messages);
        }
    }

    public void saveToFile() {
        synchronized (lock) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE))) {
                for (Message message : messages) {
                    writer.write(message.toString());
                    writer.newLine();
                }
                System.out.println("Chat history saved to " + HISTORY_FILE);
            } catch (IOException e) {
                System.err.println("Failed to save chat history: " + e.getMessage());
            }
        }
    }

    public void loadFromFile() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            System.out.println("No existing chat history found");
            return;
        }

        synchronized (lock) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                int count = 0;
                while ((line = reader.readLine()) != null) {
                    count++;
                }
                System.out.println("Loaded " + count + " messages from chat history");
            } catch (IOException e) {
                System.err.println("Failed to load chat history: " + e.getMessage());
            }
        }
    }

    public void clearHistory() {
        synchronized (lock) {
            messages.clear();
            File file = new File(HISTORY_FILE);
            if (file.exists()) {
                file.delete();
            }
        }
    }

    public int getMessageCount() {
        synchronized (lock) {
            return messages.size();
        }
    }
}
