package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class PosicionTest {
    @Test
    public void testCrearPosicionCoordenadasValidas() {
        Posicion pos = new Posicion(5,10);
        assertEquals(5,pos.getX());
        assertEquals(10,pos.getY());
    }
}
