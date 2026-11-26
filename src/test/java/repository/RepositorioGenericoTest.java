package repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.TransacaoMensal;
import model.Transaction;

class RepositorioGenericoTest {

    private RepositorioGenerico<Transaction> repo;

    @BeforeEach
    void setUp() {
        repo = new RepositorioGenerico<>();
        repo.adicionar(new Transaction("Salário", 3000, true, LocalDate.now()));
        repo.adicionar(new Transaction("Mercado", 400, false, LocalDate.now()));
    }

    @Test
    void adicionaERemove() {
        Transaction extra = new Transaction("Café", 10, false, LocalDate.now());
        repo.adicionar(extra);
        assertEquals(3, repo.tamanho());

        assertTrue(repo.remover(extra));
        assertFalse(repo.remover(extra));
        assertEquals(2, repo.tamanho());
    }

    @Test
    void listaEhSomenteLeitura() {
        assertThrows(UnsupportedOperationException.class, () -> repo.listar().clear());
    }

    @Test
    void adicionaSubtiposComExtends() {
        List<TransacaoMensal> mensais = List.of(new TransacaoMensal("Aluguel", 900, false, LocalDate.now()));
        repo.adicionarTodos(mensais);
        assertEquals(3, repo.tamanho());
    }

    @Test
    void copiaParaColecaoDeSupertipoComSuper() {
        List<Object> destino = new ArrayList<>();
        repo.copiarPara(destino);
        assertEquals(2, destino.size());
    }

    @Test
    void buscaComPredicadoDeSupertipo() {
        java.util.function.Predicate<Object> naoNulo = o -> o != null;
        assertEquals(2, repo.buscar(naoNulo).size());
        assertEquals(1, repo.buscar(Transaction::isRevenue).size());
    }

    @Test
    void somaValores() {
        assertEquals(3400.0, repo.somar(Transaction::getValue));
        assertEquals(2600.0, repo.somar(Transaction::getSignedValue));
        assertEquals(2600.0, RepositorioGenerico.somarLista(repo.listar(), Transaction::getSignedValue));
    }

    @Test
    void funcionaComQualquerTipo() {
        RepositorioGenerico<String> textos = new RepositorioGenerico<>();
        textos.adicionar("a");
        textos.adicionar("bb");
        assertEquals(3.0, textos.somar(String::length));
    }
}
