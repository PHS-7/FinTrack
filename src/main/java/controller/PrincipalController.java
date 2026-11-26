package controller;

import java.io.IOException;
import java.util.Optional;

import app.FinApp;
import exceptions.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Transaction;
import utils.Formatador;

public class PrincipalController {

    @FXML private TableView<Transaction> tabela;
    @FXML private TableColumn<Transaction, java.time.LocalDate> colData;
    @FXML private TableColumn<Transaction, String> colDescricao;
    @FXML private TableColumn<Transaction, Double> colValor;
    @FXML private TableColumn<Transaction, String> colTipo;
    @FXML private Label lblSaldo;
    @FXML private Button btnEditar;
    @FXML private Button btnRemover;

    private final ObservableList<Transaction> dados = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colData.setCellValueFactory(new PropertyValueFactory<>("date"));
        colData.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(java.time.LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : Formatador.formatarData(item));
            }
        });
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("description"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("value"));
        colValor.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : Formatador.formatarMoeda(item));
            }
        });
        colTipo.setCellValueFactory(new PropertyValueFactory<>("type"));

        tabela.setItems(dados);
        btnEditar.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        btnRemover.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
    }

    /** Recarrega a tabela e o saldo a partir do banco. */
    public void carregar() {
        try {
            dados.setAll(FinApp.getFinTracker().listarTransacoes());
            lblSaldo.setText("Saldo atual: " + Formatador.formatarMoeda(FinApp.getFinTracker().calcularSaldoTotal()));
        } catch (PersistenciaException e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void novaTransacao() {
        abrirFormulario(null);
    }

    @FXML
    private void editarTransacao() {
        Transaction selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada != null) {
            abrirFormulario(selecionada);
        }
    }

    @FXML
    private void removerTransacao() {
        Transaction selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Remover a transação \"" + selecionada.getDescription() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacao.setHeaderText("Confirmar remoção");
        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isPresent() && resposta.get() == ButtonType.YES) {
            try {
                FinApp.getFinTracker().removerTransacao(selecionada.getId());
            } catch (PersistenciaException e) {
                erro(e.getMessage());
            }
            carregar();
        }
    }

    @FXML
    private void abrirRelatorio() {
        try {
            FXMLLoader loader = new FXMLLoader(FinApp.recurso("/view/relatorio.fxml"));
            Parent raiz = loader.load();
            ((RelatorioController) loader.getController()).carregar();
            mostrar("Relatório", raiz);
        } catch (IOException e) {
            erro("Não foi possível abrir o relatório: " + e.getMessage());
        }
    }

    private void abrirFormulario(Transaction transacao) {
        try {
            FXMLLoader loader = new FXMLLoader(FinApp.recurso("/view/transacao.fxml"));
            Parent raiz = loader.load();
            TransacaoController form = loader.getController();
            form.setTransacao(transacao);
            mostrar(transacao == null ? "Nova transação" : "Editar transação", raiz);
            carregar();
        } catch (IOException e) {
            erro("Não foi possível abrir o formulário: " + e.getMessage());
        }
    }

    private void mostrar(String titulo, Parent raiz) {
        Stage dialogo = new Stage();
        dialogo.initModality(Modality.APPLICATION_MODAL);
        dialogo.initOwner(tabela.getScene().getWindow());
        dialogo.setTitle(titulo);
        Scene scene = new Scene(raiz);
        scene.getStylesheets().add(FinApp.recurso("/css/estilo.css").toExternalForm());
        dialogo.setScene(scene);
        dialogo.showAndWait();
    }

    private void erro(String mensagem) {
        new Alert(Alert.AlertType.ERROR, mensagem).showAndWait();
    }
}
