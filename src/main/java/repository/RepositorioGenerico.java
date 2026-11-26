package repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * Repositório em memória genérico, usado para listar, filtrar e somar registros.
 */
public class RepositorioGenerico<T> {

    private final List<T> itens = new ArrayList<>();

    public void adicionar(T item) {
        itens.add(item);
    }

    /** ? extends T: aceita qualquer coleção cujos elementos sejam T ou subclasses (produtor). */
    public void adicionarTodos(Collection<? extends T> novos) {
        itens.addAll(novos);
    }

    public boolean remover(T item) {
        return itens.remove(item);
    }

    public List<T> listar() {
        return Collections.unmodifiableList(itens);
    }

    /** ? super T: o predicado pode ser escrito para T ou para qualquer superclasse de T. */
    public List<T> buscar(Predicate<? super T> filtro) {
        List<T> resultado = new ArrayList<>();
        for (T item : itens) {
            if (filtro.test(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    /** ? super T: o destino pode ser uma coleção de T ou de qualquer superclasse de T (consumidor). */
    public void copiarPara(Collection<? super T> destino) {
        destino.addAll(itens);
    }

    public double somar(ToDoubleFunction<? super T> extrator) {
        double total = 0.0;
        for (T item : itens) {
            total += extrator.applyAsDouble(item);
        }
        return total;
    }

    public void limpar() {
        itens.clear();
    }

    public int tamanho() {
        return itens.size();
    }

    /** Método genérico com curinga: soma qualquer lista de subtipos de T. */
    public static <E> double somarLista(List<? extends E> lista, ToDoubleFunction<? super E> extrator) {
        double total = 0.0;
        for (E item : lista) {
            total += extrator.applyAsDouble(item);
        }
        return total;
    }
}
