package com.example.mazegui;

import Model.IModel;
import Model.MyModel;
import Server.ServerStrategyGenerateMaze;
import View.MyViewController;
import ViewModel.MyViewModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import Server.*;
import javafx.stage.WindowEvent;


public class MazeApplication extends Application {
    private Stage primaryStage;
    private Server genServer;
    private Server solverServer;

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;


        // Start servers (maze generation + solver)
        genServer = new Server(5400, 1000, new ServerStrategyGenerateMaze());
        solverServer = new Server(5401, 1000, new ServerStrategySolveSearchProblem());
        genServer.start();
        solverServer.start();


        // Load the main FXML layout
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/View/MyView.fxml"));
        Scene scene = new Scene(loader.load(), 900, 700);
        scene.getStylesheets().add(getClass().getResource("/com/style.css").toExternalForm());

        //  Create Model and ViewModel
        IModel model = new MyModel();
        MyViewModel viewModel = new MyViewModel(model);

        // Inject ViewModel and application reference into the controller
        MyViewController controller = loader.getController();
        controller.setViewModel(viewModel);
        controller.setApplication(this);

        //  Set stage properties
        stage.setTitle("The Princess Maze");
        stage.setScene(scene);

        // Handle window close event manually
        stage.setOnCloseRequest((WindowEvent we) -> {
            we.consume();
            cleanupAndExit();
        });


        stage.show();

    }

    // Method to cleanly stop servers and close application
    public void cleanupAndExit() {

        //  Server shutdown
        if (genServer != null) {
            genServer.stop();
        }
        if (solverServer != null) {
            solverServer.stop();
        }

        //  Close main window
        if (primaryStage != null) {
            primaryStage.close();
        }
        System.exit(0);
    }

    public static void main(String[] args) {

        launch(args);}
}