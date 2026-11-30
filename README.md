# Snake Game — Software Quality Assurance & Testing (Java)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![JUnit](https://img.shields.io/badge/Testing-JUnit-25A162?style=flat-square&logo=junit5&logoColor=white)
![JaCoCo](https://img.shields.io/badge/Coverage-JaCoCo-red?style=flat-square)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVC-blue?style=flat-square)

An object-oriented implementation of the classic **Snake** arcade game built in **Java** under a strict **Software Quality Assurance (SQA)** and **Test-Driven** methodology. Rather than focusing solely on gameplay, this repository demonstrates systematic software verification, architectural decoupling, and exhaustive test suite design.

---

## Table of Contents
- [Overview](#overview)
- [System Architecture (MVC)](#system-architecture-mvc)
- [Key Game Mechanics & Edge-Case Handling](#key-game-mechanics--edge-case-handling)
- [Testing & Quality Assurance Strategy](#testing--quality-assurance-strategy)
- [Development Workflow](#development-workflow)
- [Build & Test Execution](#build--test-execution)
- [Authors](#authors)

---

## Overview

The project models a grid-based Snake game where every core component—from coordinate arithmetic and collision detection to safe food spawning and game-loop orchestration—is isolated and verified against formal testing criteria.

**Primary engineering goals:**
* Enforce separation of concerns via a clean **Model–View–Controller (MVC)** package structure.
* Achieve high statement, branch, and path coverage using **JUnit** and **JaCoCo**.
* Eliminate subtle state bugs (such as rapid double-key self-collisions or spawning food on occupied cells) through boundary analysis and defensive state validation.

---

## System Architecture (MVC)

The codebase is organized into decoupled packages following the MVC pattern so that business logic can be tested headlessly without UI dependencies:

* **`Model` (`Board`, `Snake`, `Position`, `FoodGenerator`)**
  * Encapsulates the 2D grid state, snake body segment coordinates, growth queue, score tracking, and win/loss conditions.
  * Implements deterministic rules for wall collisions, self-intersections, blocked cells, and full-board completion.
* **`View` (`GameView`)**
  * Handles rendering of the board state, snake segments, food items, and game-over/victory states independently from state mutation.
* **`Controller` (`GameController`)**
  * Orchestrates the game tick lifecycle, validates user direction inputs, triggers board updates, and manages full game resets.

---

## Key Game Mechanics & Edge-Case Handling

During development and refactoring, specific edge cases were identified, fixed, and locked down with regression tests:

* **Rapid Direction-Change Protection:** Prevents a player from queuing two 90-degree turns within a single game tick (e.g., moving `UP` $\rightarrow$ pressing `LEFT` then `DOWN` before the step executes), which would otherwise cause an unintended 180-degree self-collision.
* **Safe Food Generation:** Ensures new food coordinates are only generated on unoccupied cells (`FoodGenerator`), gracefully handling near-full boards without infinite loops.
* **Full-Board Victory Condition:** Detects when the snake occupies every available cell on the grid, triggering a clean win state rather than a spawn failure.
* **Out-of-Bounds & Blocked Cell Validation:** Explicitly checks coordinate limits (`[0, width-1]`, `[0, height-1]`) and obstacle positions before committing movement steps.
* **Stateless Full Reset:** Restores initial snake length, position, direction, score, and board state cleanly across consecutive sessions.

---

## Testing & Quality Assurance Strategy

The test suite was designed using formal white-box and black-box software testing techniques:

### 1. Black-Box Testing
* **Equivalence Partitioning & Boundary Value Analysis (BVA):** Validated grid boundaries (corners, edges, interior cells), minimum/maximum snake lengths, and valid vs. invalid directional transitions.
* **Pairwise & Data-Driven Testing:** Parameterized test suites covering combinations of board dimensions, snake orientations, and cell occupancy states.

### 2. White-Box Testing
* **Statement & Decision/Condition Coverage:** Targeted every conditional branch across movement, collision, and scoring logic.
* **Loop Testing:** Verified zero-iteration, single-iteration, typical, and boundary-max iterations across body-segment shifting and board-scanning loops.

### 3. Test Isolation & Mocking
* **Test Doubles / Mocks:** Used mock implementations for model/generator dependencies to test `GameController` state transitions and deterministic food placement in isolation.

### 4. Code Coverage Analysis
* **JaCoCo Integration:** Configured JaCoCo reporting to audit instruction and branch coverage across all packages, iteratively closing uncovered paths and refactoring complex methods into smaller, testable units.

---

## Development Workflow

The repository preserves the full feature-branching and Pull Request history used during collaborative development:
* **Feature branches (`feature/*`):** Incremental delivery of position logic, snake body growth, safe food generation, playable view, and full reset.
* **Bug-fix branches (`fix/*`):** Targeted fixes for out-of-bounds checks, blocked cell validation, and rapid direction inputs.
* **Testing & QA branches (`test/*`, `chore/*`):** Dedicated suites for white-box coverage, loop testing, pairwise data-driven tests, mock extensions, and JaCoCo configuration.

---

## Build & Test Execution

### Prerequisites
* **Java Development Kit (JDK)** 17 or higher
* **Apache Maven** 3.8+

### Running the Test Suite
```bash
# Clone the repository
git clone [https://github.com/alexcade/snake-java-testing.git](https://github.com/alexcade/snake-java-testing.git)
cd snake-java-testing
```
---

## Authors
* **Alex Cadevall** — [GitHub](https://github.com/alexcade)
* **Pol Chaves Valera**

*Developed as part of the Software Testing and Quality Assurance (TQS) coursework in the Computer Engineering degree at Universitat Autònoma de Barcelona (UAB).*

# Run all JUnit tests
mvn test

# Generate JaCoCo code coverage report
mvn test jacoco:report
