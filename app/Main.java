package app;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import controller.FinTracker;
import exceptions.EntradaInvalidaException;
import model.Transaction;
import model.TransacaoMensal;
import utils.Formatador;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FinTracker finTracker = new FinTracker();
        int opcao = 0;

        while (opcao != 5) {
            System.out.println("===== FINTRACK - SEU CONTROLE FINANCEIRO =====");
            System.out.println("1. Adicionar nova transação");
            System.out.println("2. Listar transações");
            System.out.println("3. Mostrar saldo atual");
            System.out.println("4. Remover transação");
            System.out.println("5. Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1:
                        adicionarTransacao(scanner, finTracker);
                        break;
                    case 2:
                        listarTransacoes(finTracker);
                        break;
                    case 3:
                        mostrarSaldo(finTracker);
                        break;
                    case 4:
                        removerTransacao(scanner, finTracker);
                        break;
                    case 5:
                        System.out.println("Encerrando o programa...");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            } catch (EntradaInvalidaException e) {
                System.out.println(e.getMessage());
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void adicionarTransacao(Scanner scanner, FinTracker finTracker) {
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        System.out.print("Valor: ");
        double valor = Double.parseDouble(scanner.nextLine().replace(",", "."));

        System.out.print("É receita? (s/n): ");
        boolean ehReceita = scanner.nextLine().trim().equalsIgnoreCase("s");

        System.out.print("É transação mensal? (s/n): ");
        boolean ehMensal = scanner.nextLine().trim().equalsIgnoreCase("s");

        Transaction transacao;
        if (ehMensal) {
            transacao = new TransacaoMensal();
        } else {
            transacao = new Transaction();
        }

        transacao.setDescription(descricao);
        transacao.setValue(valor);
        transacao.setRevenue(ehReceita);
        transacao.setDate(LocalDate.now());

        finTracker.adicionarTransacao(transacao);
        System.out.println("Transação adicionada com sucesso.");
    }

    private static void listarTransacoes(FinTracker finTracker) {
        List<Transaction> transacoes = finTracker.listarTransacoes();

        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma transação cadastrada.");
            return;
        }

        for (int i = 0; i < transacoes.size(); i++) {
            Transaction t = transacoes.get(i);
            String tipo = t.isRevenue() ? "Receita" : "Despesa";
            System.out.println(
                (i + 1) + " - " +
                t.getDescription() + " | " +
                tipo + " | " +
                Formatador.formatarMoeda(t.getValue()) + " | " +
                Formatador.formatarData(t.getDate())
            );
        }
    }

    private static void mostrarSaldo(FinTracker finTracker) {
        System.out.println("Saldo atual: " + Formatador.formatarMoeda(finTracker.calcularSaldoTotal()));
    }

    private static void removerTransacao(Scanner scanner, FinTracker finTracker) {
        List<Transaction> transacoes = finTracker.listarTransacoes();

        if (transacoes.isEmpty()) {
            System.out.println("Nenhuma transação para remover.");
            return;
        }

        listarTransacoes(finTracker);
        System.out.print("Digite o número da transação que deseja remover: ");

        int indice = Integer.parseInt(scanner.nextLine()) - 1;

        boolean removida = finTracker.removerTransacao(indice);
        if (removida) {
            System.out.println("Transação removida com sucesso.");
        } else {
            System.out.println("Índice inválido.");
        }
    }
}