package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;

public class SnakeTest {
    private Snake snake;

    //inicializa el estado del objeto antes de cadatest
    @BeforeEach
    public void setUp(){
        snake = new Snake(5,5, Direccion.DERECHA);
    }

    //TECNICA: partició equivalent - avance estandar en la direccion actual
    @Test
    public void testAvanzarMueveCabezaUnaCasilla() {
        snake.avanzar();
        //Si estaba en (5,5) mirando hacia la derecha, la cabeza debe pasar a (6,5) si mueve una casilla
        assertEquals(6, snake.getX());
        assertEquals(5, snake.getY());
    }

    // TECNICA: particio equivalent - avance en las demas direcciones
    @Test
    public void testAvanzarEnOtrasDirecciones() {

        // Movimiento vertical hacia ARRIBA
        Snake snakeArriba = new Snake(5, 5, Direccion.ARRIBA);
        snakeArriba.avanzar();

        assertEquals(5, snakeArriba.getX());
        assertEquals(6, snakeArriba.getY());

        // Movimiento horizontal hacia IZQUIERDA
        Snake snakeIzquierda = new Snake(5, 5, Direccion.IZQUIERDA);
        snakeIzquierda.avanzar();

        assertEquals(4, snakeIzquierda.getX());
        assertEquals(5, snakeIzquierda.getY());

        // Movimiento vertical hacia ABAJO
        Snake snakeAbajo = new Snake(5, 5, Direccion.ABAJO);
        snakeAbajo.avanzar();

        assertEquals(5, snakeAbajo.getX());
        assertEquals(4, snakeAbajo.getY());
    }
    // TECNICA: particion equivalente no valida.
    // Comprueba que no se permite invertir la direccion 180 grados.
    @Test
    public void testCambiarDireccionOpuestaNoPermitida() {
        Snake snake = new Snake(5, 5, Direccion.DERECHA);

        snake.cambiarDireccion(Direccion.IZQUIERDA);

        assertEquals(Direccion.DERECHA, snake.getDireccion());
    }
    // TECNICA: Data Driven + particiones equivalentes.
    // Se comprueban cambios válidos, dirección opuesta y misma dirección
    // para las cuatro direcciones posibles.
    @ParameterizedTest
    @CsvSource({
            "DERECHA, ARRIBA, ARRIBA",
            "DERECHA, ABAJO, ABAJO",
            "DERECHA, IZQUIERDA, DERECHA",
            "DERECHA, DERECHA, DERECHA",

            "IZQUIERDA, ARRIBA, ARRIBA",
            "IZQUIERDA, ABAJO, ABAJO",
            "IZQUIERDA, DERECHA, IZQUIERDA",
            "IZQUIERDA, IZQUIERDA, IZQUIERDA",

            "ARRIBA, DERECHA, DERECHA",
            "ARRIBA, IZQUIERDA, IZQUIERDA",
            "ARRIBA, ABAJO, ARRIBA",
            "ARRIBA, ARRIBA, ARRIBA",

            "ABAJO, DERECHA, DERECHA",
            "ABAJO, IZQUIERDA, IZQUIERDA",
            "ABAJO, ARRIBA, ABAJO",
            "ABAJO, ABAJO, ABAJO"
    })

    void testCambiarDireccionDataDriven(
            Direccion inicial,
            Direccion nueva,
            Direccion esperada) {

        Snake snake = new Snake(5, 5, inicial);
        snake.cambiarDireccion(nueva);

        assertEquals(esperada, snake.getDireccion());
    }

    //TECNICA: Particion equivalente - inicializacion del cuerpo de la serpiente
    @Test
    public void testInicializacionCuerpoContieneCabeza() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        List<Posicion> cuerpo = s.getCuerpo();

        assertNotNull(cuerpo);
        assertEquals(1, cuerpo.size());
        assertEquals(new Posicion(5,5), cuerpo.get(0));

    }
    // TECNICA: particion equivalente / transicion de estado.
    // Comprueba que al avanzar se desplazan todos los segmentos del cuerpo
    // manteniendo la longitud de la serpiente.
    @Test
    public void testAvanzarDesplazaTodoElCuerpo() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);

        // Construimos una serpiente de longitud 3.
        s.crecer();
        s.avanzar(); // [(6,5), (5,5)]

        s.crecer();
        s.avanzar(); // [(7,5), (6,5), (5,5)]

        // Avanza sin crecer: entra nueva cabeza y desaparece la cola.
        s.avanzar();

        List<Posicion> cuerpo = s.getCuerpo();

        assertEquals(3, cuerpo.size());
        assertEquals(new Posicion(8,5), cuerpo.get(0));
        assertEquals(new Posicion(7,5), cuerpo.get(1));
        assertEquals(new Posicion(6,5), cuerpo.get(2));
    }

    //TECNICA: Particion equivalente - Aumento del tamaño al crecer y avanzar
    @Test
    public void testCrecerAumentaLongitudDelCuerpoAlAvanzar() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        s.crecer();
        s.avanzar();

        List<Posicion> cuerpo=s.getCuerpo();
        assertEquals(2,cuerpo.size());
        assertEquals(new Posicion(6,5), cuerpo.get(0)); //Cabeza nueva
        assertEquals(new Posicion(5,5), cuerpo.get(1)); //Cola
    }

    //TECNICA: Loop testing / valores limite - deteccion de colision contra el propio cuerpo
    @Test
    public void testChocaConCuerpoDetectaColision() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        //Limite inferior, con long1, el cuerpo no puede colisionar
        assertFalse(s.chocaConCuerpo());

        //Hacemos q creazca hasta longitud 5
        for(int i=0;i<4;i++){
            s.crecer();
            s.avanzar();
        }
        assertFalse(s.chocaConCuerpo());

        //Giro para chocar la cabeza contra un segmento previo del cuerpo
        //cabeza está en 9,5 - mirando derecha -> arriba 9,6 -> izquierda 8,6 -> abajo (8,5)
        s.cambiarDireccion(Direccion.ARRIBA);
        s.avanzar();
        s.cambiarDireccion(Direccion.IZQUIERDA);
        s.avanzar();
        s.cambiarDireccion(Direccion.ABAJO);
        s.avanzar();

        assertTrue(s.chocaConCuerpo());

    }
}

