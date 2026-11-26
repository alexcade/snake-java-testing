package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.LinkedList;
import java.util.Queue;
import static org.junit.jupiter.api.Assertions.*;

public class GeneradorComidaTest {
  // TECNICA: Loop Testing - primer intento, varios, penultimo y ultimo (N=8).
  @ParameterizedTest(name = "Comida en intento {0} de 8")
  @CsvSource({"1", "3", "7", "8"})
  void testLoopGeneracionEncuentraComidaEnIntentoControlado(int intentoLibre) {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    MockGeneradorAleatori generador = new MockGeneradorAleatori();
    for (int i = 1; i < intentoLibre; i++) {
      generador.afegirSequencia(0, 0);
    }
    generador.afegirSequencia(1, 1);

    Comida comida = tablero.generarComidaLliure(snake, generador);

    assertEquals(new Posicion(1, 1), comida.getPosicion());
    assertEquals(2 * intentoLibre, generador.llamadas);
  }

  //MOCK PROPI MANUAL (Sense Mockito)
  private static class MockGeneradorAleatori implements GeneradorAleatori{
    private final Queue<Integer> valors = new LinkedList<>();
    private int llamadas;

    public void afegirSequencia(int... valorsSeq){
      for(int v: valorsSeq){
        valors.add(v);
      }
    }

    @Override
    public int obtenirEnter(int maximExclusiu) {
      llamadas++;
      if(valors.isEmpty()){
        return 0;
      }
      return valors.poll();
    }
  }

  //TECNICA: Test Double (Mock Object manual al Model) - Generacio en casella lliure (v1)
  @Test
  public void testGenerarMenjarEnCasellaLliureAmbMock(){
    Tablero tablero=new Tablero(5,5);
    Snake snake = new Snake(2,2,Direccion.DERECHA);

    MockGeneradorAleatori mockGen = new MockGeneradorAleatori();
    // simulem que primer genera x=2, y=2, i despres x=3, y=4
    mockGen.afegirSequencia(2,2,3,4);

    Comida comida=tablero.generarComidaLliure(snake, mockGen);

    assertNotNull(comida);
    assertEquals(new Posicion(3,4), comida.getPosicion());
  }

  // TECNICA: Loop Testing - agota N=8 intentos y obtiene comida mediante fallback.
  @Test
  void testBuscaCasillaLibreTrasAgotarIntentosAleatorios() {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    snake.crecer();
    snake.avanzar();
    // Sin valores en la cola, el doble propone siempre (0, 0), ocupada por la cola.
    MockGeneradorAleatori generador = new MockGeneradorAleatori();

    Comida comida = tablero.generarComidaLliure(snake, generador);

    assertEquals(new Posicion(0, 1), comida.getPosicion());
    assertEquals(16, generador.llamadas);
  }

  // CASO DE PRUEBA: la generacion de comida falla si todas las casillas estan ocupadas
  @Test
  void testGenerarComidaLanzaExcepcionSiElTableroEstaLleno() {
    Tablero tablero = new Tablero(1, 1);
    Snake snake = new Snake(0, 0, Direccion.DERECHA);
    MockGeneradorAleatori generador = new MockGeneradorAleatori();

    IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
        () -> tablero.generarComidaLliure(snake, generador));

    assertEquals("No s'ha trobat cap casella lliure per generar menjar", excepcion.getMessage());
  }

  // TECNICA: Loop testing - unica casilla libre en la ultima iteracion del recorrido
  @Test
  void testEncuentraLaUnicaCasillaLibreAlFinalDelRecorrido() {
    Tablero tablero = new Tablero(2, 2);
    Snake snake = new Snake(1, 0, Direccion.IZQUIERDA);
    snake.crecer();
    snake.avanzar();
    snake.cambiarDireccion(Direccion.ARRIBA);
    snake.crecer();
    snake.avanzar();
    MockGeneradorAleatori generador = new MockGeneradorAleatori();

    Comida comida = tablero.generarComidaLliure(snake, generador);

    assertEquals(new Posicion(1, 1), comida.getPosicion());
  }

  //TECNICA: Loop Tesiting / valors limit - comprobacio de caselles lliures (v2)
  @Test
  public void testHiHaCasellaLliureAmbBuclesAnidats(){
    Tablero tablero=new Tablero(2,2);
    Snake snake = new Snake(0,0,Direccion.DERECHA);

    assertTrue(tablero.hiHaCasellaLliure(snake));

    // Fem creixer la serp fins ocupar les 4 caselles exactes
    snake.crecer();
    snake.avanzar(); // cap a (1,0)

    snake.cambiarDireccion(Direccion.ARRIBA);
    snake.crecer();
    snake.avanzar(); // cap a (1,1)

    snake.cambiarDireccion(Direccion.IZQUIERDA);
    snake.crecer();
    snake.avanzar(); // cap a (0,1)

    assertEquals(4, snake.getCuerpo().size());

    // Totes les caselles ocupades: els bucles anidats recorren 2x2 i retornen false
    assertFalse(tablero.hiHaCasellaLliure(snake));
  }
}
