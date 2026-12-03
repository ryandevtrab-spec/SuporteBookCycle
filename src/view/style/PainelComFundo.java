/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view.style;

import java.awt.Graphics;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class PainelComFundo extends JPanel {
    private Image imagemFundo;

    // Construtor que recebe o caminho da imagem
    public PainelComFundo(String caminhoImagem) {
        try {
            this.imagemFundo = new ImageIcon(caminhoImagem).getImage();
        } catch (Exception e) {
            System.err.println("Erro ao carregar a imagem de fundo: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Desenha o fundo padrão primeiro
        
        if (imagemFundo != null) {
            // Desenha a imagem esticando para caber no tamanho exato do painel
            g.drawImage(imagemFundo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
