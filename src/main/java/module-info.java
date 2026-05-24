module com.example.mazegui {
    requires javafx.controls;
    requires javafx.fxml;
    requires ATPProjectJAR;
    requires java.sql;
    requires javafx.media;



    opens com.example.mazegui to javafx.fxml;
    exports com.example.mazegui;
    exports View;
    opens View to javafx.fxml;
}