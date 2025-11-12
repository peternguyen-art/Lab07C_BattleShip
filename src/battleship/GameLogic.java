package battleship;

import battleship.Tile.TileState;
import java.util.Optional;

/**
 * Game.java
 * The central game management class, coordinating the board and counter models.
 */
public class GameLogic {

    private final Board board;
    private final Counter counter;

    public GameLogic() {
        board = new Board();
        counter = new Counter();
        startGame();
    }

    public void startGame() {
        board.resetAndPlaceShips();
        counter.reset();
    }

    /**
     * Processes a player move (missile fire).
     * @return The new state of the tile clicked (HIT or MISS).
     */
    public TileState processMove(int row, int col) {
        Tile tile = board.getTile(row, col);

        // Check if the tile has already been hit or missed
        if (tile == null || tile.getState() != TileState.BLANK) {
            assert tile != null;
            return tile.getState();
        }

        if (tile.getOccupiedBy() != null) {
            // It's a HIT
            tile.setState(TileState.HIT);
            tile.getOccupiedBy().registerHit();
            counter.updateHitCount();
            return TileState.HIT;
        } else {
            // It's a MISS
            tile.setState(TileState.MISS);
            counter.updateMissCount();
            return TileState.MISS;
        }
    }

    /** Checks if any ship has just been sunk that hasn't been announced yet. */
    public Optional<Ship> getSunkShip() {
        return board.getShips().stream()
                .filter(Ship::isFullySunk)
                .filter(ship -> !ship.announcedSunk)
                .filter(s -> s.getOccupiedTiles().get(0).getState() == TileState.HIT)
                .findFirst();
    }

//    public Optional<Ship> getUnannouncedSunkShip() {
//        return board.getShips().stream()
//                .filter(Ship::isAnnouncedSunk)
//                .findFirst();
//    }

    public boolean isWin() {
        return counter.getTotalHit() == 17;
    }

    public boolean isLoss() {
        return counter.getStrikeCnt() >= 3;
    }

    // Getters for GUI
    public Board getBoard() { return board; }
    public Counter getCounter() { return counter; }
}