package cat.uab.tqs.snake.model;

import java.util.List;

public class Tablero {
    private final int ancho;
    private final int alto;
    private final ValidadorCasella validador;

    public Tablero(int ancho, int alto) {
        this(ancho, alto, null);
    }

    public Tablero(int ancho, int alto, ValidadorCasella validador) {
        if (ancho <= 0 || alto <= 0)
            throw new IllegalArgumentException("Las dimensiones deben ser positivas");
        this.ancho = ancho;
        this.alto = alto;
        this.validador = validador;
    }

    public int getAncho() { return ancho;}
    public int getAlto() { return alto;}

    public boolean estaDentro(Posicion p) {
        if (p == null)
            return false;
        if (validador != null && validador.esCasellaBloquejada(p))
            return false;
        return p.getX() >= 0 && p.getX() < ancho &&
            p.getY() >= 0 && p.getY() < alto;
    }

    public Comida generarComidaLliure(Snake snake, GeneradorAleatori generador){
        if(snake==null||generador==null)
            throw new IllegalArgumentException("La serp i el generador no poden ser nuls");

        List<Posicion> cuerpo = snake.getCuerpo();
        int maxIntents=ancho*alto*2;
        int intents=0;

        while(intents<maxIntents){
            int x =generador.obtenirEnter(ancho);
            int y =generador.obtenirEnter(alto);
            Posicion candidata=new Posicion(x,y);

            if (estaDentro(candidata) && !cuerpo.contains(candidata)) {
                return new Comida(candidata);
            }
            intents++;
        }

        Posicion libre = buscarCasellaLliure(cuerpo);
        if (libre != null) {
            return new Comida(libre);
        }
        throw new IllegalArgumentException("No s'ha trobat cap casella lliure per generar menjar");
    }

    public boolean hiHaCasellaLliure(Snake snake){
        if(snake==null)
            throw new IllegalArgumentException("La serp no pot ser nula");

        return buscarCasellaLliure(snake.getCuerpo()) != null;
    }

    private Posicion buscarCasellaLliure(List<Posicion> cuerpo) {
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                Posicion casella = new Posicion(x, y);
                if (estaDentro(casella) && !cuerpo.contains(casella)) {
                    return casella;
                }
            }
        }
        return null;
    }

    public int contarCasellesLliures(Snake snake) {
        if (snake == null)
            throw new IllegalArgumentException("La serp no pot ser nula");

        List<Posicion> cuerpo = snake.getCuerpo();
        int lliures = 0;
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                Posicion casella = new Posicion(x, y);
                if (estaDentro(casella) && !cuerpo.contains(casella)) {
                    lliures++;
                }
            }
        }
        return lliures;
    }
}

