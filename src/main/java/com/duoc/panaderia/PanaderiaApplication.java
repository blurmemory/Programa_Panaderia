package com.duoc.panaderia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class PanaderiaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(PanaderiaApplication.class.getResource("producto-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1100, 920);
        scene.getStylesheets().add(PanaderiaApplication.class.getResource("producto-view.css").toExternalForm());
        stage.setMinWidth(980);
        stage.setMinHeight(820);
        stage.setTitle("Inventario de Panadería y Pastelería");
        stage.setScene(scene);
        stage.show();
    }
}
