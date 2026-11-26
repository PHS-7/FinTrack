package controller;

import java.time.LocalDate;

import app.FinApp;
import exceptions.EntradaInvalidaException;
import exceptions.PersistenciaException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.TransacaoMensal;
import model.Transaction;

public class TransacaoController {

    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private DatePicker dpData;
    @FXML private CheckBox chkReceita;
    @FXML private CheckBox chkMensal;

    /** Transação em edição; null quando é um cadastro novo. */
    private Transaction editando;

    @FXML
    private void initialize() {
        dpData.setValue(LocalDate.now());
    }

    public void setTransacao(Transaction t) {
        this.editando = t;
        if (t != null) {
            txtDescricao.setText(t.getDescription());
            txtValor.setText(String.valueOf(t.getValue()));
            dpData.setValue(t.getDate());
            chkReceita.setSelected(t.isRevenue());
            chkMensal.setSelected(t instanceof TransacaoMensal);
        }
    }

    @FXML
    private void salvar() {
        double valor;
        try {
            valor = Double.parseDouble(txtValor.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            aviso("Digite um valor numérico válido.");
            return;
        }

        Transaction t = chkMensal.isSelected() ? new TransacaoMensal() : new Transaction();
        t.setDescription(txtDescricao.getText());
        t.setValue(valor);
        t.setRevenue(chkReceita.isSelected());
        t.setDate(dpData.getValue());

        try {
            if (editando == null) {
                FinApp.getFinTracker().adicionarTransacao(t);
            } else {
                t.setId(editando.getId());
                FinApp.getFinTracker().atualizarTransacao(t);
            }
            fechar();
        } catch (EntradaInvalidaException | PersistenciaException e) {
            aviso(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        fechar();
    }

    private void fechar() {
        ((Stage) txtDescricao.getScene().getWindow()).close();
    }

    private void aviso(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }
}
