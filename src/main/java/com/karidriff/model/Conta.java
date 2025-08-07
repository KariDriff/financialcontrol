package com.karidriff.model;

import com.karidriff.service.RegistraLog;

import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;

import javax.swing.JOptionPane;

/**
 * Faz operações com as contas.
 * 
 * @author Kaio A. Souza
 */
public class Conta {
  private String nome, tipo;
  private final String arqvConta = "database/contas.data";
  private boolean isAtivo;

  public Conta() {}

  public Conta(String nome, String tipo, boolean isAtivo) {
    this.nome = nome;
    this.tipo = tipo;
    this.isAtivo = isAtivo;
  }

  /**
   * Adiciona uma nova conta.
   * 
   * @param nome    (String)  - O nome da conta.
   * @param tipo    (String)  - O tipo da conta.
   * @param isAtivo (boolean) - Se a conta está ativa.
   */
  public void adicionarConta(String nome, String tipo, boolean isAtivo) {
    int nextId = 0;

    // Cria o arquivo caso ele não exista.
    try {
      File file = new File(arqvConta);
      if (!file.exists()) {
        file.getParentFile().mkdirs();
        file.createNewFile();
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Houve um erro:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }
    // Lê o arquivo de contas e copia o último ID registrado.
    try (Scanner scan = new Scanner(new File(arqvConta))) {
      String linha = "";

      // Escaneia todo o arquivo até a última linha.
      while (scan.hasNextLine()) {linha = scan.nextLine();}

      // Divide a linha e copia o ID.
      if (!linha.isEmpty()) {
        String[] partes = linha.split("\\|");
        if (partes.length > 0 && !partes[0].isEmpty()) {nextId = Integer.parseInt(partes[0]) + 1;}
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao ler arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

    // Adiciona a conta com um ID incrementado.
    try (FileWriter writer = new FileWriter(arqvConta, true)) {
      writer.append(nextId + "|" + nome + "|" + tipo + "|" + isAtivo + "\n");
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao ler arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

    // Registra no log.
    String log = "Conta de ID " + nextId + "e nome " + nome + " foi adicionada.";
    new RegistraLog(log);
  }

  /**
   * Atualiza uma conta existente.
   * 
   * @param id      (short)   - O ID da conta.
   * @param nome    (String)  - O nome da conta.
   * @param tipo    (String)  - O tipo da conta.
   * @param isAtivo (boolean) - Se a conta está ativa ou não.
   */
  public void atualizaConta(int id, String nome, String tipo, boolean isAtivo) {
    StringBuilder novoConteudo = new StringBuilder(); // Prepara pra montar a string da nova conta
    boolean linhaEncontrada = false;

    // Try-With-Resources pra poupar linhas :)
    try  (Scanner scan = new Scanner(new File(arqvConta))) {
      // Analisa o arquivo linha por linha até encontrar uma linha com o ID correspondente
      while (scan.hasNext()) {
        // Recebe a linha e a divide
        String linha = scan.nextLine();
        String[] partes = linha.split("\\|");

        /*
         * Checa se a linha está vazia e se a primeira parte (onde fica o ID)
         * corresponde ao ID fornecido. Caso contrário, guarda a linha no StringBuilder.
         */
        if (partes.length > 0 && !partes[0].isEmpty() && Integer.parseInt(partes[0]) == id) {
          novoConteudo.append(id).append("|")
                      .append(nome).append("|")
                      .append(tipo).append("|") 
                      .append(isAtivo).append("\n");
          linhaEncontrada = true;
        } else {
          novoConteudo.append(linha).append("\n");
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao ler arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

      // Mostra um erro caso não encontre a conta.
      if (!linhaEncontrada) {
        JOptionPane.showMessageDialog(
          null, 
          "Conta não encontrada! Verifique o ID.", 
          "Erro",
          JOptionPane.ERROR_MESSAGE
        );
        return;
      }
      
    // Salvando o arquivo com TryWithResources também :P
    try (FileWriter editaConta = new FileWriter(arqvConta, false)) {
      editaConta.write(novoConteudo.toString());
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao salvar arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

    // Registra no log.
    String log = "Conta de ID " + id + " foi atualizada.";
    new RegistraLog(log);
  }

  /**
   * Exclui uma conta :/
   * 
   * @param id (int) - O ID da conta a ser excluída.
   */
  public void excluiConta(int id) {
    // Pede confirmação ao usuário caso realmente queira fazer isso.
    int resposta = JOptionPane.showConfirmDialog(
      null,
      "Tem certeza de que quer apagar a conta?",
      "Confirmação",
      JOptionPane.YES_NO_OPTION
    );
    if (resposta != JOptionPane.YES_OPTION) {return;} // Se sim, impede o método de prosseguir.

    StringBuilder novoConteudo = new StringBuilder(); // Prepara pra montar a string do arquivo.
    boolean linhaEncontrada = false;

    try (Scanner scan = new Scanner(new File(arqvConta))) {
      // Analisa o arquivo linha por linha até encontrar uma linha com o ID correspondente.
      while (scan.hasNext()) {
        // Recebe a linha e a divide
        String linha = scan.nextLine();
        String[] partes = linha.split("\\|");

        /*
         * Checa se a linha está vazia e se a primeira parte (onde fica o ID)
         * corresponde ao ID fornecido. Caso contrário, guarda a linha no StringBuilder.
         */
        if (partes.length > 0 && !partes[0].isEmpty() && Integer.parseInt(partes[0]) == id) {
          // Não adiciona ao StringBuilder, apagando a conta e não deixando uma linha vazia.
          linhaEncontrada = true;
        } else {
          novoConteudo.append(linha).append("\n");
        }
      }
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao ler arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

    // Mostra um erro caso não encontre a conta.
    if (!linhaEncontrada) {
      JOptionPane.showMessageDialog(
        null,
        "Conta não encontrada! Verifique o ID.",
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
      return;
    }

    try (FileWriter excluiConta = new FileWriter(arqvConta, false)) {
      excluiConta.write(novoConteudo.toString());
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Erro ao salvar arquivo:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }

    // Registra no log.
    String log = "Conta de ID " + id + " foi excluída.";
    new RegistraLog(log);
  }

  // Getters e Setters

  public String getNome() {return this.nome;}
  public void setNome(String nome) {this.nome = nome;}

  public String getTipo() {return this.tipo;}
  public void setTipo(String tipo) {this.tipo = tipo;}

  public boolean isIsAtivo() {return this.isAtivo;}
  public boolean getIsAtivo() {return this.isAtivo;}
  public void setIsAtivo(boolean isAtivo) {this.isAtivo = isAtivo;}
}
