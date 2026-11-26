package cat.uab.tqs.snake.view;

import cat.uab.tqs.snake.controller.GameController;
import cat.uab.tqs.snake.model.Comida;
import cat.uab.tqs.snake.model.Posicion;
import cat.uab.tqs.snake.model.Tablero;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

public class SnakePanel extends JPanel {
    private static final int TAMANO_CASILLA = 24;
    private final GameController controller;

    public SnakePanel(GameController controller) {
        this.controller = controller;
        Tablero tablero = controller.getTablero();
        setPreferredSize(new Dimension(tablero.getAncho() * TAMANO_CASILLA,
            tablero.getAlto() * TAMANO_CASILLA));
        setBackground(new Color(24, 32, 42));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Tablero tablero = controller.getTablero();

        g.setColor(new Color(40, 50, 62));
        for (int x = 0; x <= tablero.getAncho(); x++) {
            g.drawLine(x * TAMANO_CASILLA, 0, x * TAMANO_CASILLA, getHeight());
        }
        for (int y = 0; y <= tablero.getAlto(); y++) {
            g.drawLine(0, y * TAMANO_CASILLA, getWidth(), y * TAMANO_CASILLA);
        }

        Comida comida = controller.getComida();
        if (comida != null) {
            dibujarCasilla(g, comida.getPosicion(), new Color(242, 112, 93));
        }
        for (Posicion segmento : controller.getSnake().getCuerpo()) {
            dibujarCasilla(g, segmento, new Color(88, 190, 133));
        }
        dibujarCasilla(g, controller.getSnake().getCabeza(), new Color(158, 232, 165));
    }

    private void dibujarCasilla(Graphics g, Posicion posicion, Color color) {
        int x = posicion.getX() * TAMANO_CASILLA;
        // El Model incrementa Y al subir; Swing dibuja Y hacia abajo.
        int y = (controller.getTablero().getAlto() - 1 - posicion.getY()) * TAMANO_CASILLA;
        g.setColor(color);
        g.fillRoundRect(x + 2, y + 2, TAMANO_CASILLA - 4, TAMANO_CASILLA - 4, 6, 6);
    }
}
