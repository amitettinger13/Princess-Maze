package View;

import ViewModel.MyViewModel;
import com.example.mazegui.MazeApplication;


public interface IView {

     // Set the ViewModel that the View will observe and interact with
     void setViewModel(MyViewModel viewModel);

     // Resume the background menu music (e.g., after closing a game)
     void resumeMenuMusic();

     // Set the main application instance (used for stage control or scene switching)
     void setApplication(MazeApplication app);
}
