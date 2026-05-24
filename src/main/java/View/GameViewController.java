package View;
import ViewModel.MyViewModel;
import algorithms.mazeGenerators.Position;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;
public class GameViewController  implements Initializable {

    @FXML private AnchorPane mazePane;
    @FXML private Button btnSave;
    @FXML private Button btnSolve;
    @FXML private BorderPane root;

    private MyViewModel viewModel;
    private MazeDisplayer displayer;
    private MediaPlayer gamePlayer;      // ← נגן ייעודי לחלון המשחק
    private MyViewController mainController;



    // Connects this controller to the ViewModel
    public void setViewModel(MyViewModel vm) {
        this.viewModel = vm;

        //  Listen for a new maze
        viewModel.mazeProperty().addListener((o, oldM, newM) -> {
            if (newM != null) displayer.setMaze(newM);
        });

        //  Listen for a new solution
        viewModel.solutionProperty().addListener((o,oldS,newS)->{
            if(newS==null) { System.out.println(" solution null"); return; }
            displayer.showSolution(newS);
            // RETURN FOCUS so arrow‐keys still work
            Platform.runLater(() -> mazePane.requestFocus());
        });

        //  Show maze immediately if it already exists
        if (viewModel.getMaze() != null)
            displayer.setMaze(viewModel.getMaze());
    }

    // Generate a new maze using the ViewModel
    public void startNewMaze(int rows, int cols){
        viewModel.generateMaze(rows, cols); }


    // Set reference to the main controller to enable cross-menu behavior
    public void setMainController(MyViewController controller) {

        this.mainController = controller;
        mainController.addHoverSound(btnSave);
        mainController.addHoverSound(btnSolve);

    }

    // Load a saved maze from file
    public void loadMazeFromFile(java.io.File f){
        viewModel.load(f);
    }


    // Initialize the game screen (called automatically)
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set background image
        URL imgUrl = getClass().getResource("/com/images/gameCaver.png");
        if (imgUrl == null) {
            System.err.println("background.png NOT found!");
            return;
        }

        Image img = new Image(imgUrl.toExternalForm());
        BackgroundSize sz = new BackgroundSize(
                100, 100,
                true, true,
                false,
                true);
        BackgroundImage bg = new BackgroundImage(
                img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, sz);
        root.setBackground(new Background(bg));



        // Create and setup the maze display canvas
        mazePane.setMinSize(0,0);
        displayer = new MazeDisplayer();

        // Load game images
        Image wall = new Image(getClass().getResource("/com/images/wall.png").toExternalForm());
        Image floor = new Image(getClass().getResource("/com/images/floor.png").toExternalForm());
        Image player = new Image(getClass().getResource("/com/images/princess.png").toExternalForm());
        Image goal_ = new Image(getClass().getResource("/com/images/prince.png").toExternalForm());
        Image heartPath = new Image(getClass().getResource("/com/images/heart.png").toExternalForm());


        displayer.setImages(wall, floor, player,goal_);
        displayer.setSolutionImage(heartPath);


        // Bind the displayer to the pane size
        displayer.widthProperty().bind(mazePane.widthProperty());
        displayer.heightProperty().bind(mazePane.heightProperty());
        AnchorPane.setTopAnchor(displayer ,0.0);
        AnchorPane.setLeftAnchor(displayer,0.0);
        AnchorPane.setRightAnchor(displayer,0.0);
        AnchorPane.setBottomAnchor(displayer,0.0);
        mazePane.getChildren().add(displayer);

        // Keyboard movement: arrow keys or numpad
        mazePane.setFocusTraversable(true);
        mazePane.setOnKeyPressed(event -> {
            if (displayer.maze == null) return;

            int row = displayer.getCharacterRow();
            int col = displayer.getCharacterCol();
            int newRow = row, newCol = col;

            // Movement by numpad keys (8 directions)
            switch (event.getCode()) {

                case NUMPAD8 -> newRow--;
                case NUMPAD2 -> newRow++;
                case NUMPAD4 -> newCol--;
                case NUMPAD6 -> newCol++;

                // NumPad אלכסונים
                case NUMPAD7 -> { newRow--; newCol--; }
                case NUMPAD9 -> { newRow--; newCol++; }
                case NUMPAD1 -> { newRow++; newCol--; }
                case NUMPAD3 -> { newRow++; newCol++; }

                default -> { return; }
            }

            if (isLegalMove(row, col, newRow, newCol))
                displayer.moveCharacter(newRow, newCol);

            // Check if player reached the goal
            Position goal = displayer.maze.getGoalPosition();
            if (newRow == goal.getRowIndex() && newCol == goal.getColumnIndex()) {
                showVictoryPopup();
            }
        });

        // Zoom in/out using Ctrl + scroll
        displayer.setOnScroll(e -> {
            if (e.isControlDown()) {
                displayer.zoom(e.getDeltaY() > 0 ? 1.1 : 0.9);

            }
        });

