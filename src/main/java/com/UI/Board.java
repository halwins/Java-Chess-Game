package com.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;

import com.engine.BoardState;
import com.engine.GameController;
import com.engine.Level;
import com.pieces.Piece;
import com.pieces.Position;

public class Board extends JPanel {

    // =================================================================
    // MODERN LIGHT THEME COLORS
    // =================================================================
    private static final Color LIGHT_SQUARE = Color.decode("#FFFFFF"); // Pure white
    private static final Color DARK_SQUARE = Color.decode("#EBEBED");  // Very light gray
    private static final Color BORDER_COLOR = Color.decode("#CCCCCC"); // Light gray border

    // Highlights
    private static final Color CHECK_COLOR = new Color(220, 38, 38, 200);        // Soft red for check
    private static final Color SELECTED_COLOR = new Color(52, 131, 235, 80);      // Light blue for selection
    private static final Color LAST_MOVE_FROM_COLOR = new Color(134, 239, 172, 100); // Pastel green
    private static final Color LAST_MOVE_TO_COLOR = new Color(147, 197, 253, 100);   // Pastel blue
    private static final Color HINT_EMPTY_COLOR = new Color(0, 0, 0, 70);         // Semi-transparent black dot
    private static final Color HINT_CAPTURE_COLOR = new Color(220, 38, 38, 200);  // Red border for capture
    // =================================================================

    private final int frameWidth;
    private static final int PADDING = 50;
    private static final int BOARD_SIZE = BoardState.BOARD_SIZE;

    private BoardState board;
    private GameController controller;
    private boolean flipped = false; 

    // Drag state
    private Piece draggedPiece = null;
    private Point dragPoint = null;
    private Position dragStartPosition = null;

    public Board(int frameWidth, Level level) {
        this.frameWidth = frameWidth;
        this.board = new BoardState();
        this.controller = new GameController(board, this, level);

        setBackground(Color.WHITE); 

        int initialAvailable = Math.max(frameWidth - PADDING * 2, BOARD_SIZE);
        int initialSquare = Math.max(initialAvailable / BOARD_SIZE, 1);
        setPreferredSize(new Dimension(initialSquare * BOARD_SIZE, initialSquare * BOARD_SIZE));

        setupMouseListeners();
        
        // Đảm bảo nhạc tiếp tục phát nếu đã được bật
        MusicManager.getInstance().ensureMusicPlaying();
    }

    /** Initialize mouse listeners for drag and click */
    private void setupMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (controller.isGameOver()) return;

                Position pos = getPositionFromMouse(e.getX(), e.getY());
                if (pos == null) return;

                Piece clicked = board.getPieceAt(pos);

                if (clicked != null && clicked.isWhite() == controller.isWhiteTurn()) {
                    draggedPiece = clicked;
                    dragStartPosition = new Position(pos.col, pos.row);
                    dragPoint = e.getPoint();
                }

                controller.onSquareClicked(pos);
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (draggedPiece == null) return;

                Position dropPos = getPositionFromMouse(e.getX(), e.getY());
                if (dropPos != null) {
                    if (controller.getHints().contains(dropPos)) {
                        controller.onSquareClicked(dropPos);
                    } else if (!dropPos.equals(dragStartPosition)) {
                        controller.onSquareClicked(dropPos); 
                    }
                }

