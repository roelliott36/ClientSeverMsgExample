package org.example.clientsevermsgexample;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private ComboBox<String> dropdownPort;

    @FXML
    private Button clearBtn;

    @FXML
    private TextArea resultArea;

    @FXML
    private Label server_lbl;

    @FXML
    private Button testBtn;

    @FXML
    private Label test_lbl;

    @FXML
    private TextField urlName;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dropdownPort.getItems().addAll(
                "7", "13", "21", "23", "71",
                "80", "119", "161", "6666"
        );
    }

    @FXML
    void checkConnection(ActionEvent event) {
        String host = urlName.getText().trim();

        if (host.isEmpty() || dropdownPort.getValue() == null) {
            resultArea.setText("Please enter a hostname and select a port.");
            return;
        }

        int port = Integer.parseInt(dropdownPort.getValue());

        try {
            Socket socket = new Socket(host, port);
            resultArea.appendText(
                    host + " is listening on port " + port + "\n"
            );
            socket.close();

        } catch (IOException e) {
            resultArea.appendText(
                    host + " is not listening on port " + port + "\n"
            );
        }
    }

    @FXML
    void clearBtn(ActionEvent event) {
        resultArea.clear();
        urlName.clear();
    }

    @FXML
    void startServer(ActionEvent event) {
        if (dropdownPort.getValue() == null) {
            resultArea.setText("Please select a port first.");
            return;
        }

        int port = Integer.parseInt(dropdownPort.getValue());

        openView("server-view.fxml", "Server", port);
    }

    @FXML
    void startClient(ActionEvent event) {
        if (dropdownPort.getValue() == null) {
            resultArea.setText("Please select a port first.");
            return;
        }

        int port = Integer.parseInt(dropdownPort.getValue());

        openView("client-view.fxml", "Client", port);
    }

    private void openView(String fxmlFile, String title, int port) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlFile)
            );

            Parent root = loader.load();

            if (title.equals("Server")) {
                ServerView controller = loader.getController();
                controller.setPort(port);
            } else {
                ClientView controller = loader.getController();
                controller.setPort(port);
            }

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            resultArea.appendText(
                    "Unable to open " + title + " window.\n"
            );
        }
    }
}