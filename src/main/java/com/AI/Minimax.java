package com.AI;

import java.util.Vector;

import com.engine.BoardState;
import com.engine.Move;
import com.logging.ChessLog;
import com.pieces.Piece;
import com.pieces.Position;

/**
 * Minimax AI cơ bản cho game cờ vua.
 * Tìm nước đi tối ưu dựa trên heuristic đơn giản (tổng giá trị quân).
 * 
 * Lưu ý:
 *  - Không tính alpha-beta pruning (có thể thêm sau)
 *  - Không xét các điều kiện đặc biệt như phong cấp hay en passant
 */
public class Minimax {

    private static final ChessLog logger = ChessLog.getLogger(Minimax.class);

    private final int MAX_DEPTH;

    public Minimax(int depth) {
        this.MAX_DEPTH = depth;
        logger.logInfof("AI initialized with depth = %d", depth);
    }

    /**
     * Tìm nước đi tốt nhất cho lượt hiện tại.
     */
    public Move findBestMove(BoardState board, boolean isWhiteTurn) {
        return findBestMove(board, MAX_DEPTH, isWhiteTurn);
    }

    /**
     * Tìm nước đi tốt nhất với độ sâu tùy chỉnh.
     */
    public Move findBestMove(BoardState board, int depth, boolean isWhiteTurn) {
        logger.logInfof("🔍 Finding best move for %s (depth %d)...", 
                        isWhiteTurn ? "White" : "Black", depth);

        int bestValue = isWhiteTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        Move bestMove = null;

        Vector<Move> possibleMoves = generateAllPossibleMoves(board, isWhiteTurn);

        for (Move move : possibleMoves) {
            // Tạm thời thực hiện nước đi
            Piece captured = simulateMove(board, move);

            int value = minimax(board, depth - 1, !isWhiteTurn);

            // Hoàn tác
            undoMove(board, move, captured);

            // Cập nhật giá trị tốt nhất
            if (isWhiteTurn && value > bestValue) {
                bestValue = value;
                bestMove = move;
            } else if (!isWhiteTurn && value < bestValue) {
                bestValue = value;
                bestMove = move;
            }
        }

        logger.logInfof("✅ Best move for %s: %s (value = %d)", 
                        isWhiteTurn ? "White" : "Black", 
                        bestMove != null ? bestMove.toString() : "None", 
                        bestValue);

        return bestMove;
    }

    /**
     * Hàm minimax cơ bản (đệ quy).
     */
    private int minimax(BoardState board, int depth, boolean isMaximizingPlayer) {
        if (depth == 0) {
            return evaluateBoard(board);
        }

        Vector<Move> possibleMoves = generateAllPossibleMoves(board, isMaximizingPlayer);
        if (possibleMoves.isEmpty()) {
            return evaluateBoard(board);
        }

        int bestValue = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (Move move : possibleMoves) {
            Piece captured = simulateMove(board, move);
            int value = minimax(board, depth - 1, !isMaximizingPlayer);
            undoMove(board, move, captured);

            if (isMaximizingPlayer) {
                bestValue = Math.max(bestValue, value);
            } else {
                bestValue = Math.min(bestValue, value);
            }
        }

        return bestValue;
    }

    /**
     * Đánh giá trạng thái bàn cờ: tổng giá trị quân trắng - tổng giá trị quân đen.
     */
    private int evaluateBoard(BoardState board) {
        return board.evaluateBoard();
    }

    /**
     * Sinh tất cả các nước đi hợp lệ cho màu tương ứng.
     */
    private Vector<Move> generateAllPossibleMoves(BoardState board, boolean isWhite) {
        Vector<Move> moves = new Vector<>();
        for (Piece piece : board.getPieces(isWhite)) {
            for (Position pos : piece.getPossibleMoves(board)) {
                // Only include moves that don't leave own king in check
                if (isMoveLegal(board, piece, pos, isWhite)) {
                    moves.add(new Move(piece, piece.getPosition(), pos));
                }
            }
        }
        return moves;
    }

    private boolean isMoveLegal(BoardState board, Piece piece, Position target, boolean isWhite) {
        Position origin = piece.getPosition();
        Piece captured = board.getPieceAt(target);

        board.removePiece(piece);
        if (captured != null) board.removePiece(captured);
        piece.setPosition(target);
        board.addPiece(piece);

        boolean legal = !board.isInCheck(isWhite);

        board.removePiece(piece);
        piece.setPosition(origin);
        board.addPiece(piece);
        if (captured != null) board.addPiece(captured);

        return legal;
    }

    /**
     * Thực hiện tạm thời nước đi (không ghi vào lịch sử game).
     */
    private Piece simulateMove(BoardState board, Move move) {
        Piece captured = board.getPieceAt(move.getTo());
        if (captured != null) board.removePiece(captured);

        board.removePiece(move.getPiece());
        move.getPiece().setPosition(move.getTo());
        board.addPiece(move.getPiece());

        return captured;
    }

    /**
     * Hoàn tác nước đi mô phỏng.
     */
    private void undoMove(BoardState board, Move move, Piece captured) {
        board.removePiece(move.getPiece());
        move.getPiece().setPosition(move.getFrom());
        board.addPiece(move.getPiece());

        if (captured != null) {
            board.addPiece(captured);
        }
    }
}