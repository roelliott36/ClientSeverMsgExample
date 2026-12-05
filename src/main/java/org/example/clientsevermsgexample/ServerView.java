package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerView {

    @FXML
    private AnchorPane ap_main;

    @FXML
    private Button button_send;

    @FXML
    private TextField tf_message;

    @FXML
    private ScrollPane sp_main;

    @FXML
    private VBox vbox_messages;

    private ServerSocket serverSocket;
    private Socket clientSocket;

    private DataInputStream dis;
    private DataOutputStream dos;

    private int port;

    @FXML
    public void initialize() {
        button_send.setOnAction(event -> sendMessage());
    }

    public void setPort(int port) {
        this.port = port;

        Thread serverThread = new Thread(this::startServer);
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private void startServer() {
        try {
            serverSocket = new ServerSocket(port);

            addMessage("Server started on port " + port + ".");
            addMessage("Waiting for client...");

            while (!serverSocket.isClosed()) {
                try {
                    clientSocket = serverSocket.accept();

                    addMessage("Client connected!");

                    dis = new DataInputStream(
                            clientSocket.getInputStream()
                    );

                    dos = new DataOutputStream(
                            clientSocket.getOutputStream()
                    );

                    while (!clientSocket.isClosed()) {
                        String message = dis.readUTF();
                        addMessage("Client: " + message);
                    }

                } catch (IOException e) {
                    addMessage("Client disconnected.");
                } finally {
                    try {
                        if (clientSocket != null) {
                            clientSocket.close();
                        }
                    } catch (IOException e) {
                        addMessage("Error closing client connection.");
                    }
                }
            }

        } catch (IOException e) {
            addMessage("Server error: " + e.getMessage());
        }
    }

    @FXML
    private void sendMessage() {
        String message = tf_message.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        try {
            if (clientSocket != null && clientSocket.isConnected()
                    && !clientSocket.isClosed() && dos != null) {

                synchronized (dos) {
                    dos.writeUTF(message);
                    dos.flush();
                }

                addMessage("You: " + message);

                tf_message.clear();

            } else {
                addMessage("No client connected.");
            }

        } catch (IOException e) {
            addMessage("Error sending message: " + e.getMessage());
        }
    }

    private void addMessage(String message) {
        Platform.runLater(() -> {
            Label label = new Label(message);
            label.setWrapText(true);

            vbox_messages.getChildren().add(label);
            sp_main.setVvalue(1.0);
        });
    }
}