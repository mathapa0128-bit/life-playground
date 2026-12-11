package com.playground.life;

import java.util.Arrays;
import java.util.Random;

/**
 * The simulation grid: holds every cell and advances the whole board one generation at a time.
 *
 * <p><b>Wrapping edges.</b> The board is a torus: a cell on the right edge has neighbours on
 * the left edge, and the top row touches the bottom row. That way a glider leaving one side
 * comes back in on the other instead of crashing into a wall.
 *
 * <p><b>Cell ages.</b> Rather than a plain true/false per cell, the board stores how many
 * generations each cell has been alive (0 = dead). The UI uses this to colour young and old
 * cells differently, so stable structures stand out from moving ones.
 *
 * <p><b>Double buffering.</b> All cells must change at the same moment. {@link #step()} writes
 * the new generation into a second array and then swaps the two, so no cell sees a neighbour
 * that has already been updated in the same step.
 */
public class Board {

    /** Upper limit on a cell's age, so very old cells never overflow the counter. */
    private static final int MAX_AGE = 10_000;

    private final int width;
    private final int height;
    /** Current generation, row by row: index = y * width + x. Value 0 = dead, n > 0 = age. */
    private int[] ages;
    /** Scratch array for the next generation; swapped with {@code ages} after each step. */
    private int[] next;
    private Rule rule = Rule.CONWAY;
    private long generation;

    /**
     * Creates an empty board.
     *
     * @param width  number of columns
     * @param height number of rows
     */
    public Board(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Board must have positive size");
        }
        this.width = width;
        this.height = height;
        this.ages = new int[width * height];
        this.next = new int[width * height];
    }

    public int width() { return width; }
    public int height() { return height; }
    /** @return how many times {@link #step()} has run since the last clear or randomize */
    public long generation() { return generation; }
    public Rule rule() { return rule; }
    /** Switches the rule; takes effect on the next step, the current cells are kept. */
    public void setRule(Rule rule) { this.rule = rule; }

    /**
     * Converts (x, y) to an array index. {@code floorMod} wraps out-of-range coordinates,
     * e.g. x = -1 becomes width - 1. This is what makes the board a torus.
     */
    private int index(int x, int y) {
        return Math.floorMod(y, height) * width + Math.floorMod(x, width);
    }

    public boolean isAlive(int x, int y) {
        return ages[index(x, y)] > 0;
    }

    /** @return how many generations the cell has been alive, or 0 if it is dead */
    public int age(int x, int y) {
        return ages[index(x, y)];
    }

    /** Makes a cell alive or dead. A cell that is already alive keeps its age. */
    public void set(int x, int y, boolean alive) {
        int i = index(x, y);
        if (alive) {
            if (ages[i] == 0) ages[i] = 1;
        } else {
            ages[i] = 0;
        }
    }

    /** @return the number of live cells on the board */
    public int population() {
        int n = 0;
        for (int a : ages) if (a > 0) n++;
        return n;
    }

    /** Counts the live cells among the eight surrounding a cell (with wrapping). */
    public int neighbours(int x, int y) {
        int n = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if ((dx != 0 || dy != 0) && isAlive(x + dx, y + dy)) n++;
            }
        }
        return n;
    }

    /**
     * Advances the board by one generation using the current {@link Rule}.
     * Surviving cells get one generation older; newborn cells start at age 1.
     */
    public void step() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int i = y * width + x;
                int n = neighbours(x, y);
                if (ages[i] > 0) {
                    next[i] = rule.survives(n) ? Math.min(ages[i] + 1, MAX_AGE) : 0;
                } else {
                    next[i] = rule.born(n) ? 1 : 0;
                }
            }
        }
        // Swap buffers instead of allocating a new array every generation.
        int[] tmp = ages;
        ages = next;
        next = tmp;
        generation++;
    }

    /** Kills every cell and resets the generation counter. */
    public void clear() {
        Arrays.fill(ages, 0);
        generation = 0;
    }

    /**
     * Fills the board with random cells ("soup").
     *
     * @param density chance (0.0 - 1.0) that any given cell starts alive
     * @param random  source of randomness; pass a seeded Random for repeatable results
     */
    public void randomize(double density, Random random) {
        for (int i = 0; i < ages.length; i++) {
            ages[i] = random.nextDouble() < density ? 1 : 0;
        }
        generation = 0;
    }
}
