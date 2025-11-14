import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class ChatGUI extends Frame implements Client.MessageListener {
    private TextArea chatArea;
    private TextField messageField;
    private Button sendButton;
    private Button fileButton;
    private Button connectButton;
    private TextField usernameField;
    private TextField hostField;
    private TextField portField;
    private Panel connectionPanel;
    private Panel chatPanel;
    private Client client;

    public ChatGUI() {
        setTitle("P2P Chat & File Sharing");
        setSize(600, 500);
        setLayout(new BorderLayout());

        createConnectionPanel();
        createChatPanel();

        add(connectionPanel, BorderLayout.NORTH);
        add(chatPanel, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (client != null && client.isConnected()) {
                    client.disconnect();
                }
                dispose();
                System.exit(0);
            }
        });

        setVisible(true);
    }

    private void createConnectionPanel() {
        connectionPanel = new Panel();
        connectionPanel.setLayout(new FlowLayout());

        connectionPanel.add(new Label("Username:"));
        usernameField = new TextField("User" + System.currentTimeMillis() % 1000, 10);
        connectionPanel.add(usernameField);

        connectionPanel.add(new Label("Host:"));
        hostField = new TextField("localhost", 10);
        connectionPanel.add(hostField);

        connectionPanel.add(new Label("Port:"));
        portField = new TextField("8888", 5);
        connectionPanel.add(portField);

        connectButton = new Button("Connect");
        connectButton.addActionListener(e -> toggleConnection());
        connectionPanel.add(connectButton);
    }

    private void createChatPanel() {
        chatPanel = new Panel();
        chatPanel.setLayout(new BorderLayout());

        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        chatPanel.add(chatArea, BorderLayout.CENTER);

        Panel inputPanel = new Panel();
        inputPanel.setLayout(new BorderLayout());

        messageField = new TextField();
        messageField.setEnabled(false);
        messageField.addActionListener(e -> sendMessage());
        inputPanel.add(messageField, BorderLayout.CENTER);

        Panel buttonPanel = new Panel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        sendButton = new Button("Send");
        sendButton.setEnabled(false);
        sendButton.addActionListener(e -> sendMessage());
        buttonPanel.add(sendButton);

        fileButton = new Button("Send File");
        fileButton.setEnabled(false);
        fileButton.addActionListener(e -> selectAndSendFile());
        buttonPanel.add(fileButton);

        inputPanel.add(buttonPanel, BorderLayout.EAST);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);
    }

    private void toggleConnection() {
        if (client == null || !client.isConnected()) {
            connect();
        } else {
            disconnect();
        }
    }

    private void connect() {
        String username = usernameField.getText().trim();
        String host = hostField.getText().trim();
        String portText = portField.getText().trim();

        if (username.isEmpty()) {
            appendMessage("Please enter a username");
            return;
        }

        try {
            int port = Integer.parseInt(portText);
            client = new Client(host, port, username);
            client.setMessageListener(this);

            if (client.connect()) {
                connectButton.setLabel("Disconnect");
                messageField.setEnabled(true);
                sendButton.setEnabled(true);
                fileButton.setEnabled(true);
                usernameField.setEnabled(false);
                hostField.setEnabled(false);
                portField.setEnabled(false);
                appendMessage("Connected to server as " + username);
            } else {
                appendMessage("Failed to connect to server");
            }
        } catch (NumberFormatException e) {
            appendMessage("Invalid port number");
        }
    }

    private void disconnect() {
        if (client != null) {
            client.disconnect();
            client = null;
        }
        connectButton.setLabel("Connect");
        messageField.setEnabled(false);
        sendButton.setEnabled(false);
        fileButton.setEnabled(false);
        usernameField.setEnabled(true);
        hostField.setEnabled(true);
        portField.setEnabled(true);
        appendMessage("Disconnected from server");
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (message.isEmpty()) {
            return;
        }

        if (client != null && client.isConnected()) {
            client.sendMessage(message);
            messageField.setText("");
        } else {
            appendMessage("Not connected to server");
        }
    }

    private void selectAndSendFile() {
        FileDialog fileDialog = new FileDialog(this, "Select File to Send", FileDialog.LOAD);
        fileDialog.setVisible(true);

        String directory = fileDialog.getDirectory();
        String filename = fileDialog.getFile();

        if (directory != null && filename != null) {
            File file = new File(directory, filename);
            if (file.exists() && file.isFile()) {
                if (client != null && client.isConnected()) {
                    client.sendFile(file);
                    appendMessage("Sending file: " + filename);
                } else {
                    appendMessage("Not connected to server");
                }
            }
        }
    }

    private void appendMessage(String message) {
        chatArea.append(message + "\n");
        chatArea.setCaretPosition(chatArea.getText().length());
    }

    @Override
    public void onMessageReceived(Message message) {
        EventQueue.invokeLater(() -> {
            appendMessage(message.toString());
        });
    }

    @Override
    public void onConnectionClosed() {
        EventQueue.invokeLater(() -> {
            appendMessage("Connection to server lost");
            disconnect();
        });
    }

    public static void main(String[] args) {
        new ChatGUI();
    }
}
