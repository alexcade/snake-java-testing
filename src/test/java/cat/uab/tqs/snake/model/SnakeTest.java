package cat.uab.tqs.snake.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;

public class SnakeTest {
    // TECNICA: Particiones equivalentes - reiniciar una serpiente que ya esta en su estado inicial.
    @Test
    void testReiniciarSinModificarConservaEstadoInicial() {
        Snake s = new Snake(3, 4, Direccion.ARRIBA);

        s.reiniciar();

        assertEquals(3, s.getX());
        assertEquals(4, s.getY());
        assertEquals(Direccion.ARRIBA, s.getDireccion());
        assertEquals(new Posicion(3, 4), s.getCabeza());
        assertEquals(List.of(new Posicion(3, 4)), s.getCuerpo());
    }

    // TECNICA: Loop Testing - longitudes 1 y 3: retorno previo al for, cero iteraciones.
    @Test
    void testLoopAutocolisionNoEntraConCuerpoCorto() {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        assertFalse(s.chocaConCuerpo());
        avanzarCreciendo(s, Direccion.DERECHA, 2);
        assertEquals(3, s.getCuerpo().size());
        assertFalse(s.chocaConCuerpo());
    }

    // TECNICA: Loop Testing - minimo alcanzable (3), siguiente (4) y recorrido mayor (11).
    @ParameterizedTest(name = "Sin colision: longitud={0}, iteraciones={1}")
    @CsvSource({"4, 3", "5, 4", "12, 11"})
    void testLoopAutocolisionRecorreCuerpoSinCoincidencias(int longitud, int iteraciones) {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        avanzarCreciendo(s, Direccion.DERECHA, longitud - 1);

        assertEquals(iteraciones, s.getCuerpo().size() - 1);
        assertFalse(s.chocaConCuerpo());
    }

    // TECNICA: Loop Testing - primera coincidencia posible (i=4), intermedia (6) y final (8).
    @ParameterizedTest(name = "Colision: prefijo={0}, rectangulo={1}x{2}, iteraciones={3}, longitud={4}")
    @CsvSource({
        "0, 1, 1, 4, 5",
        "8, 1, 1, 4, 13",
        "6, 2, 1, 6, 13",
        "0, 3, 1, 8, 9"
    })
    void testLoopAutocolisionSaleEnDistintasPosiciones(
        int prefijo, int ancho, int alto, int iteraciones, int longitud) {
        Snake s = new Snake(5, 5, Direccion.DERECHA);
        avanzarCreciendo(s, Direccion.DERECHA, prefijo);
        avanzarCreciendo(s, Direccion.DERECHA, ancho);
        avanzarCreciendo(s, Direccion.ARRIBA, alto);
        avanzarCreciendo(s, Direccion.IZQUIERDA, ancho);
        avanzarCreciendo(s, Direccion.ABAJO, alto - 1);
        assertFalse(s.chocaConCuerpo());

        avanzarCreciendo(s, Direccion.ABAJO, 1);

        List<Posicion> cuerpo = s.getCuerpo();
        assertEquals(longitud, cuerpo.size());
        assertEquals(new Posicion(5 + prefijo, 5), s.getCabeza());
        // Comprueba la primera repeticion de la cabeza en el cuerpo construido con movimientos reales.
        assertEquals(iteraciones, cuerpo.subList(1, cuerpo.size()).indexOf(s.getCabeza()) + 1);
        assertTrue(s.chocaConCuerpo());
    }

    private void avanzarCreciendo(Snake s, Direccion direccion, int pasos) {
        s.cambiarDireccion(direccion);
        for (int i = 0; i < pasos; i++) {
            s.crecer();
            s.avanzar();
        }
    }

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
    // TECNICA: Decision/Condition Coverage - cuatro oposiciones true; misma/perpendicular false.
    // Las comparaciones usan el ultimo movimiento; condiciones omitidas por cortocircuito no cuentan.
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

    // TECNICA: Pairwise sobre avanzar(): dirInicial y nuevaDir (4 direcciones), crece (true/false).
    // 16 casos minimos cubren los 32 pares (16 + 8 + 8), sin las 32 combinaciones completas.
    @ParameterizedTest(name = "Pairwise #{index}: init={0}, nova={1}, creix={2} -> dir={3}, pos=({4},{5}), mida={6}")
    @CsvSource({
        "ARRIBA,    ARRIBA,    true,  ARRIBA,    5, 6, 2",
        "ARRIBA,    ABAJO,     false, ARRIBA,    5, 6, 1",
        "ARRIBA,    IZQUIERDA, true,  IZQUIERDA, 4, 5, 2",
        "ARRIBA,    DERECHA,   false, DERECHA,   6, 5, 1",
        "ABAJO,     ARRIBA,    false, ABAJO,     5, 4, 1",
        "ABAJO,     ABAJO,     true,  ABAJO,     5, 4, 2",
        "ABAJO,     IZQUIERDA, false, IZQUIERDA, 4, 5, 1",
        "ABAJO,     DERECHA,   true,  DERECHA,   6, 5, 2",
        "IZQUIERDA, ARRIBA,    true,  ARRIBA,    5, 6, 2",
        "IZQUIERDA, ABAJO,     false, ABAJO,     5, 4, 1",
        "IZQUIERDA, IZQUIERDA, true,  IZQUIERDA, 4, 5, 2",
        "IZQUIERDA, DERECHA,   false, IZQUIERDA, 4, 5, 1",
        "DERECHA,   ARRIBA,    false, ARRIBA,    5, 6, 1",
        "DERECHA,   ABAJO,     true,  ABAJO,     5, 4, 2",
        "DERECHA,   IZQUIERDA, false, DERECHA,   6, 5, 1",
        "DERECHA,   DERECHA,   true,  DERECHA,   6, 5, 2"
    })
    public void testMovimientoYCrecerPairwise(
        Direccion dirInicial,
        Direccion nuevaDir,
        boolean crece,
        Direccion direccionEsperada,
        int xEsperada,
        int yEsperada,
        int longitudEsperada) {

        Snake s = new Snake(5, 5, dirInicial);
        if (crece) {
            s.crecer();
        }
        s.cambiarDireccion(nuevaDir);
        s.avanzar();

        Posicion cabezaEsperada = new Posicion(xEsperada, yEsperada);
        assertEquals(cabezaEsperada, s.getCabeza());
        assertEquals(direccionEsperada, s.getDireccion());
        assertEquals(longitudEsperada, s.getCuerpo().size());
        List<Posicion> cuerpoEsperado = crece
            ? List.of(cabezaEsperada, new Posicion(5, 5))
            : List.of(cabezaEsperada);
        assertEquals(cuerpoEsperado, s.getCuerpo());
    }

    // TECNICA: Disseny per Contracte (DbC) - Direccio inicial nul·la llança excepció
    @Test
    public void testConstructorSnakeDireccionNullLlançaExcepcio() {
        assertThrows(IllegalArgumentException.class, () -> new Snake(5, 5, null));
    }

    // TECNICA: Decision/Condition Coverage - solicitud nula: retorno inicial, sin evaluar oposiciones.
    @Test
    public void testCambiarDireccionNullNoModificaRumbo() {
        snake.cambiarDireccion(null);
        assertEquals(Direccion.DERECHA, snake.getDireccion());
    }
}

