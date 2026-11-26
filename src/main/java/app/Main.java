package app;

import javafx.application.Application;

/**
 * Ponto de entrada. Fica separado de {@link FinApp} para o programa iniciar
 * também a partir de um classpath comum (sem módulos).
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(FinApp.class, args);
    }
}
