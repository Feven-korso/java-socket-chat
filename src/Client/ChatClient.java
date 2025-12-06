package Client;

import java.io.*;
import java.net.*;

public class ChatClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private ChatGUI gui;
    private boolean isConnected;

    public ChatClient(String serverAddress, int port, ChatGUI gui) {
        this.gui = gui;
        this.isConnected = false;

        try {
            socket = new Socket(serverAddress, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            isConnected = true;

            // Start listening thread
            new Thread(new ServerListener()).start();

        } catch (IOException e) {
            gui.showMessage("Connection failed: " + e.getMessage());
        }
    }

    public boolean connect() {
        return isConnected;
    }

    public void sendMessage(String message) {
        if (out != null && isConnected) {
            out.println(message);
        }
    }

    public void setUsername(String username) {
        this.username = username;
        if (isConnected) {
            sendMessage("/name " + username);
        }
    }

    public void disconnect() {
        isConnected = false;
        try {
            if (out != null)
                out.close();
            if (in != null)
                in.close();
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }
    }

    public boolean isConnected() {
        return isConnected;
    }

    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                String serverMessage;
                while (isConnected && (serverMessage = in.readLine()) != null) {
                    gui.receiveMessage(serverMessage);
                }
            } catch (IOException e) {
                if (isConnected) {
                    gui.receiveMessage("⚠️ Lost connection to server.");
                }
            }
        }
    }
}