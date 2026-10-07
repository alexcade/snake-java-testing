package cat.uab.tqs.snake.model;

public class Posicion {
    private final int x;
    private final int y;
    public Posicion(int x, int y) {
        this.x=x;
        this.y=y;
    }
    public int getX() {
        return this.x;
    }
    public int getY() {
        return this.y;
    }
}
