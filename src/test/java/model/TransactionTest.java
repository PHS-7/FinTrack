package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TransactionTest {

    @Test
    void criaTransacaoComOsDadosInformados() {
        Transaction t = new Transaction("Salário", 3000.0, true, LocalDate.of(2025, 11, 5));

        assertEquals("Salário", t.getDescription());
        assertEquals(3000.0, t.getValue());
        assertTrue(t.isRevenue());
        assertEquals(LocalDate.of(2025, 11, 5), t.getDate());
    }

    @Test
    void valorComSinalDependeDoTipo() {
        assertEquals(100.0, new Transaction("a", 100.0, true, LocalDate.now()).getSignedValue());
        assertEquals(-100.0, new Transaction("b", 100.0, false, LocalDate.now()).getSignedValue());
    }

    @Test
    void tipoEhExibidoComoTexto() {
        assertEquals("Receita", new Transaction("a", 1, true, LocalDate.now()).getType());
        assertEquals("Despesa", new Transaction("b", 1, false, LocalDate.now()).getType());
    }

    @Test
    void transacaoMensalEhUmaTransaction() {
        Transaction t = new TransacaoMensal("Aluguel", 900.0, false, LocalDate.now());

        assertTrue(t instanceof Transaction);
        assertFalse(t.isRevenue());
    }
}
