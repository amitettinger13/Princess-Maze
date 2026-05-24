package Model;

import algorithms.mazeGenerators.Maze;

import java.io.File;
import java.io.IOException;

public interface IModel {

    // Create a new maze with the given number of rows and columns.
    Maze requestMaze(int rows, int cols) throws IOException, ClassNotFoundException;

    // Solve the given maze and return a matrix showing the solution path.
    int[][] requestSolution(Maze maze) throws IOException, ClassNotFoundException;

    // Save the current maze to the given file.
    void saveMaze(File f) throws IOException;

    // Load a maze from the given file.
    Maze loadMaze(File f) throws IOException, ClassNotFoundException;
}
