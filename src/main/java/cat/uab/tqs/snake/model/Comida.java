package cat.uab.tqs.snake.model;

public class Comida {
    private final Posicion posicion;

    public Comida(Posicion posicion) {
        if(posicion==null){
            throw new IllegalArgumentException("La posicion no debe ser nula");
        }
        this.posicion=posicion;
    }

    public Posicion getPosicion() {
        return posicion;
    }
}
