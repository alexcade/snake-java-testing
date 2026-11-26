package cat.uab.tqs.snake.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


public class TableroTest {
    // TECNICA: Loop Testing - minimo 1x1: una iteracion exterior e interior, sin resultado.
    @Test
    void testLoopBuscarCasillaLibreEnTableroMinimoOcupado() {
        Tablero tablero = new Tablero(1, 1);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);

        assertFalse(tablero.hiHaCasellaLliure(snake));
        assertThrows(IllegalArgumentException.class,
            () -> tablero.generarComidaLliure(snake, limite -> 0));
    }

    // TECNICA: Loop Testing - busqueda 3x2: libre en visitas 1 (inicio), 3 (intermedia) y 6 (final).
    @ParameterizedTest(name = "Busqueda 3x2: prefijo ocupado={0}, primera libre=({1},{2})")
    @CsvSource({"0, 0, 0", "2, 1, 0", "5, 2, 1"})
    void testLoopBuscarCasillaLibreAlInicioIntermedioYFinal(int prefijo, int x, int y) {
        Tablero tablero = new Tablero(3, 2);
        Snake snake = prefijo == 0
            ? new Snake(2, 1, Direccion.DERECHA)
            : crearSnakeEnRectangulo(prefijo);
        // Fuerza todos los intentos aleatorios sobre una casilla ocupada.
        GeneradorAleatori generador = limite -> prefijo == 0 ? limite - 1 : 0;

        assertTrue(tablero.hiHaCasellaLliure(snake));
        Comida comida = tablero.generarComidaLliure(snake, generador);

        assertEquals(new Posicion(x, y), comida.getPosicion());
        assertTrue(tablero.estaDentro(comida.getPosicion()));
        assertFalse(snake.getCuerpo().contains(comida.getPosicion()));
    }

    // TECNICA: Loop Testing - recorrido completo 3x2: tres vueltas exteriores, dos interiores por vuelta.
    @Test
    void testLoopBuscarCasillaLibreAgotaRectanguloCompleto() {
        Tablero tablero = new Tablero(3, 2);
        Snake snake = crearSnakeEnRectangulo(6);

        assertFalse(tablero.hiHaCasellaLliure(snake));
        assertThrows(IllegalArgumentException.class,
            () -> tablero.generarComidaLliure(snake, limite -> 0));
    }

    // TECNICA: Loop Testing - rectangular 2x3: agota la primera columna y sale en la visita 4.
    @Test
    void testLoopBuscarCasillaLibreCambiaDeColumnaEnRectanguloAlto() {
        Tablero tablero = new Tablero(2, 3);
        Snake snake = new Snake(0, 0, Direccion.ARRIBA);
        for (int i = 0; i < 2; i++) {
            snake.crecer();
            snake.avanzar();
        }

        assertTrue(tablero.hiHaCasellaLliure(snake));
        Comida comida = tablero.generarComidaLliure(snake, limite -> 0);

        assertEquals(new Posicion(1, 0), comida.getPosicion());
    }

    // TECNICA: Loop Testing - salta ocupada y dos bloqueadas; encuentra libre en la visita 4.
    @Test
    void testLoopBuscarCasillaLibreSaltaBloqueadasEntreColumnas() {
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(new Posicion(0, 1))).thenReturn(true);
        when(validador.esCasellaBloquejada(new Posicion(1, 0))).thenReturn(true);
        Tablero tablero = new Tablero(3, 2, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);

        assertTrue(tablero.hiHaCasellaLliure(snake));
        Comida comida = tablero.generarComidaLliure(snake, limite -> 0);

        assertEquals(new Posicion(1, 1), comida.getPosicion());
        assertTrue(tablero.estaDentro(comida.getPosicion()));
    }

    // TECNICA: Loop Testing - contador minimo: una vuelta exterior e interior, cero libres.
    @Test
    void testLoopContarCasillasLibresEnTableroMinimo() {
        Tablero tablero = new Tablero(1, 1);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);

        assertEquals(0, tablero.contarCasellesLliures(snake));
    }

    // TECNICA: Loop Testing - recorrido 3x2 completo con varias, ocupacion parcial, una y cero libres.
    @ParameterizedTest(name = "Contador 3x2: ocupadas={0}, libres={1}")
    @CsvSource({"1, 5", "3, 3", "5, 1", "6, 0"})
    void testLoopContarCasillasLibresEnRectangulo(int ocupadas, int libres) {
        Tablero tablero = new Tablero(3, 2);
        Snake snake = crearSnakeEnRectangulo(ocupadas);

        assertEquals(ocupadas, snake.getCuerpo().size());
        assertEquals(libres, tablero.contarCasellesLliures(snake));
    }

    // TECNICA: Loop Testing - dos vueltas exteriores, tres interiores; primera columna ocupada.
    @Test
    void testLoopContarCasillasLibresEnRectanguloAlto() {
        Tablero tablero = new Tablero(2, 3);
        Snake snake = new Snake(0, 0, Direccion.ARRIBA);
        for (int i = 0; i < 2; i++) {
            snake.crecer();
            snake.avanzar();
        }

        assertEquals(3, tablero.contarCasellesLliures(snake));
    }

    // TECNICA: Loop Testing - seis visitas: dos ocupadas, dos bloqueadas y dos libres.
    @Test
    void testLoopContarCasillasLibresExcluyeBloqueadasEnRectangulo() {
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(new Posicion(1, 0))).thenReturn(true);
        when(validador.esCasellaBloquejada(new Posicion(2, 1))).thenReturn(true);
        Tablero tablero = new Tablero(3, 2, validador);
        Snake snake = crearSnakeEnRectangulo(2);

        assertEquals(2, tablero.contarCasellesLliures(snake));
    }

    private Snake crearSnakeEnRectangulo(int longitud) {
        Snake snake = new Snake(0, 0, Direccion.ARRIBA);
        Direccion[] recorrido = {Direccion.ARRIBA, Direccion.DERECHA,
            Direccion.ABAJO, Direccion.DERECHA, Direccion.ARRIBA};
        for (int i = 1; i < longitud; i++) {
            snake.cambiarDireccion(recorrido[i - 1]);
            snake.crecer();
            snake.avanzar();
        }
        return snake;
    }

    // TECNICA: particion equivalente / Mockito - rechazar candidata bloqueada y reintentar.
    @Test
    void testGenerarComidaDescartaCandidataBloqueada() {
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(new Posicion(0, 1))).thenReturn(true);
        Tablero tablero = new Tablero(2, 2, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);
        GeneradorAleatori generador = mock(GeneradorAleatori.class);
        when(generador.obtenirEnter(2)).thenReturn(0, 1, 1, 0);

        Comida comida = tablero.generarComidaLliure(snake, generador);

        assertEquals(new Posicion(1, 0), comida.getPosicion());
        assertTrue(tablero.estaDentro(comida.getPosicion()));
        assertFalse(snake.getCuerpo().contains(comida.getPosicion()));
        verify(generador, times(4)).obtenirEnter(2);
    }

    // TECNICA: Loop Testing / regresion - el fallback salta una casilla bloqueada.
    @Test
    void testFallbackDeComidaDescartaCasillaBloqueada() {
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(new Posicion(0, 1))).thenReturn(true);
        Tablero tablero = new Tablero(2, 2, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);
        GeneradorAleatori generador = mock(GeneradorAleatori.class);
        when(generador.obtenirEnter(2)).thenReturn(0); // Siempre propone la cabeza ocupada.

        Comida comida = tablero.generarComidaLliure(snake, generador);

        assertEquals(new Posicion(1, 0), comida.getPosicion());
        assertTrue(tablero.estaDentro(comida.getPosicion()));
        assertFalse(snake.getCuerpo().contains(comida.getPosicion()));
        verify(generador, times(16)).obtenirEnter(2); // Ocho intentos, dos coordenadas.
    }

    // TECNICA: valor limite / Mockito - no hay alternativa si solo quedan bloqueadas.
    @Test
    void testGenerarComidaFallaSiSoloQuedanCasillasBloqueadas() {
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(new Posicion(1, 0))).thenReturn(true);
        Tablero tablero = new Tablero(2, 1, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);
        GeneradorAleatori generador = mock(GeneradorAleatori.class);
        when(generador.obtenirEnter(2)).thenReturn(1);
        when(generador.obtenirEnter(1)).thenReturn(0); // Siempre propone la bloqueada.

        assertThrows(IllegalArgumentException.class,
            () -> tablero.generarComidaLliure(snake, generador));
    }

    // TECNICA: valor limite / Mockito - la unica casilla no ocupada esta bloqueada.
    @Test
    void testHiHaCasellaLliureEsFalseSiSoloQuedanBloqueadas() {
        Posicion bloqueada = new Posicion(1, 0);
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(bloqueada)).thenReturn(true);
        Tablero tablero = new Tablero(2, 1, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);

        assertFalse(snake.getCuerpo().contains(bloqueada));
        assertFalse(tablero.estaDentro(bloqueada));
        assertEquals(0, tablero.contarCasellesLliures(snake));
        assertFalse(tablero.hiHaCasellaLliure(snake));
    }

    // TECNICA: particion equivalente / Mockito - casilla bloqueada y no ocupada.
    @Test
    void testContarCasellesLliuresExcluyeCasillaBloqueada() {
        Posicion bloqueada = new Posicion(0, 1);
        ValidadorCasella validador = mock(ValidadorCasella.class);
        when(validador.esCasellaBloquejada(bloqueada)).thenReturn(true);
        Tablero tablero = new Tablero(2, 2, validador);
        Snake snake = new Snake(0, 0, Direccion.DERECHA);

        assertFalse(snake.getCuerpo().contains(bloqueada));
        assertFalse(tablero.estaDentro(bloqueada));
        assertEquals(2, tablero.contarCasellesLliures(snake));
    }


    //TECNICA: particion equivalente - comprobacion de limites basicos
    @Test
    public void testPosicionValidaDentroDeLimites(){
        Tablero tablero = new Tablero(20,20);

        assertEquals(20, tablero.getAncho());
        assertEquals(20, tablero.getAlto());
        assertTrue(tablero.estaDentro(new Posicion(0,0))); //Limite inferior
        assertTrue(tablero.estaDentro(new Posicion(10,10)));   //Valor interior
        assertTrue(tablero.estaDentro(new Posicion(19,19))); //limite superior
    }

    //TECNICA: valores limite - frontera
    // TECNICA: Decision/Condition Coverage - p==null true; casos no nulos aportan false.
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

    //TECNICA: valores limite invalidos - precondiciones en dimensiones
    @Test
    public void testCrearTableroDimensionesInvalidas(){
        assertThrows(IllegalArgumentException.class, () -> new Tablero(0,10));
        assertThrows(IllegalArgumentException.class, () -> new Tablero(10,0));
        assertThrows(IllegalArgumentException.class, () -> new Tablero(-5,-5));
    }
    // TECNICA: valor límite/frontera.
    // Una posición inmediatamente fuera del límite izquierdo debe existir,
    // pero el tablero debe considerarla fuera.
    @Test
    void testEstaDentroPosicionFueraPorLaIzquierda() {
        Tablero tablero = new Tablero(10, 10);

        Posicion posicion = new Posicion(-1, 5);

        assertFalse(tablero.estaDentro(posicion));
    }

    // MOCK PROPIO MANUAL #2 (Sin Mockito) para simular casillas bloqueadas en el Modelo
    private static class MockValidadorCasella implements ValidadorCasella {
        private boolean bloquejada = false;

        public void setBloquejada(boolean bloquejada) {
            this.bloquejada = bloquejada;
        }

        @Override
        public boolean esCasellaBloquejada(Posicion p) {
            return this.bloquejada;
        }
    }

    // TECNICA: Mock Object manual al Model - Casella bloquejada fora de joc (v1 RED)
    // TECNICA: Decision/Condition Coverage - validador presente y bloqueada: decision true.
    @Test
    public void testEstaDentroAmbMockValidadorCasellaBloquejada() {
        MockValidadorCasella mockValidador = new MockValidadorCasella();
        mockValidador.setBloquejada(true);

        Tablero tablero = new Tablero(10, 10, mockValidador);

        // Encara que (5,5) estigui dins els limits, el mock indica que esta bloquejada
        assertFalse(tablero.estaDentro(new Posicion(5, 5)));
    }

    // TECNICA: Mock Object manual al Model (v2) - Casella lliure al validador permet el pas
    // TECNICA: Decision/Condition Coverage - validador presente y no bloqueada: decision false.
    @Test
    public void testEstaDentroAmbMockValidadorCasellaLliure() {
        MockValidadorCasella mockValidador = new MockValidadorCasella();
        mockValidador.setBloquejada(false);

        Tablero tablero = new Tablero(10, 10, mockValidador);

        assertTrue(tablero.estaDentro(new Posicion(5, 5)));
    }

    // TECNICA: Mock Object amb Mockito al Model (#3 al Model) - Aillament de Snake a Tablero
    @Test
    public void testHiHaCasellaLliureAmbMockSnake() {
        Tablero tablero = new Tablero(2, 2);
        Snake mockSnake = mock(Snake.class);

        // Simulem que el cos de la serp ocupa les 4 caselles del tauler 2x2
        when(mockSnake.getCuerpo()).thenReturn(List.of(
            new Posicion(0, 0),
            new Posicion(0, 1),
            new Posicion(1, 0),
            new Posicion(1, 1)
        ));

        assertFalse(tablero.hiHaCasellaLliure(mockSnake));
        verify(mockSnake, times(1)).getCuerpo();
    }

    // TECNICA: Data-Driven Testing (2n metode de baix nivell) - Particions i valors limit a estaDentro
    // TECNICA: Decision/Condition Coverage - sin validador; cada comparacion geometrica toma true/false.
    // TECNICA: Valores límite / frontera - -1, 0, 1, 18, 19 y 20 en ambos ejes del tablero 20x20.
    @ParameterizedTest(name = "Tauler 20x20 amb posicio ({0}, {1}) -> esperat: {2}")
    @CsvSource({
        "0, 0, true",      // Limit inferior exacte
        "19, 19, true",    // Limit superior exacte
        "0, 19, true",     // Cantonada superior esquerra
        "19, 0, true",     // Cantonada inferior dreta
        "10, 10, true",    // Particio equivalent interior
        "1, 18, true",     // Justo dentro del limite inferior X y superior Y
        "18, 1, true",     // Justo dentro del limite superior X e inferior Y
        "-1, 5, false",    // Frontera fora per l'esquerra
        "5, -1, false",    // Frontera fora per baix
        "20, 10, false",   // Frontera fora per la dreta
        "10, 20, false",   // Frontera fora per dalt
        "20, 20, false"    // Frontera fora en ambdues coordenades
    })
    public void testEstaDentroDataDriven(int x, int y, boolean esperado) {
        Tablero tablero = new Tablero(20, 20);
        assertEquals(esperado, tablero.estaDentro(new Posicion(x, y)));
    }

    // TECNICA: Loop Testing (2n bucle anidado) - Comptar caselles lliures (v1 RED)
    @Test
    public void testContarCasellesLliuresAmbBuclesAnidats() {
        Tablero tablero = new Tablero(3, 3); // 9 caselles totals
        Snake snake = new Snake(1, 1, Direccion.DERECHA); // Ocupa 1 casella

        // Tablero amb 1 casella ocupada -> 8 lliures
        assertEquals(8, tablero.contarCasellesLliures(snake));

        // Creixem 1 posicio -> 7 lliures
        snake.crecer();
        snake.avanzar();
        assertEquals(7, tablero.contarCasellesLliures(snake));
    }

    // TECNICA: Disseny per Contracte (DbC) i Caixa Blanca - Precondicions nules a Tablero
    @Test
    public void testPrecondicionsNulesTablero() {
        Tablero tablero = new Tablero(5, 5);
        Snake snake = new Snake(1, 1, Direccion.DERECHA);

        assertThrows(IllegalArgumentException.class, () -> tablero.hiHaCasellaLliure(null));
        assertThrows(IllegalArgumentException.class, () -> tablero.contarCasellesLliures(null));
        assertThrows(IllegalArgumentException.class, () -> tablero.generarComidaLliure(null, limite -> 0));
        assertThrows(IllegalArgumentException.class, () -> tablero.generarComidaLliure(snake, null));
    }
}
