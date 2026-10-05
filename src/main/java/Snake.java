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
        if(this.direccion == Direccion.DERECHA){
            this.x++;
        }
    }
    public int getX() {return this.x;}
    public int getY(){return this.y;}
}
