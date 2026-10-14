package cat.uab.tqs.snake.controller;

import cat.uab.tqs.snake.model.Direccion;
import cat.uab.tqs.snake.model.Posicion;
import cat.uab.tqs.snake.model.Snake;
import cat.uab.tqs.snake.model.Tablero;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameControllerTest {
  //TECNICA: Particion equivalente - inicializacion del controlador y avance basico
  @Test
  public void testInicialitzacioIAvancDelJoc(){
    Tablero tablero = new Tablero(10,10);
    Snake snake = new Snake(5,5, Direccion.DERECHA);
    GameController controller= new GameController(tablero,snake);

    assertFalse(controller.isGameOver());
    assertEquals(new Posicion(5,5), controller.getSnake().getCabeza());

    //En cada tick del juego se avanza
    controller.actualitzar();

    assertFalse(controller.isGameOver());
    assertEquals(new Posicion(6,5), controller.getSnake().getCabeza());

  }
}
