package battleship;

import javax.swing.SwingUtilities;

/**
 * Main.java
 * The entry point for the Battleship application.
 */
public class Runner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameLogic game = new GameLogic();
            new BattleshipGUI(game);
        });
    }
}