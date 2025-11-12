package battleship;

import java.awt.Color;

/**
 * Tile.java
 * Represents a single cell on the 10x10 board.
 */
public class Tile {

    /** Enum to represent the visual state of a board cell. */
    public enum TileState {
        BLANK("~", new Color(173, 216, 230)), // Light Blue Wave (BLANK)
        MISS("M", Color.YELLOW), // Yellow M (MISS)
        HIT("X", Color.RED); // Red X (HIT)

        public final String display;
        public final Color color;

        TileState(String display, Color color) {
            this.display = display;
            this.color = color;
        }
    }

    private final int row;
    private final int col;
    private TileState state;
    private battleship.Ship occupiedBy; // Reference to the ship occupying this tile, or null

    public Tile(int row, int col) {
        this.row = row;
        this.col = col;
        this.state = TileState.BLANK;
        this.occupiedBy = null;
    }

    public void reset() {
        this.state = TileState.BLANK;
        this.occupiedBy = null;
    }

    public boolean isBlank() {
        return this.state == TileState.BLANK;
    }

    // Getters and Setters
    public TileState getState() { return state; }
    public void setState(TileState state) { this.state = state; }
    public battleship.Ship getOccupiedBy() { return occupiedBy; }
    public void setOccupiedBy(battleship.Ship occupiedBy) { this.occupiedBy = occupiedBy; }
    public int getRow() { return row; }
    public int getCol() { return col; }
}