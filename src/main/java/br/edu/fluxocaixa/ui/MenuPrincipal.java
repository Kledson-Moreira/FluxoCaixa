
package br.edu.fluxocaixa.ui;

import java.util.Scanner;

public class MenuPrincipal {

    private final Scanner scanner;

    public MenuPrincipal() {
        this.scanner = new Scanner(System.in);
    }

    public int exibirMenu() {

        System.out.println("\n================================");
        System.out.println("       SISTEMA FLUXOCAIXA");
        System.out.println("================================");
        System.out.println("1 - Cadastrar categoria");
        System.out.println("2 - Cadastrar entrada");
        System.out.println("3 - Cadastrar saída");
        System.out.println("4 - Listar lançamentos");
        System.out.println("5 - Consultar relatório financeiro");
        System.out.println("6 - Consultar saldo atual");
        System.out.println("7 - Relatório por categoria");
        System.out.println("8 - Editar lançamento");
        System.out.println("9 - Excluir categoria");
        System.out.println("10 - Excluir lançamento");
        System.out.println("0 - Sair");
        System.out.println("================================");
        System.out.print("Escolha uma opção: ");

        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    public void aguardar() {
        System.out.println("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }

    public void fechar() {
        scanner.close();
    }
}
