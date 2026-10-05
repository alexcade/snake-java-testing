import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SnakeTest {
    private Snake snake;

    //inicializa el estado del objeto antes de cadatest
    @BeforeEach
    public void setUp(){
        snake = new Snake(5,5,Direccion.DERECHA);
    }

    //TECNICA: partició equivalent - avance estandar en la direccion actual
    @Test
    public void testAvanzarMueveCabezaUnaCasilla() {
        snake.avanzar();
        //Si estaba en (5,5) mirando hacia la derecha, la cabeza debe pasar a (6,5) si mueve una casilla
        assertEquals(6, snake.getX());
        assertEquals(5, snake.getY());
    }
}

