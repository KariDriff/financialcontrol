package com.karidriff.service;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JOptionPane;

public class RegistraLog {
  private final String arqvLog = "log/log.txt";
  private final DateTimeFormatter formataDataHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

  public RegistraLog(String mensagem) {
    try (FileWriter log = new FileWriter(arqvLog, true)) {
      File logDir = new java.io.File("log");
      if (!logDir.exists()) {logDir.mkdirs();} // Cria a pasta de log caso não exista.

      log.append("[" + agora() + "] " + mensagem);
      log.close();
    } catch(Exception e) {
      JOptionPane.showMessageDialog(
        null,
        "Houve um erro ao resgistrar no log:\n" + e.getMessage(),
        "Erro",
        JOptionPane.ERROR_MESSAGE
      );
    }
  }

  private String agora() {return LocalDateTime.now().format(formataDataHora);}
}
