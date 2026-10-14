package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.Test;
import java.util.LinkedList;
import java.util.Queue;
import static org.junit.jupiter.api.Assertions.*;

public class GeneradorComidaTest {
  //MOCK PROPI MANUAL (Sense Mockito)
  private static class MockGeneradorAleatori implements GeneradorAleatori{
    private final Queue<Integer> valors = new LinkedList<>();

    public void afegirSequencia(int... valorsSeq){
      for(int v: valorsSeq){
        valors.add(v);
      }
    }

    @Override
    public int obtenirEnter(int maximExclusiu) {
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
}
