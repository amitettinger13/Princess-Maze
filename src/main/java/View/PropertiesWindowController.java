package View;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.*;

public class PropertiesWindowController implements Initializable {

    @FXML private TableView<Map.Entry<Object,Object>>       table;
    @FXML private TableColumn<Map.Entry<Object,Object>,String> keyCol;
    @FXML private TableColumn<Map.Entry<Object,Object>,String> valueCol;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // columns
        keyCol.setCellValueFactory(e ->
                new javafx.beans.property.SimpleStringProperty(e.getValue().getKey().toString()));
        valueCol.setCellValueFactory(e ->
                new javafx.beans.property.SimpleStringProperty(e.getValue().getValue().toString()));

        // load properties from file
        Properties p = new Properties();
        try (var is = getClass().getResourceAsStream("/config.properties")) {
            p.load(is);
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "fail config.properties").showAndWait();
            return;
        }

        // fill table
        table.setItems(FXCollections.observableArrayList(p.entrySet()));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

    }

    // close the window
    @FXML private void close() {
        ((Stage) table.getScene().getWindow()).close();
    }
}
