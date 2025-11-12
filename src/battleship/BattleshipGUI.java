package battleship;

import battleship.Tile.TileState;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Optional;

/**
 * BattleshipGUI.java
 * The main JFrame for the game, acting as the View and Controller.
 */
public class BattleshipGUI extends JFrame implements ActionListener {

    private final GameLogic game;

    // GUI Components (View)
    JPanel mainPanel;
    private final JButton[][] boardButtons = new JButton[10][10];
    private final JLabel missCountLabel = new JLabel("Miss Streak: 0/5");
    private final JLabel strikeCountLabel = new JLabel("Strikes: 0/3");
    private final JLabel totalMissLabel = new JLabel("Total Misses: 0");
    private final JLabel totalHitLabel = new JLabel("Total Hits: 0/17");

    public BattleshipGUI(GameLogic game) {
        super("Single Player Battleship");
        this.game = game;
        setupGUI();
        updateCounterDisplay();
    }

    private void setupGUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));

        // --- Board Panel Setup ---
        JPanel boardPanel = new JPanel(new GridLayout(10, 10));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                JButton button = new JButton(TileState.BLANK.display);
                button.setFont(new Font("Monospaced", Font.BOLD, 18));
                button.setBackground(TileState.BLANK.color);
                button.setForeground(Color.BLACK);
                button.setFocusPainted(false);
                button.setActionCommand(r + "," + c);
                button.addActionListener(this);
                boardButtons[r][c] = button;
                boardPanel.add(button);
            }
        }
        mainPanel.add(boardPanel, BorderLayout.CENTER);

        // --- Status Panel Setup ---
        JPanel statusPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        statusPanel.setBorder(BorderFactory.createTitledBorder("Game Status"));
        statusPanel.add(totalHitLabel);
        statusPanel.add(missCountLabel);
        statusPanel.add(strikeCountLabel);
        statusPanel.add(totalMissLabel);
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        // --- Control Panel Setup ---
        JButton playAgainButton = new JButton("Play Again");
        JButton quitButton = new JButton("Quit");

        playAgainButton.addActionListener(e -> handlePlayAgain());
        quitButton.addActionListener(e -> handleQuit());

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.add(playAgainButton);
        controlPanel.add(quitButton);
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        add(mainPanel);

        setPreferredSize(new Dimension(600, 650));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /** Handles tile clicks (the main game action). */
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        if (command == null || !command.contains(",")) return;

        String[] parts = command.split(",");
        int r = Integer.parseInt(parts[0]);
        int c = Integer.parseInt(parts[1]);

        JButton clickedButton = boardButtons[r][c];

        // Ensure the tile is clickable (BLANK state) before processing
        if (game.getBoard().getTile(r, c).isBlank()) {

            // 1. Process the move in the Game Controller/Model
            TileState newState = game.processMove(r, c);

            // 2. Update the View based on the result
            updateTileDisplay(r, c, newState);
            updateCounterDisplay();

            // 3. Check for special conditions (Sunk, Win, Loss)
            Optional<Ship> sunkShip = game.getSunkShip();
            if (sunkShip.isPresent()) {
                Ship ship = sunkShip.get();
                showGameMessage("Ship Sunk!", "You have sunk a ship of size " + ship.getSize() + "!", JOptionPane.INFORMATION_MESSAGE);
                ship.getOccupiedTiles().getFirst().setState(TileState.HIT);
                ship.setAnnouncedSunk(true);
            }

            if (game.isWin()) {
                showGameMessage("Victory!", "Congratulations! You sunk all 5 ships (Total Hits: 17).", JOptionPane.INFORMATION_MESSAGE);
                endGame();
            } else if (game.isLoss()) {
                showGameMessage("Game Over", "STRIKE OUT! You reached 3 strike streaks. Better luck next time!", JOptionPane.INFORMATION_MESSAGE);
                endGame();
            }
        }
    }

    /** Updates the appearance of a specific tile button. */
    private void updateTileDisplay(int r, int c, TileState state) {
        JButton button = boardButtons[r][c];
        button.setText(state.display);
        button.setBackground(state.color);
        button.setEnabled(false); // Crucial: Disable button after it's clicked
        button.setForeground(Color.BLACK);
    }

    /** Updates all status labels based on the Counter model. */
    private void updateCounterDisplay() {
        Counter c = game.getCounter();
        missCountLabel.setText("Miss Streak: " + c.getMissCnt() + "/5");
        strikeCountLabel.setText("Strikes: " + c.getStrikeCnt() + "/3");
        totalMissLabel.setText("Total Misses: " + c.getTotalMiss());
        totalHitLabel.setText("Total Hits: " + c.getTotalHit() + "/17");
    }

    /** Disables all game interaction and reveals remaining ships. */
    private void endGame() {
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                boardButtons[r][c].setEnabled(false);
                // Reveal remaining ships
                Tile t = game.getBoard().getTile(r, c);
                if (t.getState() == TileState.BLANK && t.getOccupiedBy() != null) {
                    boardButtons[r][c].setText("S"); // S for Ship
                    boardButtons[r][c].setBackground(Color.DARK_GRAY);
                }
            }
        }
    }

    /** Handles the 'Play Again' button click. */
    private void handlePlayAgain() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit the current game and start a new one?",
                "Play Again", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            game.startGame(); // Reset Model
            resetGUI();       // Reset View
            updateCounterDisplay();
        }
    }

    /** Resets the appearance of the entire board. */
    private void resetGUI() {
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                boardButtons[r][c].setEnabled(true);
                boardButtons[r][c].setText(TileState.BLANK.display);
                boardButtons[r][c].setBackground(TileState.BLANK.color);
            }
        }
    }

    /** Prompts the user before quitting. */
    private void handleQuit() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit the game?",
                "Quit Game", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** Custom method to display dialog messages (replacing alert/confirm). */
    private void showGameMessage(String title, String message, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}