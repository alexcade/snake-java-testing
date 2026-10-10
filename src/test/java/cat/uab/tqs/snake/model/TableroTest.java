package cat.uab.tqs.snake.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class TableroTest {
    @Test
    public void testPosicionValidaDentroDeLimites(){
        Tablero tablero = new Tablero(20,20);

        assertTrue(tablero.estaDentro(new Posicion(0,0))); //Limite inferior
        assertTrue(tablero.estaDentro(new Posicion(10,10)));   //Valor interior
        assertTrue(tablero.estaDentro(new Posicion(19,19))); //limite superior
    }

    @Test
    public void testPosicionValoresLimiteFrontera(){
        Tablero tablero = new Tablero(20,20);

        //Limite superior
        assertTrue(tablero.estaDentro(new Posicion(0,19)));
        assertTrue(tablero.estaDentro(new Posicion(19,0)));
        //Fuera justo del limite superior
        assertFalse(tablero.estaDentro(new Posicion(20,0)));
        assertFalse(tablero.estaDentro(new Posicion(0,20)));
        assertFalse(tablero.estaDentro(new Posicion(20,20)));
        //Fuera de rango y null
        assertFalse(tablero.estaDentro(new Posicion(25,10)));
        assertFalse(tablero.estaDentro(null));
    }
}