                draggedPiece = null;
                dragPoint = null;
                dragStartPosition = null;
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedPiece != null) {
                    dragPoint = e.getPoint();
                    repaint();
                }
            }
        });
    }

    /** Convert mouse coordinates to board Position */
    private Position getPositionFromMouse(int mouseX, int mouseY) {
        int squareSize = calculateSquareSize();
        int boardPixelSize = squareSize * BOARD_SIZE;

        int xOffset = Math.max(0, (getWidth() - boardPixelSize) / 2);
        int yOffset = Math.max(0, (getHeight() - boardPixelSize) / 2);

        int localX = mouseX - xOffset;
        int localY = mouseY - yOffset;

        if (localX < 0 || localY < 0 || localX >= boardPixelSize || localY >= boardPixelSize) return null;

        int col = localX / squareSize;
        int row = localY / squareSize;

        if (flipped) {
            col = BOARD_SIZE - 1 - col;
            row = BOARD_SIZE - 1 - row;
        }

        if (col >= 0 && row >= 0 && col < BOARD_SIZE && row < BOARD_SIZE) return new Position(col, row);
        return null;
    }

    private int calculateSquareSize() {
        int available = Math.min(getWidth(), getHeight());
        if (available <= 0) available = Math.max(frameWidth - PADDING * 2, BOARD_SIZE);
        return Math.max(available / BOARD_SIZE, 1);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        try {
            int squareSize = calculateSquareSize();
            int boardPixelSize = squareSize * BOARD_SIZE;

            int xOffset = Math.max(0, (getWidth() - boardPixelSize) / 2);
            int yOffset = Math.max(0, (getHeight() - boardPixelSize) / 2);

            // 1. Draw squares
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    int visualRow = flipped ? (BOARD_SIZE - 1 - row) : row;
                    int visualCol = flipped ? (BOARD_SIZE - 1 - col) : col;
                    g2d.setColor(((row + col) % 2 == 0) ? LIGHT_SQUARE : DARK_SQUARE);
                    g2d.fillRect(xOffset + visualCol * squareSize, yOffset + visualRow * squareSize, squareSize, squareSize);
                }
            }

            // 2. Draw board border
            g2d.setColor(BORDER_COLOR);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(xOffset, yOffset, boardPixelSize, boardPixelSize);

            // 3. Highlight last move
            var lastMove = controller.getLastMove();
            if (lastMove != null) {
                Position fromPos = lastMove.getFromPos();
                Position toPos = lastMove.getToPos();

                int fromVisualCol = flipped ? (BOARD_SIZE - 1 - fromPos.col) : fromPos.col;
                int fromVisualRow = flipped ? (BOARD_SIZE - 1 - fromPos.row) : fromPos.row;
                int toVisualCol = flipped ? (BOARD_SIZE - 1 - toPos.col) : toPos.col;
                int toVisualRow = flipped ? (BOARD_SIZE - 1 - toPos.row) : toPos.row;

                g2d.setColor(LAST_MOVE_FROM_COLOR);
                g2d.fillRect(xOffset + fromVisualCol * squareSize, yOffset + fromVisualRow * squareSize, squareSize, squareSize);

                g2d.setColor(LAST_MOVE_TO_COLOR);
                g2d.fillRect(xOffset + toVisualCol * squareSize, yOffset + toVisualRow * squareSize, squareSize, squareSize);
            }

            // 4. Highlight king in check
            Position kingInCheckPos = controller.getKingInCheckPosition();
            if (kingInCheckPos != null) {
                int visualCol = flipped ? (BOARD_SIZE - 1 - kingInCheckPos.col) : kingInCheckPos.col;
                int visualRow = flipped ? (BOARD_SIZE - 1 - kingInCheckPos.row) : kingInCheckPos.row;

                g2d.setColor(CHECK_COLOR);
                int x = xOffset + visualCol * squareSize;
                int y = yOffset + visualRow * squareSize;
                g2d.fillRect(x, y, squareSize, squareSize);

                g2d.setColor(CHECK_COLOR.darker());
                g2d.setStroke(new BasicStroke(4));
                g2d.drawRect(x, y, squareSize, squareSize);
            }

            // 5. Highlight selected piece if not dragging
            Piece selected = controller.getSelectedPiece();
            if (selected != null && draggedPiece == null) {
                Position selectedPos = selected.getPosition();
                int visualCol = flipped ? (BOARD_SIZE - 1 - selectedPos.col) : selectedPos.col;
                int visualRow = flipped ? (BOARD_SIZE - 1 - selectedPos.row) : selectedPos.row;

                g2d.setColor(SELECTED_COLOR);
                g2d.fillRect(xOffset + visualCol * squareSize, yOffset + visualRow * squareSize, squareSize, squareSize);
            }

            // 6. Draw hints for valid moves
            if (selected != null) {
                g2d.setStroke(new BasicStroke(1));
                for (Position move : controller.getHints()) {
                    int visualCol = flipped ? (BOARD_SIZE - 1 - move.col) : move.col;
                    int visualRow = flipped ? (BOARD_SIZE - 1 - move.row) : move.row;
                    int x = xOffset + visualCol * squareSize;
                    int y = yOffset + visualRow * squareSize;

                    Piece targetPiece = board.getPieceAt(move);
                    if (targetPiece != null && targetPiece.isWhite() != selected.isWhite()) {
                        g2d.setColor(HINT_CAPTURE_COLOR);
                        g2d.setStroke(new BasicStroke(4));
                        int border = 4;
                        g2d.drawOval(x + border, y + border, squareSize - 2 * border, squareSize - 2 * border);
                    } else {
                        g2d.setColor(HINT_EMPTY_COLOR);
                        int dotSize = squareSize / 3;
                        int dotX = x + squareSize / 2 - dotSize / 2;
                        int dotY = y + squareSize / 2 - dotSize / 2;
                        g2d.fillOval(dotX, dotY, dotSize, dotSize);
                    }
                }
            }

            // 7. Draw pieces (except dragged)
            for (Piece p : board.getPieces()) {
                if (p == draggedPiece) continue;
                BufferedImage img = p.getSprite();
                if (img != null) {
                    int visualCol = flipped ? (BOARD_SIZE - 1 - p.getPosition().col) : p.getPosition().col;
                    int visualRow = flipped ? (BOARD_SIZE - 1 - p.getPosition().row) : p.getPosition().row;
                    int x = xOffset + visualCol * squareSize;
                    int y = yOffset + visualRow * squareSize;
                    g2d.drawImage(img, x, y, squareSize, squareSize, null);
                }
            }

            // 8. Draw dragged piece on top
            if (draggedPiece != null && dragPoint != null) {
                BufferedImage img = draggedPiece.getSprite();
                if (img != null) {
                    int increasedSize = (int) (squareSize * 1.1);
                    g2d.drawImage(img, dragPoint.x - increasedSize / 2, dragPoint.y - increasedSize / 2,
                            increasedSize, increasedSize, null);
                }
            }

        } finally {
            g2d.dispose();
        }
    }

    public GameController getController() {
        return controller;
    }

    /** Flip the board perspective */
    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
        repaint();
    }

    public boolean isFlipped() {
        return flipped;
    }
}
