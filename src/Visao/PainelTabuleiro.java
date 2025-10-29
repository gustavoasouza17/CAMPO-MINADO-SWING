package Visao;

import Modelo.Tabuleiro;

import javax.swing.*;
import java.awt.*;

public class PainelTabuleiro extends JPanel { // JPanel -> container

    public PainelTabuleiro (Tabuleiro tabuleiro){
        setLayout(new GridLayout
                (tabuleiro.getQtdLinhas(), tabuleiro.getQtdColunas()));

        tabuleiro.paraCada(c -> add(new BotaoCampo(c)));

        tabuleiro.registrarObservador(e -> {

            SwingUtilities.invokeLater(() -> {
                if (e.isResultado()){
                    JOptionPane.showMessageDialog(this, "Você ganhou!");
                } else {
                    JOptionPane.showMessageDialog(this, "Você perdeu :(");
                }

                tabuleiro.reiniciarJogo();
            });
        });
    }
}
