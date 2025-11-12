package battleship;

import java.util.ArrayList;
import java.util.List;

/**
 * Ship.java
 * Represents a ship placed on the board, tracking its size and hits.
 */
public class Ship {

    private final int size;
    private final List<battleship.Tile> occupiedTiles;
    private int hitsTaken;
    public boolean announcedSunk;

    public Ship(int size) {
        this.size = size;
        this.occupiedTiles = new ArrayList<>();
        this.hitsTaken = 0;
        this.announcedSunk = false;
    }

    public void addTile(battleship.Tile tile) {
        occupiedTiles.add(tile);
        tile.setOccupiedBy(this);
    }

    public void registerHit() {
        hitsTaken++;
    }

    public boolean isFullySunk() {
        return hitsTaken == size;
    }

    public boolean isAnnouncedSunk() {
        return announcedSunk;
    }
    public void setAnnouncedSunk(boolean announcedSunk) {this.announcedSunk = announcedSunk;}

    // Getters
    public int getSize() { return size; }
    public int getHitsTaken() { return hitsTaken; }
    public List<battleship.Tile> getOccupiedTiles() { return occupiedTiles; }
}