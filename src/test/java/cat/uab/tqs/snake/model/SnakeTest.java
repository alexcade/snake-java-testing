package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;

public class SnakeTest {
    // TECNICA: transicion de estado - varios cambios entre desplazamientos reales.
    @ParameterizedTest
    @CsvSource({
        "DERECHA, ARRIBA, IZQUIERDA, 6, 6",
        "IZQUIERDA, ABAJO, DERECHA, 4, 4",
        "ARRIBA, DERECHA, ABAJO, 6, 6",
        "ABAJO, IZQUIERDA, ARRIBA, 4, 4"
    })
    void testCambiosRapidosNoPermitenGiroInverso(
        Direccion inicial, Direccion primerCambio, Direccion inversa, int x, int y) {
        Snake s = new Snake(5, 5, inicial);
        s.avanzar(); // Establece el ultimo desplazamiento real.

        s.cambiarDireccion(primerCambio);
        s.cambiarDireccion(inversa);
        s.avanzar();

        assertEquals(new Posicion(x, y), s.getCabeza());
        assertEquals(x, s.getX());
        assertEquals(y, s.getY());
    }

    // TECNICA: valor limite - antes del primer tick se usa la direccion inicial.
    @Test
    void testCambiosRapidosAntesDelPrimerAvance() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        s.cambiarDireccion(Direccion.ARRIBA);
        s.cambiarDireccion(Direccion.IZQUIERDA);

        s.avanzar();

        assertEquals(new Posicion(5, 6), s.getCabeza());
    }

    // TECNICA: transicion de estado - la referencia cambia al ejecutar un movimiento.
    @Test
    void testCambiosRapidosUsanElUltimoAvanceYNoLaDireccionInicial() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        s.cambiarDireccion(Direccion.ARRIBA);
        s.avanzar();

        s.cambiarDireccion(Direccion.IZQUIERDA);
        s.cambiarDireccion(Direccion.ABAJO);
        s.avanzar();

        assertEquals(new Posicion(4, 6), s.getCabeza());
    }

    // TECNICA: transicion de estado - reiniciar recupera la referencia inicial.
    @Test
    void testReiniciarRestauraReferenciaParaCambiosRapidos() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        s.cambiarDireccion(Direccion.ARRIBA);
        s.avanzar();
        s.reiniciar();

        s.cambiarDireccion(Direccion.ARRIBA);
        s.cambiarDireccion(Direccion.IZQUIERDA);
        s.avanzar();

        assertEquals(new Posicion(5, 6), s.getCabeza());
    }

    // TECNICA: particion valida - se permite sustituir un giro aun no ejecutado.
    @Test
    void testCambiosRapidosPermitenOtraDireccionNoOpuestaAlMovimientoReal() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        s.avanzar();
        s.cambiarDireccion(Direccion.ARRIBA);
        s.cambiarDireccion(Direccion.ABAJO);

        s.avanzar();

        assertEquals(new Posicion(6, 4), s.getCabeza());
    }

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

    // TECNICA: Pairwise Testing - Combinacio per parells de (dirInicial, nuevaDir, crece)
    // Producte cartesia: 3 x 3 x 2 = 18 casos -> Reduit a 9 casos cobrint el 100% dels parells
    @ParameterizedTest(name = "Pairwise #{index}: init={0}, nova={1}, creix={2} -> pos=({3},{4}), mida={5}")
    @CsvSource({
        "DERECHA,   ARRIBA,    true,  5, 6, 2", // Par 1: gira amunt i creix
        "DERECHA,   IZQUIERDA, false, 6, 5, 1", // Par 2: ignora oposada i no creix
        "DERECHA,   ABAJO,     true,  5, 4, 2", // Par 3: gira avall i creix
        "IZQUIERDA, ARRIBA,    false, 5, 6, 1", // Par 4: gira amunt i no creix
        "IZQUIERDA, IZQUIERDA, true,  4, 5, 2", // Par 5: mante esquerra i creix
        "IZQUIERDA, ABAJO,     false, 5, 4, 1", // Par 6: gira avall i no creix
        "ARRIBA,    ARRIBA,    false, 5, 6, 1", // Par 7: mante amunt i no creix
        "ARRIBA,    IZQUIERDA, true,  4, 5, 2", // Par 8: gira esquerra i creix
        "ARRIBA,    ABAJO,     false, 5, 6, 1"  // Par 9: ignora oposada i no creix
    })
    public void testMovimientoYCrecerPairwise(
        Direccion dirInicial,
        Direccion nuevaDir,
        boolean crece,
        int xEsperada,
        int yEsperada,
        int longitudEsperada) {

        Snake s = new Snake(5, 5, dirInicial);
        s.cambiarDireccion(nuevaDir);
        if (crece) {
            s.crecer();
        }
        s.avanzar();

        assertEquals(new Posicion(xEsperada, yEsperada), s.getCabeza());
        assertEquals(longitudEsperada, s.getCuerpo().size());
    }

    // TECNICA: Disseny per Contracte (DbC) - Direccio inicial nul·la llança excepció
    @Test
    public void testConstructorSnakeDireccionNullLlançaExcepcio() {
        assertThrows(IllegalArgumentException.class, () -> new Snake(5, 5, null));
    }

    // TECNICA: Caixa Blanca (Decision/Condition Coverage) - cambiarDireccion amb null
    @Test
    public void testCambiarDireccionNullNoModificaRumbo() {
        snake.cambiarDireccion(null);
        assertEquals(Direccion.DERECHA, snake.getDireccion());
    }
}

