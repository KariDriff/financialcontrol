package com.karidriff.view.Contas;

import java.awt.Dimension;
import java.io.File;
import java.util.Scanner;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** 
 * Serve apenas para listar as contas no arquivo.
 * 
 * @author Kaio A. Souza
 */
public class ListaContas extends JFrame {
  private final String arqvConta = "database/contas.data";
  public ListaContas() {
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    this.setResizable(false); // Impede o usuário de mexer no tamanho da janela.
    this.setTitle("Contas");
    iniciarComponentes();
    this.pack(); // Ajusta o tamanho da janela ao conteúdo
    this.setMinimumSize(new Dimension(450, 250)); // Define um tamanho mínimo
    this.setVisible(true);
    this.setLocationRelativeTo(null);
  }

  private void iniciarComponentes() {
    String[] colunas = {"id", "nome", "tipo", "Ativado"};
    String[][] dados = null;

    try {
      // Conta o número de linhas do arquivo para definir o tamanho do array de dados
      Scanner scanLines = new Scanner(new File(arqvConta));
      int linhas = 0;
      while (scanLines.hasNextLine()) {
        scanLines.nextLine();
        linhas++;
      }
      scanLines.close();

      // Abre outro scan para, agora, ler os dados do arquivo
      Scanner scanData = new Scanner(new File(arqvConta));

      dados = new String[linhas][colunas.length];
      int x = 0;
      // Lê cada linha do arquivo e separa os campos.
      while (scanData.hasNextLine()) {
        String linha = scanData.nextLine();
        String[] partes = linha.split("\\|");

        // Substitui os valores boolean em palavras em português.
        if ("true".equals(partes[3])) {
          partes[3] = "Sim";
        } else if ("false".equals(partes[3])) {
          partes[3] = "Não";
        }

        // Preenche o array de dados com os campos lidos.
        for (int y = 0; y < colunas.length && y < partes.length; y++) {
          dados[x][y] = partes[y];
        } x++;
      }
      scanData.close();
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Houve um erro:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );

      // Em caso de erro, cria um array vazio
      dados = new String[0][colunas.length];
    }

    JScrollPane scrollPane = new JScrollPane(new JTable(dados, colunas));
    this.add(scrollPane); // Adiciona o JScrollPane ao JFrame

    this.revalidate();
    this.repaint();
  }
}
