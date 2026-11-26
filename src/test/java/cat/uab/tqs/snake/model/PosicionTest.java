package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class PosicionTest {
    //TECNICA: Particion equivalente - Creacion y lectura de coordenadas válidas
    @Test
    public void testCrearPosicionCoordenadasValidas() {
        Posicion pos = new Posicion(5,10);
        assertEquals(5,pos.getX());
        assertEquals(10,pos.getY());
    }

    // TECNICA: valor límite/frontera.
    // Posicion puede representar coordenadas negativas.
    // Es responsabilidad de Tablero determinar si están dentro del área de juego.
    @Test
    void testCrearPosicionCoordenadasNegativasPermitidas() {
        Posicion posicion = new Posicion(-1, 5);

        assertEquals(-1, posicion.getX());
        assertEquals(5, posicion.getY());
    }

    //TECNICA: Particion Equivalente - Comprobacion de igualdad entre posiciones
    // TECNICA: Decision/Condition Coverage + Path Coverage - P6: instancias distintas, X e Y iguales.
    @Test
    public void testPosicionesMismasCoordenadasSonIguales() {
        Posicion p1 = new Posicion(5,5);
        Posicion p2 = new Posicion(5,5);

        assertEquals(p1, p2);
    }

    // TECNICA: Decision/Condition Coverage + Path Coverage - P1..P5 y cortocircuitos de equals.
    @Test
    public void testEqualsCasosNegativosYTiposDistintos() {
        Posicion pos = new Posicion(5,5);
        Posicion posDifX = new Posicion(4,5);
        Posicion posDifY = new Posicion(5,4);
        String otroObjeto = "NoSoyPosicion";

        //Comparacion con coordenadas iguales
        assertTrue(pos.equals(pos)); // P1: identidad, primer retorno true.

        //Coordenadas distintas
        assertFalse(pos.equals(posDifX)); // P4: X distinta; no se evalua Y.
        assertFalse(pos.equals(posDifY)); // P5: X igual, Y distinta.

        //Objeto nulo y objeto de distinta clase
        assertFalse(pos.equals(null)); // P2: null; no se consulta su clase.
        assertFalse(pos.equals(otroObjeto)); // P3: no nulo, clase distinta.
    }

    // TECNICA: Caixa Blanca - Cobertura de hashCode()
    @Test
    public void testHashCodePosicionesIguales() {
        Posicion p1 = new Posicion(3, 7);
        Posicion p2 = new Posicion(3, 7);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

}
