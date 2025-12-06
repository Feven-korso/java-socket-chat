package Server;

import Common.Message;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ArrayList<ClientHandler> clients;
    private ObjectOutputStream out;

    public ClientHandler(Socket socket, ArrayList<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            Message message;
            while ((message = (Message) in.readObject()) != null) {
                broadcast(message);
            }
        } catch (Exception e) {
            System.out.println("Client disconnected.");
        }
    }

    private void broadcast(Message message) {
        for (ClientHandler client : clients) {
            try {
                client.out.writeObject(message);
                client.out.flush();
            } catch (IOException ignored) {
            }
        }
    }
}
