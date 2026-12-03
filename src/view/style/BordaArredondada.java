package view.style;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.border.Border;

public class BordaArredondada implements Border {
    private int raio;
    private Color cor;
    private int espessura;

    // Construtor SEM cor (apenas aplica o arredondamento/espaçamento invisível)
    public BordaArredondada(int raio) {
        this(null, raio, 0);
    }

    // Construtor COM cor e espessura
    public BordaArredondada(Color cor, int raio, int espessura) {
        this.cor = cor;
        this.raio = raio;
        this.espessura = espessura;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        // Se não houver cor ou espessura, não desenha nenhuma linha de contorno
        if (cor == null || espessura <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(cor);
            g2.setStroke(new BasicStroke(espessura));

            float ajuste = espessura / 2.0f;
            RoundRectangle2D.Float retangulo = new RoundRectangle2D.Float(
                    x + ajuste,
                    y + ajuste,
                    width - espessura,
                    height - espessura,
                    raio,
                    raio
            );

            g2.draw(retangulo);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        int padding = (raio / 2) + espessura;
        return new Insets(padding, padding, padding, padding);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}