package Model;

import IO.MyDecompressorInputStream;
import algorithms.mazeGenerators.Maze;
import algorithms.mazeGenerators.MyMazeGenerator;
import algorithms.search.AState;
import algorithms.search.MazeState;
import algorithms.search.Solution;
import java.io.*;
import java.net.Socket;

public class MyModel implements IModel{
    private Maze currentMaze;




    // This method requests a maze from the maze generation server.
    // If the server is offline, it generates the maze locally.
    public Maze requestMaze(int rows,int cols){
        try (Socket sock = new Socket("localhost", 5400);
             ObjectOutputStream out = new ObjectOutputStream(sock.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(sock.getInputStream())) {

            // Send maze dimensions to the server
            out.writeObject(new int[]{rows,cols});
            out.flush();

            // Receive compressed maze from server
            Object obj = in.readObject();

            if (obj instanceof byte[]) {
                byte[] compressedData = (byte[]) obj;

                // Decompress the maze data
                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(compressedData);
                MyDecompressorInputStream decompressor = new MyDecompressorInputStream(byteArrayInputStream);

                byte[] decompressed = new byte[24+rows*cols];
                decompressor.read(decompressed);

                currentMaze = new Maze(decompressed);
            } else {
                currentMaze = null;
            }
            return currentMaze;

        } catch (Exception ex){
            // If the server is offline, generate maze locally
            System.out.println(" Server offline – generating locally");
            ex.printStackTrace();
            currentMaze = new MyMazeGenerator().generate(rows,cols);
            return currentMaze;
        }
    }

    // This method sends a maze to the solving server and gets back a solution path.
    // It converts the path into a matrix (1 = part of solution path, 0 = not in path).
    @Override
    public int[][] requestSolution(Maze maze){

        try (Socket sock = new Socket("localhost", 5401);
             ObjectOutputStream out = new ObjectOutputStream(sock.getOutputStream());
             ObjectInputStream  in  = new ObjectInputStream(sock.getInputStream())) {

            //Send maze to server
            out.writeObject(maze);
            out.flush();

           //Receive Solution object from server
            Solution sol = (Solution) in.readObject();


           //Convert solution path to a 2D matrix
            int rows = maze.getMazeData().length;
            int cols = maze.getMazeData()[0].length;
            int[][] map = new int[rows][cols];

            for (AState st : sol.getSolutionPath()) {
                MazeState ms = (MazeState) st;
                map[ms.getRow()][ms.getCol()] = 1;
            }
            return map;

        } catch (Exception ex){
            // If the solver server is offline, return null
            System.out.println("Solver server offline – no solution");
            ex.printStackTrace();
            return null;
        }
    }


    // Save the current maze to a file using object serialization
    @Override
    public void saveMaze(File f) throws IOException {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(f))) {
            oos.writeObject(currentMaze);
        }
    }
    // Load a maze from a file and set it as the current maze
    @Override
    public Maze loadMaze(File f) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(f))) {
            currentMaze = (Maze) ois.readObject();
            return currentMaze;
        }
    }







}
