package com.imagemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application ImageManager.
 *
 * COURS : La classe principale étend Application (JavaFX).
 * La méthode start() est le point d'entrée de l'interface graphique.
 * On charge le fichier FXML qui décrit l'interface (MVC : la Vue).
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Chargement du fichier FXML (la Vue dans le MVC)
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/com/imagemanager/fxml/MainView.fxml")
        );

        Scene scene = new Scene(loader.load(), 1100, 700);

        // Chargement du CSS pour le style
        scene.getStylesheets().add(
            getClass().getResource("/com/imagemanager/fxml/style.css").toExternalForm()
        );

        primaryStage.setTitle("🖼 Image Manager - POO Java L2");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
