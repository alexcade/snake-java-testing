package cat.uab.tqs.snake.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ComidaTest {

    //TECNICA - particion equivalente - creacion basica y lectura d posicion de comida
    @Test
    public void testCrearComidaEnPosicionValida(){
        Posicion pos=new Posicion(7,8);
        Comida comida=new Comida(pos);

        assertNotNull(comida.getPosicion());
        assertEquals(pos,comida.getPosicion());
    }

    //TECNICA - Precondicion - posicion nula lanza excepcion
    @Test
    public void testCrearComidaNull(){
        assertThrows(IllegalArgumentException.class, () -> new Comida(null));
    }
}
