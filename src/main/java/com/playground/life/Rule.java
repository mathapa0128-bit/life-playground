package com.playground.life;

/**
 * A rule for a "Life-like" cellular automaton, written in B/S notation.
 *
 * <p>In every generation each cell counts its eight neighbours (0-8) and:
 * <ul>
 *   <li><b>B (birth)</b> - a dead cell comes alive if its count is listed after "B".</li>
 *   <li><b>S (survival)</b> - a live cell stays alive if its count is listed after "S";
 *       otherwise it dies.</li>
 * </ul>
 * Conway's original Game of Life is {@code B3/S23}: a dead cell with exactly 3 neighbours
 * is born, and a live cell with 2 or 3 neighbours survives.
 *
 * <p>Implementation note: the allowed counts are stored as bit masks. Bit {@code n} set in
 * {@code birthMask} means "born with n neighbours". Checking a rule is then a single
 * bitwise AND, which keeps the simulation loop fast.
 *
 * @param name        human-readable name shown in the UI
 * @param birthMask   bit n set = a dead cell with n neighbours is born
 * @param surviveMask bit n set = a live cell with n neighbours survives
 */
public record Rule(String name, int birthMask, int surviveMask) {

    /** The classic Game of Life. */
    public static final Rule CONWAY = parse("Conway's Life", "B3/S23");
    /** Like Conway, plus birth on 6 neighbours; famous for its self-copying "replicator". */
    public static final Rule HIGH_LIFE = parse("HighLife", "B36/S23");
    /** No cell ever survives, so every generation is brand new; patterns explode outward. */
    public static final Rule SEEDS = parse("Seeds", "B2/S");
    /** Symmetric rule: live and dead regions behave the same way. */
    public static final Rule DAY_AND_NIGHT = parse("Day & Night", "B3678/S34678");
    /** Cells survive easily, so random soups grow into maze-like corridors. */
    public static final Rule MAZE = parse("Maze", "B3/S12345");

    /** All built-in rules, in the order the UI cycles through them. */
    public static final Rule[] ALL = {CONWAY, HIGH_LIFE, SEEDS, DAY_AND_NIGHT, MAZE};

    /**
     * Builds a rule from B/S notation such as {@code "B36/S23"}.
     *
     * @throws IllegalArgumentException if the text is not valid B/S notation
     */
    public static Rule parse(String name, String notation) {
        String[] parts = notation.toUpperCase().split("/");
        if (parts.length != 2 || !parts[0].startsWith("B") || !parts[1].startsWith("S")) {
            throw new IllegalArgumentException("Expected B.../S... notation but got: " + notation);
        }
        return new Rule(name, mask(parts[0].substring(1)), mask(parts[1].substring(1)));
    }

    /** Turns a string of digits such as "23" into a bit mask (bits 2 and 3 set). */
    private static int mask(String digits) {
        int m = 0;
        for (char c : digits.toCharArray()) {
            if (c < '0' || c > '8') {
                throw new IllegalArgumentException("Neighbour count must be 0-8: " + c);
            }
            m |= 1 << (c - '0');
        }
        return m;
    }

    /** @return true if a dead cell with this many live neighbours comes alive */
    public boolean born(int neighbours) {
        return (birthMask & (1 << neighbours)) != 0;
    }

    /** @return true if a live cell with this many live neighbours stays alive */
    public boolean survives(int neighbours) {
        return (surviveMask & (1 << neighbours)) != 0;
    }

    /** @return the rule written back in B/S notation, e.g. "B3/S23" */
    public String notation() {
        return "B" + digits(birthMask) + "/S" + digits(surviveMask);
    }

    /** Inverse of {@link #mask(String)}: lists the set bits as digits. */
    private static String digits(int m) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i <= 8; i++) {
            if ((m & (1 << i)) != 0) sb.append(i);
        }
        return sb.toString();
    }
}
