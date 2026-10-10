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
}
