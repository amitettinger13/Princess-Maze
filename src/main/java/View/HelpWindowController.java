package View;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class HelpWindowController implements Initializable {

    // root node from FXML
    @FXML private Node root;
    // reference to this window's stage
    private Stage stage;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // wait until scene is fully initialized before getting the stage
        Platform.runLater(() -> {
            stage = (Stage) root.getScene().getWindow();
        });
    }

    // close the help window when user clicks Close
    @FXML private void close() {
        if (stage != null) stage.close();
    }
}
