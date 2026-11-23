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
    @Test
    public void testPosicionesMismasCoordenadasSonIguales() {
        Posicion p1 = new Posicion(5,5);
        Posicion p2 = new Posicion(5,5);

        assertEquals(p1, p2);
    }

    //TECNICA: Caja Blanca (Decision/Condition Coverage) y particiones no validas en equals
    @Test
    public void testEqualsCasosNegativosYTiposDistintos() {
        Posicion pos = new Posicion(5,5);
        Posicion posDifX = new Posicion(4,5);
        Posicion posDifY = new Posicion(5,4);
        String otroObjeto = "NoSoyPosicion";

        //Comparacion con coordenadas iguales
        assertTrue(pos.equals(pos));

        //Coordenadas distintas
        assertFalse(pos.equals(posDifX));
        assertFalse(pos.equals(posDifY));

        //Objeto nulo y objeto de distinta clase
        assertFalse(pos.equals(null));
        assertFalse(pos.equals(otroObjeto));
    }

    // TECNICA: Caixa Blanca - Cobertura de hashCode()
    @Test
    public void testHashCodePosicionesIguales() {
        Posicion p1 = new Posicion(3, 7);
        Posicion p2 = new Posicion(3, 7);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

}
