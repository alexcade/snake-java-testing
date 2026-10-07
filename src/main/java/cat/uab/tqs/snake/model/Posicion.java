package cat.uab.tqs.snake.model;

public class Posicion {
    private final int x;
    private final int y;
    public Posicion(int x, int y) {
        if(x<0 || y<0){
            throw new IllegalArgumentException("Las coordenadas no pueden ser negativas");
        }
        this.x=x;
        this.y=y;
    }
    public int getX() {
        return this.x;
    }
    public int getY() {
        return this.y;
    }

    @Override
    public boolean equals(Object obj){
        if(obj instanceof Posicion){
            Posicion otra = (Posicion) obj;
            return this.x==otra.x && this.y==otra.y;
        }
        return false;
    }
}
