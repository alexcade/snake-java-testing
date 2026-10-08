package cat.uab.tqs.snake.model;

public class Snake {
    private int x;
    private int y;
    private Direccion direccion;

    public Snake(int x, int y, Direccion direccion){
        this.x = x;
        this.y = y;
        this.direccion = direccion;
    }

    public void avanzar() {
        switch (direccion) {
            case DERECHA -> x++;
            case IZQUIERDA -> x--;
            case ARRIBA -> y++;
            case ABAJO -> y--;
        }
    }
    public int getX() {return this.x;}
    public int getY(){return this.y;}
    public Direccion getDireccion() {
        return direccion;
    }
    public void cambiarDireccion(Direccion nuevaDireccion) {
        boolean esOpuesta =
                (direccion == Direccion.DERECHA && nuevaDireccion == Direccion.IZQUIERDA) ||
                        (direccion == Direccion.IZQUIERDA && nuevaDireccion == Direccion.DERECHA) ||
                        (direccion == Direccion.ARRIBA && nuevaDireccion == Direccion.ABAJO) ||
                        (direccion == Direccion.ABAJO && nuevaDireccion == Direccion.ARRIBA);

        if (!esOpuesta) {
            direccion = nuevaDireccion;
        }
    }


}
