package cat.uab.tqs.snake;

import cat.uab.tqs.snake.controller.GameController;
import cat.uab.tqs.snake.model.Direccion;
import cat.uab.tqs.snake.model.GeneradorAleatori;
import cat.uab.tqs.snake.model.Snake;
import cat.uab.tqs.snake.model.Tablero;
import cat.uab.tqs.snake.view.SnakeWindow;
import java.util.Random;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tablero tablero = new Tablero(20, 20);
            Snake snake = new Snake(10, 10, Direccion.DERECHA);
            GeneradorAleatori generador = new Random()::nextInt;
            GameController controller = new GameController(tablero, snake, generador);
            SnakeWindow ventana = new SnakeWindow(controller, snake::cambiarDireccion);
            ventana.mostrar();
        });
    }
}
