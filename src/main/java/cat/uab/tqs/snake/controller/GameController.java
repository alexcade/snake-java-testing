package cat.uab.tqs.snake.controller;
import cat.uab.tqs.snake.model.Comida;
import cat.uab.tqs.snake.model.GeneradorAleatori;
import cat.uab.tqs.snake.model.Posicion;
import cat.uab.tqs.snake.model.Snake;
import cat.uab.tqs.snake.model.Tablero;

public class GameController {
  private final Tablero tablero;
  private final Snake snake;
  private final GeneradorAleatori generador;
  private boolean gameOver;
  private Comida comida;
  private int puntuacion;

  public GameController(Tablero tablero, Snake snake) {
    this(tablero, snake, null);
  }

  public GameController(Tablero tablero, Snake snake, GeneradorAleatori generador) {
    if(tablero==null||snake==null){
      throw new IllegalArgumentException("El tauler i la serp no poden ser nuls");
    }
    this.tablero = tablero;
    this.snake = snake;
    this.generador = generador;
    this.gameOver = false;
    if (generador != null) {
      this.comida = tablero.generarComidaLliure(snake, generador);
    }
  }

  public boolean isGameOver(){ return gameOver;}
  public Snake getSnake(){return snake;}
  public Tablero getTablero(){return tablero;}
  public Comida getComida(){return comida;}
  public int getPuntuacion(){return puntuacion;}

  //TECNICA:Cicle principal d'actualitzacio del joc
  public void actualitzar(){
    if(gameOver){
      return;
    }
    snake.avanzar();

    Posicion cabeza=snake.getCabeza();
    if (!tablero.estaDentro(cabeza) || snake.chocaConCuerpo()) {
      gameOver = true;
      return;
    }

    if (comida != null && cabeza.equals(comida.getPosicion())) {
      puntuacion++;
      if (!tablero.hiHaCasellaLliure(snake)) {
        comida = null;
        gameOver = true;
        return;
      }
      snake.crecer();
      comida = tablero.generarComidaLliure(snake, generador);
    }
  }

  public void reiniciar() {
    snake.reiniciar();
    gameOver = false;
    puntuacion = 0;
    if (generador != null) {
      comida = tablero.generarComidaLliure(snake, generador);
    }
  }
}
