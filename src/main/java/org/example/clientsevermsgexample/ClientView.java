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
import java.net.Socket;

public class ClientView {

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

    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;

    private int port;

    @FXML
    public void initialize() {
        button_send.setOnAction(event -> sendMessage());
    }

    public void setPort(int port) {
        this.port = port;

        Thread clientThread = new Thread(this::connectToServer);
        clientThread.setDaemon(true);
        clientThread.start();
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", port);

            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            addMessage("Connected to server on port " + port + "!");

            while (!socket.isClosed()) {
                String message = dis.readUTF();
                addMessage("Server: " + message);
            }

        } catch (IOException e) {
            addMessage("Connection error: " + e.getMessage());
        }
    }

    @FXML
    private void sendMessage() {
        String message = tf_message.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        try {
            if (socket != null && socket.isConnected()
                    && !socket.isClosed() && dos != null) {

                synchronized (dos) {
                    dos.writeUTF(message);
                    dos.flush();
                }

                addMessage("You: " + message);

                tf_message.clear();

            } else {
                addMessage("Not connected to server.");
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