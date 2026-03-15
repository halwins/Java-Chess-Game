package com.engine;

import com.ChessGame;
import com.AI.AlphaBetaPruning;
import com.AI.Minimax;
import com.UI.Board;
import com.pieces.*;
import com.logging.ChessLog;

import javax.swing.*;
import java.awt.*;
import java.util.Vector;
import java.util.Stack;

public class GameController {

    // ==================== Constants ====================
    private static final ChessLog logger = ChessLog.getLogger(GameController.class);

    // ==================== Game State ====================
    private final BoardState board;
    private final Board boardView;
    private boolean whiteTurn = true;
    private boolean gameOver = false;

    // ==================== AI Configuration ====================
    private final Minimax minimaxAI;
    private final AlphaBetaPruning alphaBetaAI;
    private final Level level;
    private boolean aiEnabled = true;
    private boolean aiPlaysWhite = false;
    private volatile boolean aiThinking = false;

    // ==================== Player Interaction ====================
    private Piece selectedPiece;
    private Vector<Position> hintPositions = new Vector<>();

    // ==================== Move Cache ====================
    private Vector<Position> cachedValidMoves;
    private Piece cachedPiece;

    // ==================== Move History ====================
    private final Stack<MoveRecord> moveHistory = new Stack<>();
    private MoveRecord lastMove = null; // Track last move for highlighting

    // ==================== Constructor ====================
    public GameController(BoardState board, Board boardView, Level level) {
        this.board = board;
        this.boardView = boardView;
        this.level = level;

        if (level == Level.EASY) {
            this.minimaxAI = new Minimax(level.getDepth());
            this.alphaBetaAI = null;
            logger.logInfo("GameController initialized with Minimax AI (Easy).");
        } else {
            this.minimaxAI = null;
            this.alphaBetaAI = new AlphaBetaPruning(level.getDepth());
            logger.logInfo("GameController initialized with Alpha-Beta AI.");
        }
    }

    // ==================== Inner Class: Move Record ====================
    public static class MoveRecord {
        final Piece movedPiece;
        final Position fromPos;
        final Position toPos;
        final Piece capturedPiece;
        final boolean wasWhiteTurn;
        final boolean wasPieceFirstMove;  // Store hasMoved status before move

        Piece secondaryPiece;  // For castling rook
        Position secondaryFrom;
        Position secondaryTo;
        boolean wasSecondaryFirstMove;  // Store rook hasMoved status
        boolean enPassant;  // For en passant capture

        MoveRecord(Piece movedPiece, Position fromPos, Position toPos,
                   Piece capturedPiece, boolean wasWhiteTurn) {
            this.movedPiece = movedPiece;
            this.fromPos = new Position(fromPos.col, fromPos.row);
            this.toPos = new Position(toPos.col, toPos.row);
            this.capturedPiece = capturedPiece;
            this.wasWhiteTurn = wasWhiteTurn;
            this.wasPieceFirstMove = !movedPiece.getHasMoved();
        }

        void setCastling(Piece rook, Position rookFrom, Position rookTo) {
            this.secondaryPiece = rook;
            this.secondaryFrom = new Position(rookFrom.col, rookFrom.row);
            this.secondaryTo = new Position(rookTo.col, rookTo.row);
            this.wasSecondaryFirstMove = !rook.getHasMoved();
        }

        // Public getters for highlighting
        public Position getFromPos() {
            return fromPos;
        }

        public Position getToPos() {
            return toPos;
        }
    }

    // ==================== Getters ====================
    public Vector<Position> getHints() {
        return hintPositions;
    }

    public Piece getSelectedPiece() {
        return selectedPiece;
    }

