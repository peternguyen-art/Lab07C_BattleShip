package battleship;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Board.java
 * Manages the 10x10 grid of Tiles and ship placement logic.
 */
public class Board {

    public final int SIZE = 10;
    private final Tile[][] tileGrid;
    private final List<Ship> ships;
    private final Random random = new Random();
    private final int[] SHIP_SIZES = {5, 4, 3, 3, 2};

    public Board() {
        tileGrid = new Tile[SIZE][SIZE];
        ships = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                tileGrid[r][c] = new Tile(r, c);
            }
        }
    }

    /** Resets the board and places new ships. */
    public void resetAndPlaceShips() {
        // 1. Reset Tiles
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                tileGrid[r][c].reset();
            }
        }
        // 2. Place Ships
        ships.clear();
        for (int size : SHIP_SIZES) {
            Ship ship = new Ship(size);
            ships.add(ship);
            if (!tryPlaceShip(ship)) {
                System.err.println("Failed to place ship of size: " + size);
            }
        }
    }

    /** Helper method to find a valid random location for a ship. */
    private boolean tryPlaceShip(Ship ship) {
        final int MAX_ATTEMPTS = 500;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            boolean isVertical = random.nextBoolean();
            int rStart, cStart;

            if (isVertical) {
                rStart = random.nextInt(SIZE - ship.getSize() + 1);
                cStart = random.nextInt(SIZE);
            } else {
                rStart = random.nextInt(SIZE);
                cStart = random.nextInt(SIZE - ship.getSize() + 1);
            }

            if (isValidPlacement(rStart, cStart, ship.getSize(), isVertical)) {
                for (int i = 0; i < ship.getSize(); i++) {
                    int r = isVertical ? rStart + i : rStart;
                    int c = isVertical ? cStart : cStart + i;
                    ship.addTile(tileGrid[r][c]);
                }
                return true;
            }
        }
        return false;
    }

    /** Checks if a placement location is valid (no overlaps). */
    private boolean isValidPlacement(int rStart, int cStart, int size, boolean isVertical) {
        for (int i = 0; i < size; i++) {
            int r = isVertical ? rStart + i : rStart;
            int c = isVertical ? cStart : cStart + i;

            // Check for overlap
            if (tileGrid[r][c].getOccupiedBy() != null) return false;
        }
        return true;
    }

    // Getters
    public Tile getTile(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) return null;
        return tileGrid[row][col];
    }

    public List<Ship> getShips() { return ships; }
}