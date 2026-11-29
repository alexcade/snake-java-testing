# TQS - Práctica 1: Juego Snake (Java / MVC)

Aplicación del juego **Snake** desarrollada en Java siguiendo el patrón **Modelo-Vista-Controlador (MVC)** y metodología **TDD** para la asignatura *Test i Qualitat del Software (TQS)*.

## Integrantes del grupo
* **Pol Chaves Valera** (NIU: 1748408)
* **Alex Cadevall Alvarez** (NIU: 1744540)

## Estructura del proyecto
* `src/main/java/cat/uab/tqs/snake/model`: Lógica pura del dominio (`Posicion`, `Direccion`, `Comida`, `Snake`, `Tablero` e interfaces `GeneradorAleatori` y `ValidadorCasella`).
* `src/main/java/cat/uab/tqs/snake/controller`: Control del ciclo de juego, colisiones, puntuación y reinicio (`GameController`).
* `src/main/java/cat/uab/tqs/snake/view`: Interfaz gráfica pasiva en Java Swing (`SnakeWindow`, `SnakePanel`).
* `src/main/java/cat/uab/tqs/snake/Main.java`: Punto de entrada ejecutable de la aplicación.
* `src/test/java/cat/uab/tqs/snake`: Suite completa de pruebas unitarias con JUnit 5 y Mockito.

## Ejecución y pruebas
* **Ejecutar el juego:** Lanzar la clase `cat.uab.tqs.snake.Main` (controles: flechas de dirección para mover, `R` para reiniciar).
* **Ejecutar tests y cobertura JaCoCo:**
  ```bash
  mvn verify
