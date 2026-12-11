# Life Playground

An interactive sandbox for Conway's Game of Life and other Life-like rules, written in plain Java 17 with Swing. When it's finished, you'll be able to paint cells with the mouse, stamp classic patterns, switch rules while the simulation runs, and watch cells change colour as they age.

## Status: work in progress

This project is being built in stages.

- [x] **Simulation core**: `Rule` (B/S rule notation such as `B3/S23`) and `Board` (wrapping grid, cell ages, step logic)
- [ ] Patterns, colour themes and unit tests
- [ ] Swing window with mouse drawing and keyboard controls

## Classes so far

| Class | What it does |
|---|---|
| `Rule` | Parses and stores a Life-like rule. Includes Conway, HighLife, Seeds, Day & Night and Maze. |
| `Board` | The grid. Edges wrap around, each cell keeps its age, and `step()` advances one generation. |

## Build

```bash
mvn compile
```

Requires Java 17+ and Maven (or open the folder in IntelliJ IDEA).
