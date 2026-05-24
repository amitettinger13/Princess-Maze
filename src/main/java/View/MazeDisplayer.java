package View;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import algorithms.mazeGenerators.*;

public class MazeDisplayer extends Canvas{
    public Maze maze;
    private int[][] mazeData;
    private int characterRow;
    private int characterCol;
    private double scale = 1.0;
    private Image pathImg;
    private Image wallImg, floorImg, playerImg,goalImg ;
    private final ReadOnlyObjectWrapper<Position> characterPos =
            new ReadOnlyObjectWrapper<>(new Position(0,0));
    private Color wallColor   = Color.BLACK;
    private Color floorColor  = Color.WHITE;
    private Color playerColor = Color.HOTPINK;
    private Color goalColor   = Color.LIGHTGREEN;
    private int[][] solution;

    public MazeDisplayer() {
        // redraw canvas whenever its size changes
        widthProperty().addListener((o,ov,nv)-> redraw());
        heightProperty().addListener((o,ov,nv)-> redraw());
    }

    // load maze and reset character position
    public void setMaze(Maze maze) {
        this.maze = maze;
        this.mazeData = maze.getMazeData();
        Position start = maze.getStartPosition();
        this.characterRow = start.getRowIndex();
        this.characterCol = start.getColumnIndex();
        characterPos.set(start);
        redraw();
    }

    // update position and redraw
    public void moveCharacter(int newRow,int newCol){
        if(maze==null) return;
        characterRow = newRow;
        characterCol = newCol;
        characterPos.set(new Position(newRow,newCol));
        redraw();
    }

    // keep scale within limits and redraw
    public void zoom(double factor){
        scale = Math.max(0.5, Math.min(scale*factor, 3.0));
        redraw();
    }

    // store and display solution path
    public void showSolution(int[][] sol){
        this.solution = sol;
        redraw();
    }

    //images for drawing
    public void setImages(Image wall,Image floor,Image player,Image goal){
        wallImg = wall;
        floorImg=floor;
        playerImg=player;
        goalImg = goal;
        redraw();
    }

    // use image for solution
    public void setSolutionImage(Image img){
        this.pathImg = img;
        redraw();
    }


    private void redraw(){
        if (mazeData == null) return;

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        int rows = mazeData.length;
        int cols = mazeData[0].length;

        // calculate cell size and center maze on canvas
        double base = Math.min(getWidth()/cols, getHeight()/rows);
        double cell = base * scale;
        double offX = (getWidth()  - cols * cell) / 2;
        double offY = (getHeight() - rows * cell) / 2;

        // draw walls and floors
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double x = offX + c * cell;
                double y = offY + r * cell;

                if (mazeData[r][c] == 1) {
                    if (wallImg != null) gc.drawImage(wallImg, x, y, cell, cell);
                    else {
                        gc.setFill(wallColor);
                        gc.fillRect(x, y, cell, cell);
                    }
                } else {
                    if (floorImg != null) gc.drawImage(floorImg, x, y, cell, cell);
                    else {
                        gc.setFill(floorColor);
                        gc.fillRect(x, y, cell, cell);
                    }
                }
            }
        }

        // draw solution path
        if (solution != null) {
            double pad  = cell * 0.15;
            double size = cell - 2 * pad;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (r >= solution.length || c >= solution[0].length)
                        continue;

                    if (solution[r][c] == 1) {
                        double sx = offX + c * cell + pad;
                        double sy = offY + r * cell + pad;

                        if (pathImg != null) {
                            gc.drawImage(pathImg, sx, sy, size, size);
                        } else {
                            gc.setFill(Color.DODGERBLUE);
                            gc.fillOval(sx, sy, size, size);
                        }
                    }
                }
            }
        }

        // draw player at current position
        double px = offX + characterCol * cell;
        double py = offY + characterRow * cell;

        if (playerImg != null)
            gc.drawImage(playerImg, px, py, cell, cell);
        else {
            gc.setFill(playerColor);
            gc.fillOval(px, py, cell, cell);
        }

        // draw goal tile on top
        Position goal = maze.getGoalPosition();
        int gr = goal.getRowIndex(), gcIndex = goal.getColumnIndex();
        double gx = offX + gcIndex * cell;
        double gy = offY + gr * cell;


        if (floorImg != null) gc.drawImage(floorImg, gx, gy, cell, cell);
        else {
            gc.setFill(floorColor);
            gc.fillRect(gx, gy, cell, cell);
        }

        gc.drawImage(goalImg, gx, gy, cell, cell);
    }


    public int getCharacterRow() {
        return characterRow;
    }
    public int getCharacterCol() {
        return characterCol;
    }
    public int[][] getMazeData() {
        return mazeData;
    }



}
