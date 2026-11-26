package controller;

import app.FinApp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import utils.Formatador;

public class RelatorioController {

    @FXML private Label lblReceitas;
    @FXML private Label lblDespesas;
    @FXML private Label lblSaldo;

    public void carregar() {
        FinTracker f = FinApp.getFinTracker();
        lblReceitas.setText(Formatador.formatarMoeda(f.totalReceitas()));
        lblDespesas.setText(Formatador.formatarMoeda(f.totalDespesas()));
        lblSaldo.setText(Formatador.formatarMoeda(f.calcularSaldoTotal()));
    }

    @FXML
    private void fechar() {
        ((Stage) lblSaldo.getScene().getWindow()).close();
    }
}
