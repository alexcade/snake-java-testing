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
}