    public boolean isWhiteTurn() {
        return whiteTurn;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean canUndo() {
        return !moveHistory.isEmpty();
    }

    public MoveRecord getLastMove() {
        return lastMove;
    }

    // ==================== AI Configuration Methods ====================
    
    /**
     * Enable or disable AI and configure which side AI plays
     * @param enabled true to enable AI, false to disable
     * @param aiPlaysWhite true if AI plays white, false if AI plays black
     */
    public void enableAI(boolean enabled, boolean aiPlaysWhite) {
        this.aiEnabled = enabled;
        this.aiPlaysWhite = aiPlaysWhite;
        logger.logInfof("AI %s. AI plays: %s", enabled ? "enabled" : "disabled", 
                       aiPlaysWhite ? "White" : "Black");
        
        // If enabling AI and it's AI's turn, trigger AI move
        if (enabled && whiteTurn == aiPlaysWhite) {
            maybeTriggerAI();
        }
    }

    // ==================== Game State Checks ====================
    
    /**
     * Returns the position of the king that is currently in check
     */
    public Position getKingInCheckPosition() {
        if (board.isInCheck(whiteTurn)) {
            return findKingPosition(whiteTurn);
        }
        
        if (gameOver && board.isInCheck(!whiteTurn)) {
            return findKingPosition(!whiteTurn);
        }
        
        return null;
    }

    private Position findKingPosition(boolean isWhite) {
        for (Piece piece : board.getPieces(isWhite)) {
            if (piece instanceof King) {
                return piece.getPosition();
            }
        }
        return null;
    }

    /**
     * Check if the given side is in checkmate
     */
    public boolean isCheckmate(boolean isWhite) {
        return board.isInCheck(isWhite) && !hasAnyValidMove(isWhite);
    }

    /**
     * Check if the given side is in stalemate
     */
    public boolean isStalemate(boolean isWhite) {
        return !board.isInCheck(isWhite) && !hasAnyValidMove(isWhite);
    }

    /**
     * Check if the given side has any valid moves
     */
    private boolean hasAnyValidMove(boolean isWhite) {
        for (Piece piece : board.getPieces(isWhite)) {
            for (Position move : piece.getPossibleMoves(board)) {
                if (isMoveSafe(piece, move)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if a move is safe (doesn't leave king in check)
     */
    private boolean isMoveSafe(Piece piece, Position target) {
        Position origin = piece.getPosition();
        Piece captured = board.getPieceAt(target);
        boolean isWhite = piece.isWhite();

        // En passant: the captured pawn is beside us, not at the target
        Piece enPassantCaptured = null;
        if (piece instanceof Pawn && captured == null && origin.col != target.col) {
            Position epPawnPos = new Position(target.col, origin.row);
            Piece epPawn = board.getPieceAt(epPawnPos);
            if (epPawn instanceof Pawn && epPawn.isWhite() != piece.isWhite()) {
                enPassantCaptured = epPawn;
            }
        }

        board.removePiece(piece);
        if (captured != null) board.removePiece(captured);
        if (enPassantCaptured != null) board.removePiece(enPassantCaptured);
        piece.setPosition(target);
        board.addPiece(piece);

        boolean safe = !board.isInCheck(isWhite);

        board.removePiece(piece);
        piece.setPosition(origin);
        board.addPiece(piece);
        if (captured != null) board.addPiece(captured);
        if (enPassantCaptured != null) board.addPiece(enPassantCaptured);

        return safe;
    }

    // ==================== Move Validation Cache ====================
    
    private Vector<Position> getValidMoves(Piece piece) {
        if (piece == cachedPiece && cachedValidMoves != null) {
            return cachedValidMoves;
        }

        Vector<Position> validMoves = new Vector<>();
        for (Position move : piece.getPossibleMoves(board)) {
            if (isMoveSafe(piece, move)) {
                validMoves.add(move);
            }
        }

        cachedPiece = piece;
        cachedValidMoves = validMoves;
        return validMoves;
    }

    private void clearCache() {
        cachedPiece = null;
        cachedValidMoves = null;
    }

    // ==================== Player Input ====================
    
    public void onSquareClicked(Position pos) {
        if (gameOver) return;

        if (aiEnabled && (aiThinking || whiteTurn == aiPlaysWhite)) {
            logger.logWarning("Cannot move: " + (aiThinking ? "AI is thinking" : "AI's turn"));
            return;
        }

        Piece clickedPiece = board.getPieceAt(pos);

        if (selectedPiece != null && hintPositions.contains(pos)) {
            movePiece(selectedPiece, pos, clickedPiece);
            maybeTriggerAI();
            return;
        }

        if (clickedPiece != null && clickedPiece.isWhite() == whiteTurn) {
            selectedPiece = clickedPiece;
            hintPositions = getValidMoves(clickedPiece);
            logger.logInfof("Selected %s at %s", clickedPiece.getName(), pos);
            return;
        }

        selectedPiece = null;
        hintPositions.clear();
    }

    // ==================== Move Execution ====================
    
    private void movePiece(Piece piece, Position dest, Piece capturedPiece) {
        Position from = piece.getPosition();

        // En passant: pawn moves diagonally to empty square
        boolean isEnPassant = false;
        Piece enPassantCaptured = null;
        if (piece instanceof Pawn && capturedPiece == null
                && from.col != dest.col) {
            // Diagonal move to empty square means en passant
            Position capturedPawnPos = new Position(dest.col, from.row);
            enPassantCaptured = board.getPieceAt(capturedPawnPos);
            if (enPassantCaptured instanceof Pawn
                    && enPassantCaptured.isWhite() != piece.isWhite()) {
                isEnPassant = true;
                capturedPiece = enPassantCaptured;
            }
        }

        MoveRecord record = new MoveRecord(piece, from, dest, capturedPiece, whiteTurn);
        record.enPassant = isEnPassant;

        if (capturedPiece != null && capturedPiece.isWhite() != piece.isWhite()) {
            board.removePiece(capturedPiece);
            logger.logInfof("%s captured %s at %s%s", piece.getName(),
                    capturedPiece.getName(), dest,
                    isEnPassant ? " (en passant)" : "");
        }

        if (piece instanceof King && !piece.getHasMoved()) {
            int colDiff = dest.col - from.col;
            if (Math.abs(colDiff) == 2 && dest.row == from.row) {
                handleCastling((King) piece, record, colDiff);
            } else {
                performMove(piece, dest);
            }
        } else {
            performMove(piece, dest);
        }

        // Set en passant target when pawn moves two squares
        if (piece instanceof Pawn && Math.abs(dest.row - from.row) == 2) {
            int epRow = (from.row + dest.row) / 2;
            board.setEnPassantTarget(new Position(dest.col, epRow));
        } else {
            board.setEnPassantTarget(null);
        }

        if (piece instanceof Pawn) {
            checkPawnPromotion((Pawn) piece, dest);
        }

        moveHistory.push(record);
        lastMove = record;
        clearCache();
        selectedPiece = null;
        hintPositions.clear();
        whiteTurn = !whiteTurn;

        logger.logInfof("Moved %s from %s to %s", piece.getName(), from, dest);
        
        evaluateGameState();
    }

    private void handleCastling(King king, MoveRecord record, int colDiff) {
        int row = king.getPosition().row;
        int kingDestCol = record.toPos.col;
        int rookDestCol = kingDestCol + (colDiff > 0 ? -1 : 1);
        int rookSourceCol = (colDiff > 0) ? BoardState.BOARD_SIZE - 1 : 0;
        Piece rook = board.getPieceAt(new Position(rookSourceCol, row));

        if (!(rook instanceof Rook && rook.isWhite() == king.isWhite())) {
            int dir = colDiff > 0 ? 1 : -1;
            rook = null;
            for (int c = king.getPosition().col + dir; c >= 0 && c < BoardState.BOARD_SIZE; c += dir) {
                Piece p = board.getPieceAt(new Position(c, row));
                if (p instanceof Rook && p.isWhite() == king.isWhite()) {
                    rook = p;
                    break;
                }
            }
            if (rook == null) {
                logger.logWarningf("Castling failed: no rook found at corner or scanning from king (row=%d)", row);
            }
        }

        logger.logInfof("Attempt castling: King %s from %s to %d,%d (colDiff=%d)", king.getName(), king.getPosition(), kingDestCol, row, colDiff);

        performMove(king, new Position(kingDestCol, row));
        king.setHasMoved(true);

        if (rook != null) {
            Position rookFrom = new Position(rook.getPosition().col, rook.getPosition().row);
            Position rookTo = new Position(rookDestCol, row);
            record.setCastling(rook, rookFrom, rookTo);
            performMove(rook, rookTo);
            rook.setHasMoved(true);
            logger.logInfof("Castling performed: King to %d,%d and Rook from %d,%d to %d,%d", kingDestCol, row, rookFrom.col, rookFrom.row, rookTo.col, rookTo.row);
        }
    }

    private void performMove(Piece piece, Position dest) {
        board.removePiece(piece);
        piece.setPosition(dest);
        board.addPiece(piece);
    }
    
    // ==================== Pawn Promotion ====================
    
    private void checkPawnPromotion(Pawn pawn, Position dest) {
        boolean shouldPromote = (pawn.isWhite() && dest.row == 0) || (!pawn.isWhite() && dest.row == BoardState.BOARD_SIZE - 1);
        
        if (shouldPromote) {
            logger.logInfof("Pawn promotion at %s", dest);
            showPromotionDialog(pawn, dest);
        }
    }
    
    private void showPromotionDialog(Pawn pawn, Position position) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog();
            dialog.setTitle("Pawn Promotion");
            dialog.setModal(true);
            dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            dialog.setUndecorated(true);
            
            JPanel mainPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gradient = new GradientPaint(0, 0, Color.decode("#F8F9FA"), 0, getHeight(), Color.WHITE);
                    g2.setPaint(gradient);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setColor(Color.decode("#E2E8F0"));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                    g2.dispose();
                }
            };
            mainPanel.setOpaque(false);
            mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
            
            JLabel titleLabel = new JLabel("Choose Promotion Piece");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            titleLabel.setForeground(Color.decode("#1E293B"));
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(titleLabel);
            mainPanel.add(Box.createVerticalStrut(10));
            
            JLabel subtitleLabel = new JLabel("Pawn has reached the final rank!");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            subtitleLabel.setForeground(Color.decode("#64748B"));
            subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(subtitleLabel);
            mainPanel.add(Box.createVerticalStrut(25));
            
            JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 12, 12));
            buttonsPanel.setOpaque(false);
            buttonsPanel.setMaximumSize(new Dimension(420, 220));
            
            JButton queenBtn = createPromotionButton("♕", "Queen", pawn.isWhite());
            JButton rookBtn = createPromotionButton("♖", "Rook", pawn.isWhite());
            JButton bishopBtn = createPromotionButton("♗", "Bishop", pawn.isWhite());
            JButton knightBtn = createPromotionButton("♘", "Knight", pawn.isWhite());
            
            queenBtn.addActionListener(e -> { promotePawn(pawn, position, "Queen"); dialog.dispose(); });
            rookBtn.addActionListener(e -> { promotePawn(pawn, position, "Rook"); dialog.dispose(); });
            bishopBtn.addActionListener(e -> { promotePawn(pawn, position, "Bishop"); dialog.dispose(); });
            knightBtn.addActionListener(e -> { promotePawn(pawn, position, "Knight"); dialog.dispose(); });
            
            buttonsPanel.add(queenBtn);
            buttonsPanel.add(rookBtn);
            buttonsPanel.add(bishopBtn);
            buttonsPanel.add(knightBtn);
            mainPanel.add(buttonsPanel);
            
            dialog.add(mainPanel);
            dialog.pack();
            dialog.setLocationRelativeTo(boardView);
            dialog.setVisible(true);
        });
    }

    private JButton createPromotionButton(String symbol, String name, boolean isWhite) {
        JButton btn = new JButton() {
            private boolean isHovered = false;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (isHovered) {
                    for (int i = 3; i > 0; i--) {
                        g2.setColor(new Color(0, 0, 0, 20 - i * 5));
                        g2.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 12 + i, 12 + i);
                    }
                }
                
                GradientPaint gradient = new GradientPaint(0, 0, getBackground(), 0, getHeight(), getBackground().darker());
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                if (isHovered) {
                    g2.setColor(Color.decode("#2563EB"));
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                }
                
                g2.dispose();
                super.paintComponent(g);
            }
            
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) { isHovered = true; repaint(); }
                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) { isHovered = false; repaint(); }
                });
            }
        };
        
        btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));
        btn.setBackground(Color.decode("#FFFFFF"));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 100));
        
        JLabel symbolLabel = new JLabel(symbol);
        symbolLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 44));
        symbolLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        symbolLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        symbolLabel.setForeground(isWhite ? Color.decode("#374151") : Color.decode("#111827"));
        
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(Color.decode("#475569"));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        btn.add(symbolLabel);
        btn.add(nameLabel);
        
        final Color originalBg = btn.getBackground();
        final Color hoverBg = Color.decode("#EFF6FF");
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hoverBg);
                nameLabel.setForeground(Color.decode("#2563EB"));
                symbolLabel.setForeground(Color.decode("#2563EB"));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(originalBg);
                nameLabel.setForeground(Color.decode("#475569"));
                symbolLabel.setForeground(isWhite ? Color.decode("#374151") : Color.decode("#111827"));
            }
        });
        
        return btn;
    }

    private void promotePawn(Pawn pawn, Position position, String pieceType) {
        board.removePiece(pawn);
        
        Piece newPiece = null;
        switch (pieceType) {
            case "Queen": newPiece = new Queen(pawn.isWhite(), position); break;
            case "Rook": newPiece = new Rook(pawn.isWhite(), position); break;
            case "Bishop": newPiece = new Bishop(pawn.isWhite(), position); break;
            case "Knight": newPiece = new Knight(pawn.isWhite(), position); break;
        }
        
        if (newPiece != null) {
            board.addPiece(newPiece);
            if (boardView != null) boardView.repaint();
            logger.logInfof("Pawn promoted to %s at %s", pieceType, position);
        }
    }

    private void evaluateGameState() {
        boolean whiteHasKing = false;
        boolean blackHasKing = false;
        for (Piece p : board.getPieces()) {
            if (p instanceof King) {
                if (p.isWhite()) whiteHasKing = true;
                else blackHasKing = true;
            }
        }

        if (!whiteHasKing) {
            gameOver = true;
            logger.logInfo("Checkmate! Black wins! (White king captured)");
            showGameOverDialog("Victory!", "Black wins!", "White king was captured!");
            return;
        }
        if (!blackHasKing) {
            gameOver = true;
            logger.logInfo("Checkmate! White wins! (Black king captured)");
            showGameOverDialog("Victory!", "White wins!", "Black king was captured!");
            return;
        }

        if (board.isInCheck(whiteTurn)) {
            if (isCheckmate(whiteTurn)) {
                gameOver = true;
                String winnerText = whiteTurn ? "Black wins!" : "White wins!";
                showGameOverDialog("Checkmate!", winnerText, "King cannot escape check!");
            } else {
                logger.logWarningf("%s is in check!", whiteTurn ? "White" : "Black");
            }
        } else {
            if (isStalemate(whiteTurn)) {
                gameOver = true;
                showGameOverDialog("Draw!", "Game drawn!", "No valid moves left!");
            }
        }
    }

    // ==================== Undo Functionality ====================
    
    public void undoLastMove() {
        if (moveHistory.isEmpty()) return;

        MoveRecord move = moveHistory.pop();

        if (move.secondaryPiece != null && move.secondaryFrom != null) {
            performMove(move.secondaryPiece, move.secondaryFrom);
            move.secondaryPiece.setHasMoved(!move.wasSecondaryFirstMove);
        }

        performMove(move.movedPiece, move.fromPos);
        move.movedPiece.setHasMoved(!move.wasPieceFirstMove);

        if (move.capturedPiece != null) {
            if (move.enPassant) {
                // En passant: restore captured pawn to its original position (same row as moving pawn's origin)
                move.capturedPiece.setPosition(new Position(move.toPos.col, move.fromPos.row));
            }
            board.addPiece(move.capturedPiece);
        }

        whiteTurn = move.wasWhiteTurn;
        gameOver = false;
        selectedPiece = null;
        hintPositions.clear();
        clearCache();

        lastMove = moveHistory.isEmpty() ? null : moveHistory.peek();

        logger.logInfof("Undo: %s from %s to %s", move.movedPiece.getName(), move.toPos, move.fromPos);
    }

    public void resetGame() {
        selectedPiece = null;
        hintPositions.clear();
        clearCache();
        whiteTurn = true;
        gameOver = false;
        moveHistory.clear();
        lastMove = null;
        board.initialize();

        logger.logInfo("Game reset.");

        if (aiEnabled && aiPlaysWhite) maybeTriggerAI();
    }

    // ==================== AI Management ====================
    
    private void maybeTriggerAI() {
        if (!aiEnabled || gameOver || aiThinking) return;
        if (whiteTurn != aiPlaysWhite) return;

        aiThinking = true;
        logger.logInfo("AI thinking...");
        new Thread(this::performAIMove, "AI-Thread").start();
    }

    private void performAIMove() {
        try {
            BoardState clonedBoard = board.clone();
            Move bestMove = findBestAIMove(clonedBoard);

            if (bestMove == null) {
                logger.logWarning("AI found no valid move.");
                aiThinking = false;
                return;
            }

            executeAIMoveOnUI(bestMove);
            
        } catch (Exception ex) {
            logger.logErrorf("AI error: %s", ex.getMessage());
            ex.printStackTrace();
        } finally {
            aiThinking = false;
        }
    }

    private Move findBestAIMove(BoardState clonedBoard) {
        if (minimaxAI != null) return minimaxAI.findBestMove(clonedBoard, level.getDepth(), aiPlaysWhite);
        if (alphaBetaAI != null) return alphaBetaAI.findBestMove(clonedBoard, level.getDepth(), aiPlaysWhite);
        return null;
    }

    private void executeAIMoveOnUI(Move move) {
        SwingUtilities.invokeLater(() -> {
            try {
                Piece mover = board.getPieceAt(move.getFrom());
                Piece target = board.getPieceAt(move.getTo());
                
                if (mover == null) {
                    logger.logWarningf("AI expected piece at %s but none found", move.getFrom());
                    return;
                }
                
                movePiece(mover, move.getTo(), target);
                if (boardView != null) boardView.repaint();
            } finally {
                aiThinking = false;
            }
        });
    }

    public String getGameStatus() {
        if (gameOver) {
            if (isCheckmate(!whiteTurn)) return "Checkmate! " + (whiteTurn ? "White" : "Black") + " wins!";
            if (isStalemate(!whiteTurn)) return "Stalemate! Draw!";
        }

        String currentPlayer = whiteTurn ? "White" : "Black";
        if (board.isInCheck(whiteTurn)) return currentPlayer + " is in check!";
        return currentPlayer + "'s turn";
    }

    private void showGameOverDialog(String title, String message, String details) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog();
            dialog.setTitle(title);
            dialog.setModal(true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setUndecorated(true);

            JPanel mainPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gradient = new GradientPaint(0, 0, Color.decode("#F8F9FA"), 0, getHeight(), Color.WHITE);
                    g2.setPaint(gradient);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setColor(Color.decode("#E2E8F0"));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                    g2.dispose();
                }
            };
            mainPanel.setOpaque(false);
            mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

            String icon = message.contains("Draw") ? "🤝" : "🏆";
            JLabel iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
            iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(iconLabel);
            mainPanel.add(Box.createVerticalStrut(20));

            JLabel titleLabel = new JLabel(message);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
            titleLabel.setForeground(Color.decode("#1E293B"));
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(titleLabel);
            mainPanel.add(Box.createVerticalStrut(10));

            JLabel detailsLabel = new JLabel(details);
            detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            detailsLabel.setForeground(Color.decode("#64748B"));
            detailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(detailsLabel);
            mainPanel.add(Box.createVerticalStrut(35));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
            buttonPanel.setOpaque(false);

            JButton playAgainBtn = createDialogButton("🔄 Play Again", Color.decode("#2563EB"), Color.WHITE);
            playAgainBtn.addActionListener(e -> { dialog.dispose(); resetGame(); if (boardView != null) boardView.repaint(); });

            JButton exitBtn = createDialogButton("❌ Exit", Color.decode("#EF4444"), Color.WHITE);
            exitBtn.addActionListener(e -> { 
                // return to main menu
                dialog.dispose();
                JFrame gameFrame = (JFrame) SwingUtilities.getWindowAncestor(boardView);
                if (gameFrame != null) {
                    gameFrame.dispose();
                }
                ChessGame.showMainMenu(gameFrame);
             });

            buttonPanel.add(playAgainBtn);
            buttonPanel.add(exitBtn);
            mainPanel.add(buttonPanel);

            dialog.add(mainPanel);
            dialog.pack();
            dialog.setLocationRelativeTo(boardView);
            dialog.setVisible(true);
        });
    }

    private JButton createDialogButton(String text, Color bgColor, Color fgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(0, 0, getBackground(), 0, getHeight(), getBackground().darker());
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(bgColor);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        btn.setPreferredSize(new Dimension(160, 48));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = bgColor;
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(bgColor.darker()); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(originalColor); }
        });

        return btn;
    }
}