        // Start background music
        playGameMusic("love_is_all_you_need.mp3");

        // Set keyboard focus to the maze
        Platform.runLater(() -> mazePane.requestFocus());
        btnSolve.setFocusTraversable(false);

        // make sure the pane/canvas can receive focus
        mazePane.setFocusTraversable(true);

        // after everything is set up, hand focus to the maze
        Platform.runLater(() -> mazePane.requestFocus());


    }

    // Check if a move is allowed
    private boolean isLegalMove(int oldRow, int oldCol, int newRow, int newCol) {
        int[][] mazeData = displayer.getMazeData();
        int rows = mazeData.length;
        int cols = mazeData[0].length;

        // Check bounds
        if (newRow < 0 || newRow >= rows || newCol < 0 || newCol >= cols)
            return false;

        // Blocked by a wall
        if (mazeData[newRow][newCol] == 1)
            return false;

        // If moving diagonally, check corners aren't both blocked
        int dRow = newRow - oldRow;
        int dCol = newCol - oldCol;

        if (Math.abs(dRow) == 1 && Math.abs(dCol) == 1) {
            if (mazeData[oldRow][newCol] == 1 && mazeData[newRow][oldCol] == 1)
                return false;
        }

        return true;
    }

    // Play background music
    private void playGameMusic(String file){
        if (gamePlayer != null) return;             // אל תכפיל

        URL u = getClass().getResource("/com/sounds/" + file);
        if (u == null){
            System.err.println("game mp3 not found: " + file);
            return;
        }
        gamePlayer = new MediaPlayer(new Media(u.toExternalForm()));
        gamePlayer.setCycleCount(MediaPlayer.INDEFINITE);
        gamePlayer.setVolume(0.35);
        gamePlayer.play();
    }

    // Stop music and return to main menu
    public void onGameStageClose() {
        if (gamePlayer != null) {
            gamePlayer.stop();
            gamePlayer.dispose();
            gamePlayer = null;
        }

        if (mainController != null) {
            mainController.resumeMenuMusic(); // נבנה אותה עוד רגע
        }
    }

    // Called when the "Solve" button is clicked
    @FXML
    private void onSolveClick() {
        if (viewModel != null) {
            viewModel.solveMaze();
            // hand focus back so key events go to the maze
            Platform.runLater(() -> mazePane.requestFocus());
        }
    }

    // Called when the "Save" button is clicked
    @FXML
    private void onSaveClick() {
        if (viewModel == null) return;

        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Maze file","*.maze"));
        File f = fc.showSaveDialog(btnSave.getScene().getWindow());
        if (f != null) viewModel.save(f);
        // once save‐dialog closes, put keyboard focus back on the maze
        Platform.runLater(() -> mazePane.requestFocus());
    }


    // Show victory popup with hearts and animation
    private void showVictoryPopup() {
        // load images
        Image victoryImage = new Image(getClass().getResource("/com/images/kiss.png").toExternalForm());
        Image heartImage = new Image(getClass().getResource("/com/images/heart.png").toExternalForm());

        // Create falling hearts
        Pane heartsPane = new Pane();
        heartsPane.setPickOnBounds(false);
        for (int i = 0; i < 50; i++) {
            ImageView heart = new ImageView(heartImage);
            heart.setFitWidth(30);
            heart.setPreserveRatio(true);
            heart.setLayoutX(Math.random() * 450);
            heart.setLayoutY(-50);
            heartsPane.getChildren().add(heart);

            TranslateTransition tt = new TranslateTransition(
                    Duration.seconds(3 + Math.random()*2), heart
            );
            tt.setFromY(-50);
            tt.setToY(350 + Math.random()*100);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.play();
        }

        // Victory image and button
        ImageView iv = new ImageView(victoryImage);
        iv.setPreserveRatio(true);
        iv.setFitWidth(400);
        iv.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.seconds(1.5), iv);
        ft.setToValue(1);
        ft.play();

        // Play Again button
        Button again = new Button("Play Again");
        again.setPrefWidth(120);
        again.setOnAction(e -> {
            Stage popup = (Stage) again.getScene().getWindow();
            popup.close();
            Stage gameStage = (Stage) mazePane.getScene().getWindow();
            gameStage.close();
            mainController.onStartGameClick();
        });

        // content VBox
        VBox content = new VBox(20, iv, again);
        content.setAlignment(Pos.BOTTOM_CENTER);
        content.setPadding(new Insets(20));

        //  StackPane with content *behind* and heartsPane *above*
        StackPane root = new StackPane(content, heartsPane);
        root.setStyle("-fx-background-color: white;");

        //  show Stage
        Stage popup = new Stage(StageStyle.UTILITY);
        popup.initOwner(mazePane.getScene().getWindow());
        popup.setTitle("You Win!");
        popup.setScene(new Scene(root));
        popup.sizeToScene();
        popup.show();
    }

}