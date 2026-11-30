package main.java.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    // dijalankan otomatis saat aplikasi mulai, di sini layar login disiapkan
    @Override
    public void start(Stage primaryStage) throws Exception {
        // memuat tampilan halaman login dari file FXML
        Parent root = FXMLLoader.load(getClass().getResource("/main/resources/login_form.fxml"));
        Scene scene = new Scene(root, 900, 740);
        // mengatur judul dan ukuran minimal layar, lalu menampilkannya
        primaryStage.setTitle("Embrinelle Clinic");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
