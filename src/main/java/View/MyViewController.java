package View;

import ViewModel.MyViewModel;
import com.example.mazegui.MazeApplication;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.beans.value.ChangeListener;
import javafx.scene.media.AudioClip;

public class MyViewController implements  IView ,Initializable  {
    @FXML private BorderPane  mainPane;
    @FXML private Button startButton;
    @FXML private Button propertiesButton;
    @FXML private Button helpButton;
    @FXML private Button aboutButton;
    @FXML private Button exitButton;
    private MyViewModel viewModel;
    private MediaPlayer menuPlayer;
    private MazeApplication app;
    private static AudioClip hoverClip;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // start playing menu music
        playMenuMusic("enchanted_valley.mp3");
        // load the background image
        URL imgUrl = getClass().getResource("/com/images/background.png");
        if (imgUrl == null) {
            System.err.println("background.png NOT found!");
            return;
        }

        // convert it to a JavaFX Background
        Image img = new Image(imgUrl.toExternalForm());

        BackgroundSize sz = new BackgroundSize(
                100, 100,
                true, true,
                false,
                true);
        BackgroundImage bg = new BackgroundImage(
                img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER, sz);

        // inject into the main pane
        mainPane.setBackground(new Background(bg));

        // set up hover sound effect on button
        if (hoverClip == null) {
            String clickUri = getClass()
                    .getResource("/com/sounds/hover.mp3").toExternalForm();
            hoverClip = new AudioClip(clickUri);
            hoverClip.setVolume(0.55);
        }

        // attach hover sound to each menu button
        addHoverSound(startButton);
        addHoverSound(propertiesButton);
        addHoverSound(helpButton);
        addHoverSound(aboutButton);
        addHoverSound(exitButton);


    }


    // stop and play sound
    void addHoverSound(Button btn) {
        btn.setOnMouseEntered(e -> {
            hoverClip.stop();
            hoverClip.play();
        });
    }

    public void setViewModel(MyViewModel viewModel) {
        this.viewModel = viewModel;
    }


    @FXML
    public  void onStartGameClick() {
        Dialog<ButtonType> dlg = buildStartDialog();
        dlg.showAndWait().ifPresent(btn -> {
            if (btn.getButtonData() == ButtonBar.ButtonData.APPLY) {
                int rows = Integer.parseInt(
                        ((TextField) dlg.getDialogPane().lookup("#rowsField")).getText());
                int cols = Integer.parseInt(
                        ((TextField) dlg.getDialogPane().lookup("#colsField")).getText());
                openGameWindow(rows, cols, null);
            } else if (btn.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                File f = new FileChooser().showOpenDialog(startButton.getScene().getWindow());
                if (f != null) openGameWindow(0, 0, f);
            }
        });
    }

    private Dialog<ButtonType> buildStartDialog() {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Start / Load Maze");
        dlg.setHeaderText("Choose dimensions or load from file");

        // Rows / Cols input from user
        TextField rowsField = new TextField();
        TextField colsField = new TextField();
        rowsField .setPromptText("Enter number of rows");
        colsField .setPromptText("Enter number of columns");
        rowsField .setId("rowsField");
        colsField .setId("colsField");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Rows:"), 0, 0);
        grid.add(rowsField,        1, 0);
        grid.add(new Label("Cols:"), 0, 1);
        grid.add(colsField,        1, 1);
        dlg.getDialogPane().setContent(grid);

        // add New, Load, Cancel buttons
        ButtonType newType  = new ButtonType("New",  ButtonBar.ButtonData.APPLY);
        ButtonType loadType = new ButtonType("Load", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dlg.getDialogPane().getButtonTypes().addAll(newType, loadType, cancelType);

        // disable New until both fields contain positive integers
        Button newButton = (Button) dlg.getDialogPane().lookupButton(newType);
        newButton.setDisable(true);
        ChangeListener<String> validator = (obs, o, n) -> {
            boolean ok = rowsField.getText().matches("\\d+") &&
                    colsField.getText().matches("\\d+");
            newButton.setDisable(!ok);
        };

        rowsField.textProperty().addListener(validator);
        colsField.textProperty().addListener(validator);

        // hide the Cancel button UI (ESC still works)
        Button cancelButton = (Button)dlg.getDialogPane().lookupButton(cancelType);
        cancelButton.setVisible(false);
        cancelButton.setManaged(false);
        // ESC or window X will still close with CANCEL_CLOSE result
        dlg.setResultConverter(btn -> btn);

        return dlg;
    }


    private void playMenuMusic(String fileName) {
        if (menuPlayer != null) return;

        URL url = getClass().getResource("/com/sounds/" + fileName);
        if (url == null) { System.err.println("menu mp3 not found"); return; }

        // set up and play looping menu music
        menuPlayer = new MediaPlayer(new Media(url.toExternalForm()));
        menuPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        menuPlayer.setVolume(0.35);
        menuPlayer.play();
    }


    private void stopMenuMusic() {
        // pause instead of stopping to allow resume
        if (menuPlayer == null) return;
        menuPlayer.pause();
    }


    private void openGameWindow(int rows, int cols, File mazeFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/view/GameView.fxml"));
            Parent root = loader.load();

            // attach ViewModel and link back to this controller
            GameViewController gameController = loader.getController();
            gameController.setViewModel(viewModel);
            gameController.setMainController(this);

            // create a new maze or load from file
            if (mazeFile == null)
                gameController.startNewMaze(rows, cols);
            else
                gameController.loadMazeFromFile(mazeFile);

            // set the game stage
            Stage gameStage = new Stage();
            gameStage.setTitle("Maze – " + (mazeFile == null ?
                    rows + "×" + cols : mazeFile.getName()));
            gameStage.setScene(new Scene(root));
            gameStage.setMaximized(true);
            gameStage.show();
            gameStage.setOnHidden(e -> gameController.onGameStageClose());

            // stop menu music when game starts
            stopMenuMusic();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // resume music when returning to menu
    public void resumeMenuMusic() {
        if (menuPlayer != null) {
            menuPlayer.play();
        }
    }

    @FXML
    private void onHelpClick() {
        try {
            //point to the FXML file before loading
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/view/HelpWindow.fxml"));

            // load the help UI
            Parent root = loader.load();

            // show as a small modal window
            Stage helpStage = new Stage();
            helpStage.setTitle("Help");
            helpStage.setScene(new Scene(root));
            helpStage.initModality(Modality.APPLICATION_MODAL);
            helpStage.showAndWait();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }




    @FXML
    private void onPropertiesClick() {
        try {
            // load properties window FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/view/PropertiesWindow.fxml"));

            // show as modal window
            Parent root = loader.load();
            Stage s = new Stage();
            s.setScene(new Scene(root));
            s.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            s.setResizable(true);
            s.showAndWait();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void onAboutClick() {
        try {
            // load About window FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/view/AboutWindow.fxml"));  // ← וודא שה־FXML באמת שם
            Parent root = loader.load();

            // show as modal window
            Stage aboutStage = new Stage();
            aboutStage.setTitle("About");
            aboutStage.setScene(new Scene(root));
            aboutStage.initModality(Modality.APPLICATION_MODAL);
            aboutStage.setResizable(false);
            aboutStage.showAndWait();

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void onExitClick() {
        // clean up and exit the application
        app.cleanupAndExit();
    }

    public void setApplication(MazeApplication app) {
        this.app = app;
    }






}