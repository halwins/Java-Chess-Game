package com;

import com.UI.Board;
import com.UI.HomeView;
import com.UI.MusicManager;
import com.engine.ControlPanel;
import com.engine.GameController;
import com.engine.Level;
import com.logging.ChessLog;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point for the Chess Game.
 * Handles UI setup and game initialization.
 */
public class ChessGame {

    private static final ChessLog log = ChessLog.getLogger(ChessGame.class);
    private static JFrame mainFrame;

    // 🎨 LIGHT THEME COLORS
    private static final Color LIGHT_BG = Color.decode("#F5F5F5");         // Off-white
    private static final Color LIGHT_CONTROL_BG = Color.decode("#FFFFFF"); // Pure white
    private static final Color LIGHT_FG = Color.decode("#333333");         // Dark gray text
    private static final Color LIGHT_BORDER = Color.decode("#CCCCCC");     // Soft gray border

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            log.logInfo("Starting Chess Game UI initialization...");
            showHomeView();
        });
    }

    /**
     * Show the home/menu screen first
     */
    private static void showHomeView() {
        applyModernUI();

        mainFrame = new JFrame("Chess Master");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setMinimumSize(new Dimension(1000, 900));
        mainFrame.setLocationRelativeTo(null);
        mainFrame.getContentPane().setBackground(LIGHT_BG);
        
        // Add window listener for cleanup
        mainFrame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                MusicManager.getInstance().cleanup();
            }
        });

        // Create HomeView with callback
        HomeView homeView = new HomeView((vsAI, difficulty, playerPlaysWhite) -> {
            log.logInfof("Starting game - vsAI: %b, difficulty: %s, playerPlaysWhite: %b",
                    vsAI, difficulty, playerPlaysWhite);
            startGame(vsAI, difficulty, playerPlaysWhite);
        });

        homeView.setBackground(LIGHT_BG);
        homeView.setForeground(LIGHT_FG);

        mainFrame.add(homeView);
        mainFrame.setVisible(true);
        log.logInfo("HomeView displayed.");
    }

    /**
     * Public method to return to main menu (called from ControlPanel)
     */
    public static void showMainMenu(JFrame oldFrame) {
        if (oldFrame != null) oldFrame.dispose();
        showHomeView();
    }

    /**
     * Start the actual chess game with selected options
     */
    private static void startGame(boolean vsAI, String difficulty, boolean playerPlaysWhite) {
        Level level;
        switch (difficulty) {
            case "Trung bình": level = Level.MEDIUM; break;
            case "Khó": level = Level.HARD; break;
            default: level = Level.EASY;
        }

        log.logInfof("Creating game board with level: %s", level);

        // 🔧 Setup main window for game
        mainFrame.getContentPane().removeAll();
        mainFrame.setMinimumSize(new Dimension(960, 1000)); // 💡 Kích thước game UI
        mainFrame.setLayout(new BorderLayout(0, 0));
        mainFrame.setLocationRelativeTo(null);

        // --- Initialize game components ---
        int boardSize = 840; // 💡 Vừa chuẩn cho bàn 8x8
        Board board = new Board(boardSize, level);
        GameController controller = board.getController();

        // --- AI configuration ---
        if (vsAI) {
            controller.enableAI(true, !playerPlaysWhite);
            log.logInfof("AI enabled, AI plays: %s", playerPlaysWhite ? "Black" : "White");
        } else {
            controller.enableAI(false, false);
            log.logInfo("Two player mode enabled.");
        }

        // --- Flip board if black plays ---
        if (!playerPlaysWhite) {
            board.setFlipped(true);
            log.logInfo("Board flipped - black pieces at bottom.");
        }

        // --- Configure board appearance ---
        board.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_BORDER, 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // --- Control panel (bottom bar) ---
        ControlPanel controlPanel = createControlPanel(controller, board, mainFrame);

        // --- Layout ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(true);
        topPanel.setBackground(LIGHT_BG);
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        mainFrame.add(topPanel, BorderLayout.NORTH);
        mainFrame.add(board, BorderLayout.CENTER);
        mainFrame.add(controlPanel, BorderLayout.SOUTH);

        mainFrame.revalidate();
        mainFrame.repaint();
        log.logInfo("Game board initialized successfully.");

        // --- Update status periodically ---
        Timer timer = new Timer(400, e -> controlPanel.updateStatus(controller));
        timer.start();
        log.logDebug("Started status update timer.");
    }

    /**
     * Applies consistent UI settings and light theme.
     */
    private static void applyModernUI() {
        try {
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("Label.font", new Font("Segoe UI", Font.BOLD, 16));
            UIManager.put("Panel.background", LIGHT_BG);
            UIManager.put("Panel.foreground", LIGHT_FG);
            UIManager.put("Button.background", LIGHT_CONTROL_BG);
            UIManager.put("Button.foreground", LIGHT_FG);
            UIManager.put("Button.border", BorderFactory.createLineBorder(LIGHT_BORDER, 1));
            UIManager.put("ToolTip.background", new Color(240, 240, 240));
            UIManager.put("ToolTip.foreground", LIGHT_FG);
            log.logInfo("Applied modern Light UI theme.");
        } catch (Exception e) {
            log.logError("Failed to apply UI settings.", e);
        }
    }

    /**
     * Creates the control panel for game actions.
     */
    private static ControlPanel createControlPanel(GameController controller, Board board, JFrame frame) {
        ControlPanel panel = new ControlPanel(controller, board, frame);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(15, 25, 20, 25),
                BorderFactory.createLineBorder(LIGHT_BORDER, 1)
        ));
        panel.setOpaque(true);
        panel.setBackground(LIGHT_CONTROL_BG);
        panel.setForeground(LIGHT_FG);
        log.logDebug("Control panel created.");
        return panel;
    }
}


