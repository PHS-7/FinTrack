package app;

import java.io.IOException;
import java.net.URL;

import controller.FinTracker;
import controller.PrincipalController;
import dao.Conexao;
import dao.TransacaoDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FinApp extends Application {

    private static FinTracker finTracker;

    /** Serviço compartilhado entre as telas. */
    public static FinTracker getFinTracker() {
        return finTracker;
    }

    @Override
    public void start(Stage stage) throws IOException {
        finTracker = new FinTracker(new TransacaoDAO(Conexao.padrao()));

        FXMLLoader loader = new FXMLLoader(recurso("/view/principal.fxml"));
        Parent raiz = loader.load();
        PrincipalController controller = loader.getController();
        controller.carregar();

        Scene scene = new Scene(raiz, 760, 520);
        scene.getStylesheets().add(recurso("/css/estilo.css").toExternalForm());
        stage.setTitle("FinTrack - Seu controle financeiro");
        stage.setScene(scene);
        stage.show();
    }

    public static URL recurso(String caminho) {
        URL url = FinApp.class.getResource(caminho);
        if (url == null) {
            throw new IllegalStateException("Recurso não encontrado: " + caminho);
        }
        return url;
    }
}
