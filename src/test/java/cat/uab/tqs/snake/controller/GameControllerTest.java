package cat.uab.tqs.snake.controller;

import cat.uab.tqs.snake.model.Direccion;
import cat.uab.tqs.snake.model.GeneradorAleatori;
import cat.uab.tqs.snake.model.Posicion;
import cat.uab.tqs.snake.model.Snake;
import cat.uab.tqs.snake.model.Tablero;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameControllerTest {
  // TECNICA: transicion de estado - el consumo terminal no deja crecimiento diferido.
  @Test
  void testUltimoConsumoNoDejaCrecimientoPendiente() {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    var coordenadas = List.of(1, 0, 1, 1, 0, 1, 0, 0).iterator();
    GameController controller = new GameController(tablero, snake, limite -> coordenadas.next());

    controller.actualitzar();
    snake.cambiarDireccion(Direccion.ARRIBA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.IZQUIERDA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.ABAJO);
    controller.actualitzar();

    assertEquals(List.of(new Posicion(0, 0), new Posicion(0, 1),
        new Posicion(1, 1), new Posicion(1, 0)), snake.getCuerpo());
    assertEquals(4, controller.getPuntuacion());
    assertTrue(controller.isGameOver());
    assertNull(controller.getComida());
    assertFalse(tablero.hiHaCasellaLliure(snake));

    // Sonda del Model, no un tick de partida: avanzar hacia la cola debe conservar
    // la longitud. Si quedara crecimiento pendiente, aparecerian cinco segmentos.
    snake.cambiarDireccion(Direccion.DERECHA);
    snake.avanzar();

    assertEquals(4, snake.getCuerpo().size());
    assertEquals(List.of(new Posicion(1, 0), new Posicion(0, 0),
        new Posicion(0, 1), new Posicion(1, 1)), snake.getCuerpo());
  }

  // TECNICA: transicion de estado y valor limite - consumo con el tablero completo.
  // TECNICA: Path Coverage - P7: consume, suma y termina sin espacio para nueva comida.
  @Test
  void testConsumirUltimaComidaTerminaPartidaAlLlenarTablero() {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(2)).thenReturn(1, 0, 1, 1, 0, 1, 0, 0);
    GameController controller = new GameController(tablero, snake, generador);

    controller.actualitzar(); // Come en (1, 0).
    snake.cambiarDireccion(Direccion.ARRIBA);
    controller.actualitzar(); // Come en (1, 1).
    snake.cambiarDireccion(Direccion.IZQUIERDA);
    controller.actualitzar(); // Come en (0, 1), con crecimiento pendiente.
    snake.cambiarDireccion(Direccion.ABAJO);

    assertEquals(3, snake.getCuerpo().size());
    assertEquals(3, controller.getPuntuacion());
    assertEquals(new Posicion(0, 0), controller.getComida().getPosicion());
    assertTrue(tablero.hiHaCasellaLliure(snake));
    assertFalse(controller.isGameOver());

    assertDoesNotThrow(controller::actualitzar);

    assertEquals(List.of(new Posicion(0, 0), new Posicion(0, 1),
        new Posicion(1, 1), new Posicion(1, 0)), snake.getCuerpo());
    assertEquals(4, controller.getPuntuacion());
    assertTrue(controller.isGameOver());
    assertNull(controller.getComida());
    assertFalse(tablero.hiHaCasellaLliure(snake));
    org.mockito.Mockito.verify(generador, org.mockito.Mockito.times(8)).obtenirEnter(2);
  }

  // REGRESION: tras llenar el tablero, los siguientes ticks conservan el estado final.
  // TECNICA: Path Coverage - P1: las llamadas posteriores retornan antes de avanzar.
  @Test
  void testActualitzarTrasLlenarTableroNoModificaEstadoFinal() {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(2)).thenReturn(1, 0, 1, 1, 0, 1, 0, 0);
    GameController controller = new GameController(tablero, snake, generador);

    controller.actualitzar();
    snake.cambiarDireccion(Direccion.ARRIBA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.IZQUIERDA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.ABAJO);
    controller.actualitzar();

    assertTrue(controller.isGameOver());
    assertFalse(tablero.hiHaCasellaLliure(snake));
    assertEquals(4, controller.getPuntuacion());
    assertNull(controller.getComida());
    Posicion cabezaFinal = snake.getCabeza();
    List<Posicion> cuerpoFinal = snake.getCuerpo();
    Direccion direccionFinal = snake.getDireccion();
    int puntuacionFinal = controller.getPuntuacion();

    for (int i = 0; i < 3; i++) {
      assertDoesNotThrow(controller::actualitzar);

      assertEquals(cabezaFinal, snake.getCabeza());
      assertEquals(cabezaFinal.getX(), snake.getX());
      assertEquals(cabezaFinal.getY(), snake.getY());
      assertEquals(cuerpoFinal, snake.getCuerpo());
      assertEquals(direccionFinal, snake.getDireccion());
      assertEquals(puntuacionFinal, controller.getPuntuacion());
      assertTrue(controller.isGameOver());
      assertNull(controller.getComida());
    }
    org.mockito.Mockito.verify(generador, org.mockito.Mockito.times(8)).obtenirEnter(2);
  }

  // TECNICA: transicion de estado - salir de game over al reiniciar.
  @Test
  void testReiniciarQuitaGameOver() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(9, 5, Direccion.DERECHA);
    GameController controller = new GameController(tablero, snake);

    controller.actualitzar();
    assertTrue(controller.isGameOver());

    controller.reiniciar();

    assertFalse(controller.isGameOver());
  }

  // TECNICA: transicion de estado - restaurar el estado inicial de la serpiente.
  @Test
  void testReiniciarRestauraSerpiente() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(3, 4, Direccion.DERECHA);
    GameController controller = new GameController(tablero, snake);
    snake.cambiarDireccion(Direccion.ARRIBA);
    snake.crecer();
    controller.actualitzar();
    snake.crecer();

    controller.reiniciar();

    assertEquals(List.of(new Posicion(3, 4)), snake.getCuerpo());
    assertEquals(Direccion.DERECHA, snake.getDireccion());

    controller.actualitzar();

    assertEquals(List.of(new Posicion(4, 4)), snake.getCuerpo());
  }

  // CASO DE PRUEBA: reinicio de la puntuacion despues de consumir comida
  @Test
  void testReiniciarPonePuntuacionACero() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(10)).thenReturn(6, 5, 8, 8);
    GameController controller = new GameController(tablero, snake, generador);
    controller.actualitzar();
    assertEquals(1, controller.getPuntuacion());

    controller.reiniciar();

    assertEquals(0, controller.getPuntuacion());
  }

  // CASO DE PRUEBA: al reiniciar se descarta la casilla de la cabeza restaurada
  @Test
  void testReiniciarGeneraComidaLibreParaLaSerpienteInicial() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    // Comida inicial, reposicion, cabeza restaurada y casilla libre.
    when(generador.obtenirEnter(10)).thenReturn(6, 5, 8, 8, 5, 5, 7, 7);
    GameController controller = new GameController(tablero, snake, generador);
    controller.actualitzar();
    assertEquals(new Posicion(8, 8), controller.getComida().getPosicion());

    controller.reiniciar();

    Posicion posicion = controller.getComida().getPosicion();
    assertEquals(new Posicion(7, 7), posicion);
    assertTrue(tablero.estaDentro(posicion));
    assertFalse(snake.getCuerpo().contains(posicion));
  }

  // TECNICA: Transicion de estado - de game over a una partida nueva tras puntuar
  @Test
  void testReiniciarPartidaConComidaTrasChocar() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(8, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(10)).thenReturn(9, 5, 6, 6, 7, 7);
    GameController controller = new GameController(tablero, snake, generador);
    controller.actualitzar(); // Come antes de chocar con la pared.
    controller.actualitzar();
    assertTrue(controller.isGameOver());
    assertEquals(1, controller.getPuntuacion());

    controller.reiniciar();

    assertFalse(controller.isGameOver());
    assertEquals(0, controller.getPuntuacion());
    assertEquals(List.of(new Posicion(8, 5)), snake.getCuerpo());
    Posicion posicion = controller.getComida().getPosicion();
    assertTrue(tablero.estaDentro(posicion));
    assertFalse(snake.getCuerpo().contains(posicion));
  }

  // TECNICA: particion equivalente - tick sin consumo.
  // TECNICA: Path Coverage - P5: comida presente, cabeza en otra posicion.
  @Test
  void testTickSinConsumoMantieneComidaYPuntuacion() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GameController controller = new GameController(tablero, snake, limite -> 8);

    assertEquals(0, controller.getPuntuacion());
    assertEquals(new Posicion(8, 8), controller.getComida().getPosicion());

    controller.actualitzar();

    assertEquals(new Posicion(6, 5), snake.getCabeza());
    assertEquals(1, snake.getCuerpo().size());
    assertEquals(0, controller.getPuntuacion());
    assertEquals(new Posicion(8, 8), controller.getComida().getPosicion());
  }

  // TECNICA: transicion de estado - consumo y crecimiento diferido.
  // TECNICA: Path Coverage - P6: consume con espacio, programa crecimiento y repone comida.
  @Test
  void testConsumirComidaPuntuaYProgramaCrecimiento() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(10)).thenReturn(6, 5, 8, 8);
    GameController controller = new GameController(tablero, snake, generador);

    controller.actualitzar();

    assertEquals(1, controller.getPuntuacion());
    assertEquals(1, snake.getCuerpo().size());

    snake.avanzar();

    assertEquals(2, snake.getCuerpo().size());
  }

  // TECNICA: Mock / Test Double - reposicion de comida tras descartar una casilla ocupada
  @Test
  void testReponerComidaEnCasillaLibreTrasConsumo() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    // Comida inicial, candidata ocupada por la cabeza y candidata libre.
    when(generador.obtenirEnter(10)).thenReturn(6, 5, 6, 5, 8, 7);
    GameController controller = new GameController(tablero, snake, generador);

    controller.actualitzar();

    assertNotNull(controller.getComida());
    Posicion nuevaPosicion = controller.getComida().getPosicion();
    assertEquals(new Posicion(8, 7), nuevaPosicion);
    assertFalse(snake.getCuerpo().contains(nuevaPosicion));
  }

  // TECNICA: transicion de estado - dos consumos consecutivos.
  @Test
  void testAcumularPuntuacionEnConsumosSucesivos() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GeneradorAleatori generador = mock(GeneradorAleatori.class);
    when(generador.obtenirEnter(10)).thenReturn(6, 5, 7, 5, 8, 5);
    GameController controller = new GameController(tablero, snake, generador);

    assertEquals(0, controller.getPuntuacion());

    controller.actualitzar();

    assertEquals(1, controller.getPuntuacion());
    assertEquals(new Posicion(7, 5), controller.getComida().getPosicion());

    controller.actualitzar();

    assertEquals(2, controller.getPuntuacion());
    assertEquals(new Posicion(8, 5), controller.getComida().getPosicion());
  }

  //TECNICA: Particion equivalente - inicializacion del controlador y avance basico
  // TECNICA: Path Coverage - P4: avance valido sin comida; cortocircuito del consumo.
  @Test
  public void testInicialitzacioIAvancDelJoc(){
    Tablero tablero = new Tablero(10,10);
    Snake snake = new Snake(5,5, Direccion.DERECHA);
    GameController controller= new GameController(tablero,snake);

    assertSame(tablero, controller.getTablero());
    assertFalse(controller.isGameOver());
    assertEquals(new Posicion(5,5), controller.getSnake().getCabeza());

    //En cada tick del juego se avanza
    controller.actualitzar();

    assertFalse(controller.isGameOver());
    assertEquals(new Posicion(6,5), controller.getSnake().getCabeza());

  }
  // TECNICA: Test Double amb Mockito - Deteccio de col·lisio i transicio a Game Over (v2)
  // TECNICA: Path Coverage - P2: fuera del tablero; no se evalua autocolision ni consumo.
  @Test
  public void testGameOverQuanLaSerpSurtDelTaulerAmbMockito() {
    Tablero mockTablero = org.mockito.Mockito.mock(Tablero.class);
    Snake snake = new Snake(9, 5, Direccion.DERECHA);

    // Configurem el Mock de Mockito: qualsevol posicio retornara false (fora de limits)
    org.mockito.Mockito.when(mockTablero.estaDentro(org.mockito.ArgumentMatchers.any(Posicion.class)))
        .thenReturn(false);

    GameController controller = new GameController(mockTablero, snake);

    assertFalse(controller.isGameOver());

    // Al tick seguent, la serp avanca i el mock del tauler indica que esta a fora
    controller.actualitzar();

    assertTrue(controller.isGameOver());
    // Verifiquem que el controlador ha consultat el tauler exactament 1 cop
    org.mockito.Mockito.verify(mockTablero, org.mockito.Mockito.times(1))
        .estaDentro(org.mockito.ArgumentMatchers.any(Posicion.class));
  }

  // TECNICA: Disseny per Contracte (DbC) - Precondicions nul·les al controlador
  @Test
  void testConstructorGameControllerNullLlançaExcepcio() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);

    assertThrows(IllegalArgumentException.class, () -> new GameController(null, snake));
    assertThrows(IllegalArgumentException.class, () -> new GameController(tablero, null));
  }

  // TECNICA: Path Coverage - P3: autocolision dentro del tablero; P1: llamada tras Game Over.
  @Test
  void testActualitzarEnGameOverYAutocolisio() {
    Tablero tablero = new Tablero(10, 10);
    Snake snake = new Snake(5, 5, Direccion.DERECHA);
    GameController controller = new GameController(tablero, snake);

    // Fem créixer la serp fins a 5 segments i la fem xocar amb si mateixa
    for (int i = 0; i < 4; i++) {
      snake.crecer();
      controller.actualitzar();
    }
    snake.cambiarDireccion(Direccion.ARRIBA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.IZQUIERDA);
    controller.actualitzar();
    snake.cambiarDireccion(Direccion.ABAJO);
    controller.actualitzar();

    assertTrue(controller.isGameOver());
    Posicion posFinal = snake.getCabeza();

    // Cridar a actualitzar() un cop en Game Over no mou la serp (branca return inicial)
    controller.actualitzar();
    assertEquals(posFinal, snake.getCabeza());
  }
}
