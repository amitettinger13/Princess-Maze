package ViewModel;

import Model.IModel;
import algorithms.mazeGenerators.Maze;
import javafx.beans.property.*;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyViewModel {
    private final IModel model;

    // Background image ID (used for scene switching or design)
    private final StringProperty backgroundId = new SimpleStringProperty("start");

    // Thread pool for background tasks
    private final ExecutorService pool = Executors.newCachedThreadPool();

    // Observable properties for the maze and solution
    private final ObjectProperty<Maze> maze = new SimpleObjectProperty<>();
    private final ObjectProperty<int[][]> solution = new SimpleObjectProperty<>();

    // Constructor – gets a model instance to use
    public MyViewModel(IModel m) {
        this.model = m;
    }

    // Request maze generation in a background thread
    public void generateMaze(int r, int c) {
        pool.submit(() -> {
            try {
                Maze m = model.requestMaze(r, c);

                // Update property on UI thread
                javafx.application.Platform.runLater(() -> maze.set(m));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // Request maze solution in a background thread
    public void solveMaze() {
        Maze m = maze.get();
        if (m == null) return;
        pool.submit(() -> {
            try {
                int[][] sol = model.requestSolution(m);
                javafx.application.Platform.runLater(() -> solution.set(sol));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }


    // Save the current maze to a file
    public void save(File f) {
        try {
            model.saveMaze(f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load a maze from a file in the background
    public void load(File f) {
        pool.submit(() -> {
            try {
                Maze m = model.loadMaze(f);

                // Update maze property on UI thread
                javafx.application.Platform.runLater(() -> maze.set(m));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // Expose maze property to View as read-only
    public ReadOnlyObjectProperty<Maze> mazeProperty() {
        return maze;
    }

    // Expose solution property to View as read-only
    public ReadOnlyObjectProperty<int[][]> solutionProperty() {
        return solution;
    }


    // Getter for the current maze
    public Maze getMaze() {
        return maze.get();
    }


}
