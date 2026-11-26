package cat.uab.tqs.snake.view;

import cat.uab.tqs.snake.controller.GameController;
import cat.uab.tqs.snake.model.Direccion;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public class SnakeWindow extends JFrame {
    private final Timer timer;

    public SnakeWindow(GameController controller, Consumer<Direccion> cambiarDireccion) {
        super("TQS Snake");
        SnakePanel panel = new SnakePanel(controller);
        setContentPane(panel);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        asociarTecla("UP", () -> cambiarDireccion.accept(Direccion.ARRIBA));
        asociarTecla("DOWN", () -> cambiarDireccion.accept(Direccion.ABAJO));
        asociarTecla("LEFT", () -> cambiarDireccion.accept(Direccion.IZQUIERDA));
        asociarTecla("RIGHT", () -> cambiarDireccion.accept(Direccion.DERECHA));
        asociarTecla("R", () -> {
            controller.reiniciar();
            panel.repaint();
        });

        timer = new Timer(200, event -> {
            controller.actualitzar();
            panel.repaint();
        });
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                timer.stop();
            }
        });
        pack();
        setLocationRelativeTo(null);
    }

    private void asociarTecla(String tecla, Runnable accion) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(tecla), tecla);
        getRootPane().getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                accion.run();
            }
        });
    }

    public void mostrar() {
        setVisible(true);
        timer.start();
    }
}
