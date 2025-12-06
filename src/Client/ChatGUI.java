package Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ChatGUI extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JTextField serverField;
    private JTextField portField;
    private JTextField usernameField;
    private JButton connectButton;
    private JLabel statusLabel;
    private ChatClient client;

    public ChatGUI() {
        createGUI();
    }

    private void createGUI() {
        setTitle("Java Chat Client");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Top panel - Connection settings
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBorder(BorderFactory.createTitledBorder("Connection Settings"));

        // Row 1: Server, Port, Username
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Server:"));
        serverField = new JTextField("localhost", 10);
        row1.add(serverField);

        row1.add(new JLabel("Port:"));
        portField = new JTextField("12345", 5);
        row1.add(portField);

        row1.add(new JLabel("Username:"));
        usernameField = new JTextField("User" + (int) (Math.random() * 1000), 10);
        row1.add(usernameField);

        // Row 2: Connect button and status
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        connectButton = new JButton("Connect");
        connectButton.addActionListener(e -> connectToServer());
        row2.add(connectButton);

        JButton disconnectButton = new JButton("Disconnect");
        disconnectButton.addActionListener(e -> disconnectFromServer());
        disconnectButton.setEnabled(false);
        row2.add(disconnectButton);

        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setForeground(Color.RED);
        row2.add(statusLabel);

        topPanel.add(row1);
        topPanel.add(row2);

        // Chat area (middle)
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setBorder(BorderFactory.createTitledBorder("Chat Messages"));

        // Bottom panel - Message input
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Send Message"));

        messageField = new JTextField();
        messageField.setEnabled(false);
        messageField.addActionListener(e -> sendMessage());

        sendButton = new JButton("Send");
        sendButton.setEnabled(false);
        sendButton.addActionListener(e -> sendMessage());

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        // Quick command buttons
        JPanel commandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] commands = { "/help", "/users", "/status" };
        for (String cmd : commands) {
            JButton cmdBtn = new JButton(cmd);
            cmdBtn.addActionListener(e -> {
                messageField.setText(cmd + " ");
                messageField.requestFocus();
            });
            commandPanel.add(cmdBtn);
        }
        bottomPanel.add(commandPanel, BorderLayout.NORTH);

        // Add everything to frame
        setLayout(new BorderLayout(5, 5));
        add(topPanel, BorderLayout.NORTH);
        add(chatScrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Add some padding
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        setVisible(true);
    }

    private void connectToServer() {
        String server = serverField.getText().trim();
        String portStr = portField.getText().trim();
        String username = usernameField.getText().trim();

        if (server.isEmpty() || portStr.isEmpty() || username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int port = Integer.parseInt(portStr);
            client = new ChatClient(server, port, this);

            if (client.connect()) {
                client.setUsername(username);
                connectButton.setEnabled(false);
                statusLabel.setText("Status: Connected");
                statusLabel.setForeground(new Color(0, 150, 0));
                messageField.setEnabled(true);
                sendButton.setEnabled(true);
                chatArea.append("Connected to server as " + username + "\n");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid port number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void disconnectFromServer() {
        if (client != null) {
            client.disconnect();
            connectButton.setEnabled(true);
            statusLabel.setText("Status: Disconnected");
            statusLabel.setForeground(Color.RED);
            messageField.setEnabled(false);
            sendButton.setEnabled(false);
            chatArea.append("Disconnected from server\n");
        }
    }

    private void sendMessage() {
        if (client != null && client.isConnected()) {
            String message = messageField.getText().trim();
            if (!message.isEmpty()) {
                client.sendMessage(message);
                if (!message.startsWith("/")) {
                    chatArea.append("You: " + message + "\n");
                }
                messageField.setText("");
            }
        }
    }

    public void receiveMessage(String message) {
        chatArea.append(message + "\n");
        // Auto-scroll to bottom
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatGUI());
    }
}