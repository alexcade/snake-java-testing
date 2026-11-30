# Snake Game — Java MVC & Testing Suite

Implementación del clásico juego **Snake** en **Java 17**, diseñada bajo el patrón **Modelo-Vista-Controlador (MVC)** y desarrollada siguiendo metodología **TDD (Test-Driven Development)**.

El objetivo principal del proyecto es demostrar buenas prácticas de **ingeniería del software, arquitectura desacoplada y aseguramiento de la calidad (QA)** mediante una suite exhaustiva de pruebas unitarias automatizadas y análisis de cobertura.

---

## Stack tecnológico

* **Lenguaje:** Java 17
* **Gestión y construcción:** Apache Maven
* **Testing:** JUnit 5 (Jupiter), Mockito
* **Cobertura de código:** JaCoCo
* **Interfaz gráfica:** Java Swing

---

## Arquitectura (MVC)

El proyecto separa estrictamente la lógica de dominio de la interfaz gráfica para garantizar que todo el núcleo del juego sea determinista y 100 % testeable sin depender de la UI:

* **`src/main/java/cat/uab/tqs/snake/model`** — Lógica pura del dominio:
  * `Posicion`, `Direccion`, `Comida`, `Snake`, `Tablero`
  * Interfaces para inyección de dependencias y desacoplamiento: `GeneradorAleatori`, `ValidadorCasella`
* **`src/main/java/cat/uab/tqs/snake/controller`** — Control del ciclo de juego, detección de colisiones, puntuación, crecimiento diferido y reinicio (`GameController`).
* **`src/main/java/cat/uab/tqs/snake/view`** — Interfaz gráfica pasiva en Java Swing (`SnakeWindow`, `SnakePanel`).
* **`src/main/java/cat/uab/tqs/snake/Main.java`** — Punto de entrada de la aplicación.

---

## Estrategia de testing y calidad

La suite de pruebas (`src/test/java/cat/uab/tqs/snake`) aplica sistemáticamente técnicas de caja negra, caja blanca y aislamiento de dependencias:

* **Metodología TDD:** Desarrollo guiado por pruebas (*Red-Green-Refactor*) desde las entidades del dominio hasta el controlador.
* **Pruebas de caja negra:**
  * Partición equivalente y análisis de valores límite / frontera.
  * *Data-Driven Testing* (pruebas parametrizadas).
  * Pruebas de transición de estados (ciclo de vida de la partida, *Game Over*, reinicio).
* **Pruebas de caja blanca:**
  * Cobertura de decisiones y condiciones (*Decision/Condition Coverage*).
  * Cobertura de caminos (*Path Coverage*) y pruebas de bucles (*Loop Testing*).
* **Diseño por Contrato (DbC):** Verificación explícita de precondiciones y manejo de argumentos inválidos o nulos.
* **Dobles de prueba (*Test Doubles*):** Uso de *mocks* y *stubs* (manuales y con **Mockito**) para aislar el comportamiento de `GeneradorAleatori`, `ValidadorCasella` y `Snake`.
* **Pruebas de regresión:** Casos específicos para asegurar la estabilidad ante escenarios límite (p. ej., tablero completamente lleno).

### Suite de tests
* `model/PosicionTest.java`
* `model/ComidaTest.java`
* `model/GeneradorComidaTest.java`
* `model/SnakeTest.java`
* `model/TableroTest.java`
* `controller/GameControllerTest.java`

---

## Cómo ejecutar el proyecto

### Requisitos previos
* JDK 17 o superior
* Apache Maven 3.x

### Ejecutar tests y generar informe de cobertura (JaCoCo)
```bash
mvn verify
```
Tras la ejecución, el informe HTML de cobertura se genera en:
```text
target/site/jacoco/index.html
```

Para ejecutar únicamente los tests unitarios:
```bash
mvn test
```

### Ejecutar el juego
```bash
mvn compile
java -cp target/classes cat.uab.tqs.snake.Main
```

**Controles:**
* Flechas de dirección (`↑` `↓` `←` `→`): mover la serpiente.
* `R`: reiniciar la partida.

---

## Documentación adicional

* [`Informe Práctica 1 - Snake.pdf`](./Informe%20Pr%C3%A1ctica%201%20-%20Snake.pdf): Memoria técnica con el detalle del diseño de casos de prueba, estrategia TDD y análisis de cobertura.

---

## Autoría

Proyecto desarrollado por **Alex Cadevall Alvarez** (en colaboración con Pol Chaves Valera) en el marco de la asignatura *Test i Qualitat del Software (TQS)* — Universitat Autònoma de Barcelona (UAB).
