package cat.uab.tqs.snake.view;

import cat.uab.tqs.snake.controller.GameController;
import cat.uab.tqs.snake.model.Direccion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SnakeWindow extends JFrame {
    private final GameController controller;
    private final Timer timer;
    private final JLabel puntuacion = new JLabel();
    private final JLabel estado = new JLabel();

    public SnakeWindow(GameController controller, Consumer<Direccion> cambiarDireccion) {
        super("TQS Snake");
        this.controller = controller;
        SnakePanel panel = new SnakePanel(controller);
        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        puntuacion.setFont(puntuacion.getFont().deriveFont(Font.BOLD, 18f));
        estado.setFont(estado.getFont().deriveFont(Font.BOLD));
        estado.setForeground(new Color(30, 90, 60));
        JPanel pie = new JPanel(new GridLayout(2, 1, 0, 4));
        pie.add(estado);
        pie.add(new JLabel("Flechas: mover    |    R: reiniciar"));
        contenido.add(puntuacion, BorderLayout.NORTH);
        contenido.add(panel, BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
        actualizarEstado();
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        asociarTecla("UP", () -> cambiarDireccion.accept(Direccion.ARRIBA));
        asociarTecla("DOWN", () -> cambiarDireccion.accept(Direccion.ABAJO));
        asociarTecla("LEFT", () -> cambiarDireccion.accept(Direccion.IZQUIERDA));
        asociarTecla("RIGHT", () -> cambiarDireccion.accept(Direccion.DERECHA));
        asociarTecla("R", () -> {
            controller.reiniciar();
            actualizarEstado();
            panel.repaint();
        });

        timer = new Timer(150, event -> {
            controller.actualitzar();
            actualizarEstado();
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

    private void actualizarEstado() {
        puntuacion.setText("Puntuacion: " + controller.getPuntuacion());
        if (!controller.isGameOver()) {
            estado.setText("En juego");
        } else if (!controller.getTablero().hiHaCasellaLliure(controller.getSnake())) {
            estado.setText("¡Tablero completo! Partida terminada. Pulsa R.");
        } else {
            estado.setText("Game Over. Pulsa R para reiniciar.");
        }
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
