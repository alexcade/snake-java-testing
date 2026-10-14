package cat.uab.tqs.snake.model;

public class Tablero {
    private final int ancho;
    private final int alto;

    public Tablero(int ancho, int alto) {
        if (ancho <= 0 || alto <= 0)
            throw new IllegalArgumentException("Las dimensiones deben ser positivas");
        this.ancho = ancho;
        this.alto = alto;
    }

    public int getAncho() { return ancho;}
    public int getAlto() { return alto;}

    public boolean estaDentro(Posicion p) {
        if(p==null)
            return false;
        return p.getX()>=0 && p.getX()<ancho &&
                p.getY()>=0 && p.getY()<alto;
    }

    //TECNICA: Bucles anidats per a Loop testing + Injeccio de Mock
    public Comida generarComidaLliure(Snake snake, GeneradorAleatori generador){
        if(snake==null||generador==null)
            throw new IllegalArgumentException("La serp i el generador no poden ser nuls");

        int maxIntents=ancho*alto*2;
        int intents=0;

        while(intents<maxIntents){
            int x =generador.obtenirEnter(ancho);
            int y =generador.obtenirEnter(alto);
            Posicion candidata=new Posicion(x,y);

            boolean ocupada=false;
            //Bucle simple para provocar colision con los segmentos de la serpiente
            for(Posicion segment : snake.getCuerpo()) {
                if (segment.equals(candidata)) {
                    ocupada = true;
                    break;
                }
            }
            if(!ocupada){
                return new Comida(candidata);
            }
            intents++;
        }
        throw new IllegalArgumentException("No s'ha trobat cap casella lliure per generar menjar");
    }

    //TECNICA: Loop Testing sobre 2 bucles anidats
    public boolean hiHaCasellaLliure(Snake snake){
        if(snake==null)
            throw new IllegalArgumentException("La serp no pot ser nula");

        for(int x=0;x<ancho;x++){
            for(int y=0;y<alto;y++){
                Posicion casella=new Posicion(x,y);
                boolean ocupada=false;

                for(Posicion segment : snake.getCuerpo()) {
                    if (segment.equals(casella)) {
                        ocupada = true;
                        break;
                    }
                }

                if(!ocupada)
                    return true; //Casella lliure trobada
            }
        }
        return false; //Tauler ple
    }
}

