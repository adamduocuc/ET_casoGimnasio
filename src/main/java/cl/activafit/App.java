package cl.activafit;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class App extends Application {
    @Override public void start(Stage stage) throws IOException {
        stage.setScene(new Scene(FXMLLoader.load(App.class.getResource("/view/main.fxml")), 1220, 680));
        stage.show();
    }
}
