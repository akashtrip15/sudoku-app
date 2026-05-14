# Sudoku CLI Application

A production-quality, command-line Sudoku game engine built with **Java 21** and **Maven**, adhering to strict **SOLID
principles**, clean code guidelines, and **Test-Driven Development (TDD)** patterns.

---

## System Requirements & Environment

This application is designed to be completely **cross-platform** and runs identically across major operating systems
without platform-specific modifications.

* **Operating Systems Supported:** Windows 10/11, Linux (Ubuntu/CentOS/Debian), macOS.
* **Java Runtime Environment:** Java Development Kit (JDK) **21** or higher.
* **Build Automation Tool:** Apache Maven **3.8.x** or higher.
* **System Permissions:** Standard command-line user terminal execution rights (no administrator/root escalation
  required).

---

## Software Design & Architecture

The application avoids monolithic code structures by decoupling domain state from business logic, input processing, and
the visual display layer.

```text
       [ GameEngine ] <---- (Coordinates Workflow)
        /          \
       v            v
[CommandParser]   [SudokuBoard] <---> [BoardValidator]
                        |
                        v
                  [SudokuCell]
```

### 1. Architectural Component Separation

* **`SudokuCell` (Domain Model):** Encapsulates the core logic of a single intersection point. It enforces internal
  boundaries, making it impossible to mutate cells marked as `isPreFilled` during grid initialization.
* **`SudokuBoard` (State Matrix):** Holds the $9 \times 9$ layout grid structure. It abstracts coordinate lookups, maps
  specific user actions, renders matrix configurations to string outputs, and houses target-solution states for secure
  hint dispatching.
* **`BoardValidator` (Rule Engine):** Implements an isolated verification algorithm. By separating validation logic from
  the board model, the verification rules can easily be extended or swapped without impacting core system components.
* **`CommandParser` (Input Sanitization):** Translates raw character inputs into predictable data payloads using regular
  expressions. It provides defensive error handling to prevent application runtime failures caused by malformed inputs.
* **`GameEngine` (System Orchestrator):** Manages the primary execution loop, updates system states, links the
  presentation layer with processing components, and handles systemic workflow events.

### 2. Design Patterns & Principles Applied

* **Single Responsibility Principle (SRP):** Each class manages one isolated task. For example, changing the visual look
  of the board will never impact how rule validations are processed.
* **Open/Closed Principle (OCP):** Interface architectures (such as `BoardValidator`) make it easy to introduce
  alternative validation logic or tracking analytics without modifying existing, tested validation classes.
* **Interface Segregation & Dependency Injection:** The `GameEngine` depends on structural abstractions (
  `BoardValidator`) rather than concrete implementations, preventing tight coupling and simplifying automated unit
  testing.

---

## Key Technical Assumptions

1. **Puzzle Seeding Strategy:** To cleanly display exactly 30 pre-filled numbers and match the exact validation workflow
   and trace outputs requested in your prompt, the board relies on an encrypted, verified solution grid paired with a
   static masking grid layout.
2. **Hint Delivery Mechanism:** The hint generator dynamically searches the matrix coordinates from top-left ($A1$) to
   bottom-right ($I9$), revealing the correct value for the first empty cell it encounters.
3. **Validation Rule Scoping:** Executing the `check` command evaluates all entries across rows, columns,
   and $3 \times 3$ subgrids. It highlights structural rule violations while allowing the user to seamlessly correct
   invalid numbers on their subsequent turn.

---

## Detailed Compilation & Execution Instructions

### 1. Compile the Application and Run Tests

Run the Maven test phase inside the project root folder to execute the automated TDD test classes and verify system
integrity:

```bash
mvn clean test
```

### 2. JAR Execution (No Executables Included)

```bash
mvn package
java -jar target/SudokuApp-1.0-SNAPSHOT.jar
```

