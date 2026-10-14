package cat.uab.tqs.snake.controller;
import cat.uab.tqs.snake.model.Posicion;
import cat.uab.tqs.snake.model.Snake;
import cat.uab.tqs.snake.model.Tablero;

public class GameController {
  private final Tablero tablero;
  private final Snake snake;
  private boolean gameOver;

  public GameController(Tablero tablero, Snake snake) {
    if(tablero==null||snake==null){
      throw new IllegalArgumentException("El tauler i la serp no poden ser nuls");
    }
    this.tablero = tablero;
    this.snake = snake;
    this.gameOver = false;
  }

  public boolean isGameOver(){ return gameOver;}
  public Snake getSnake(){return snake;}
  public Tablero getTablero(){return tablero;}

  //TECNICA:Cicle principal d'actualitzacio del joc
  public void actualitzar(){
    if(gameOver){
      return;
    }
    snake.avanzar();

    Posicion cabeza=snake.getCabeza();
    if(!tablero.estaDentro(cabeza)||snake.chocaConCuerpo())
      gameOver=true;
  }

  public void reiniciar(){ this.gameOver=false;}
}
