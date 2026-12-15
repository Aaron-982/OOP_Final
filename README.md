# OOP Final: Collision Simulator

A Java Swing app that simulates collisions and gravity. The launcher menu opens one of three simulations:

- **1D Square Collisions**: two squares colliding along a line
- **2D Circular Collisions**: circles bouncing around in a box
- **Gravity**: circles falling and bouncing under gravity

## Project structure

```
src/
├── Main.java               # entry point and launcher menu
├── SimulationWindow.java   # window with Start / Pause / Reset / Close controls
├── shapes/                 # bodies and their physics
│   ├── Shape.java          # abstract base (position, velocity, wall collisions)
│   ├── Circle.java
│   └── Square.java
└── simulation/             # the simulation modes
    ├── Simulation.java     # abstract base (frame timer, step/start/stop/reset)
    ├── SquareCollision.java
    ├── TwoDCollision.java
    └── GravityPanel.java
```

To add a new mode, extend `Simulation` in `simulation/` and add a case for it in `Main.openSimulation`.

## Build and run

From the project root:

```
javac -d out $(find src -name "*.java")
java -cp out Main
```
