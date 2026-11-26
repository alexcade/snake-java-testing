package cat.uab.tqs.snake.model;

import java.util.ArrayList;
import java.util.List;

public class Snake {
    private final Posicion posicionInicial;
    private final Direccion direccionInicial;
    private int x;
    private int y;
    private Direccion direccion;
    private Direccion direccionUltimoMovimiento;
    private final List<Posicion> cuerpo;
    private boolean debeCrecer=false;

    public Snake(int x, int y, Direccion direccion) {
        if (direccion == null) {
            throw new IllegalArgumentException("La direccio inicial no pot ser nul·la");
        }
        this.posicionInicial = new Posicion(x, y);
        this.direccionInicial = direccion;
        this.x = x;
        this.y = y;
        this.direccion = direccion;
        this.direccionUltimoMovimiento = direccion;
        this.cuerpo = new ArrayList<>();
        this.cuerpo.add(posicionInicial);
    }

    public void reiniciar() {
        x = posicionInicial.getX();
        y = posicionInicial.getY();
        direccion = direccionInicial;
        direccionUltimoMovimiento = direccionInicial;
        cuerpo.clear();
        cuerpo.add(posicionInicial);
        debeCrecer = false;
    }

    public List<Posicion> getCuerpo() {
        return new ArrayList<>(this.cuerpo);
    }
    public int getX() {
        return this.x;
    }
    public int getY() {
        return this.y;
    }
    public Direccion getDireccion() {
        return direccion;
    }
    public Posicion getCabeza(){return this.cuerpo.get(0);}

    public void avanzar() {
        switch (direccion) {
            case DERECHA -> this.x++;
            case IZQUIERDA -> this.x--;
            case ARRIBA -> this.y++;
            case ABAJO ->this. y--;
        }
        direccionUltimoMovimiento = direccion;

        //Inserta la nueva cabeza al inicio del cuerpo y descarta la cola antigua
        cuerpo.add(0, new Posicion(this.x,this.y));
        if(debeCrecer){
            debeCrecer=false;
        }else {
            cuerpo.remove(cuerpo.size() - 1);
        }
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        if(nuevaDireccion==null)
            return;
        boolean esOpuesta =
                (direccionUltimoMovimiento == Direccion.DERECHA && nuevaDireccion == Direccion.IZQUIERDA) ||
                        (direccionUltimoMovimiento == Direccion.IZQUIERDA && nuevaDireccion == Direccion.DERECHA) ||
                        (direccionUltimoMovimiento == Direccion.ARRIBA && nuevaDireccion == Direccion.ABAJO) ||
                        (direccionUltimoMovimiento == Direccion.ABAJO && nuevaDireccion == Direccion.ARRIBA);

        if (!esOpuesta) {
            direccion = nuevaDireccion;
        }
    }

    public void crecer(){
        this.debeCrecer=true;
    }

    public boolean chocaConCuerpo(){
        if(cuerpo.size()<=3)
            return false; //Imposible que choque con menos de 4 segmentos

        Posicion cabeza=cuerpo.get(0);
        //Bucle para loop testing, comprueba si la cabeza coincide con alguna parte del cuerpo
        for(int i=1;i<cuerpo.size();i++){
            if(cabeza.equals(cuerpo.get(i)))
                return true;
        }
        return false;
    }
}
