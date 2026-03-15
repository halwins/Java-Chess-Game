package com.AI;

import java.util.Vector;

import com.engine.BoardState;
import com.engine.Move;
import com.logging.ChessLog;
import com.pieces.Piece;
import com.pieces.Position;

/**
 * AI với thuật toán Alpha-Beta Pruning cho game cờ vua.
 * Cải thiện hiệu suất so với Minimax thuần túy bằng cách loại bỏ các nhánh không cần thiết.
 * 
 * Alpha-Beta Pruning giảm số lượng nút cần đánh giá trong cây tìm kiếm,
 * có thể tăng độ sâu tìm kiếm hiệu quả lên gấp đôi so với Minimax thông thường.
 */
public class AlphaBetaPruning {

    private static final ChessLog logger = ChessLog.getLogger(AlphaBetaPruning.class);

    private final int MAX_DEPTH;
    private long nodesEvaluated = 0;

    public AlphaBetaPruning(int depth) {
        this.MAX_DEPTH = depth;
        logger.logInfof("Alpha-Beta AI initialized with depth = %d", depth);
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

        nodesEvaluated = 0;
        Move bestMove = null;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int bestValue = isWhiteTurn ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        Vector<Move> possibleMoves = generateAllPossibleMoves(board, isWhiteTurn);
        
        // Sắp xếp nước đi để tăng hiệu quả pruning
        orderMoves(board, possibleMoves, isWhiteTurn);

        for (Move move : possibleMoves) {
            Piece captured = simulateMove(board, move);
            
            int value = alphaBeta(board, depth - 1, alpha, beta, !isWhiteTurn);
            
            undoMove(board, move, captured);

            // Cập nhật best move và alpha/beta
            if (isWhiteTurn) {
                if (value > bestValue) {
                    bestValue = value;
                    bestMove = move;
                }
                alpha = Math.max(alpha, bestValue);
            } else {
                if (value < bestValue) {
                    bestValue = value;
                    bestMove = move;
                }
                beta = Math.min(beta, bestValue);
            }
        }

        logger.logInfof("✅ Best move for %s: %s (value = %d, nodes = %d)", 
                        isWhiteTurn ? "White" : "Black", 
                        bestMove != null ? bestMove.toString() : "None", 
                        bestValue, nodesEvaluated);

        return bestMove;
    }

    /**
     * Hàm Alpha-Beta Pruning đệ quy.
     * 
     * @param alpha - Giá trị tốt nhất mà maximizer có thể đạt được
     * @param beta - Giá trị tốt nhất mà minimizer có thể đạt được
     * @return Giá trị đánh giá của nước đi
     */
    private int alphaBeta(BoardState board, int depth, int alpha, int beta, 
                         boolean isMaximizingPlayer) {
        nodesEvaluated++;

        // Điều kiện dừng
        if (depth == 0) {
            return evaluateBoard(board);
        }

        Vector<Move> possibleMoves = generateAllPossibleMoves(board, isMaximizingPlayer);
        
        // Không còn nước đi hợp lệ
        if (possibleMoves.isEmpty()) {
            return evaluateBoard(board);
        }

        // Sắp xếp nước đi để tăng hiệu quả pruning
        orderMoves(board, possibleMoves, isMaximizingPlayer);

        if (isMaximizingPlayer) {
            // Maximizing player (White)
            int maxEval = Integer.MIN_VALUE;
            
            for (Move move : possibleMoves) {
                Piece captured = simulateMove(board, move);
                int eval = alphaBeta(board, depth - 1, alpha, beta, false);
                undoMove(board, move, captured);
                
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                
                // Beta cutoff - cắt tỉa
                if (beta <= alpha) {
                    break; // Pruning
                }
            }
            return maxEval;
            
        } else {
            // Minimizing player (Black)
            int minEval = Integer.MAX_VALUE;
            
            for (Move move : possibleMoves) {
                Piece captured = simulateMove(board, move);
                int eval = alphaBeta(board, depth - 1, alpha, beta, true);
                undoMove(board, move, captured);
                
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                
                // Alpha cutoff - cắt tỉa
                if (beta <= alpha) {
                    break; // Pruning
                }
            }
            return minEval;
        }
    }

    /**
     * Đánh giá trạng thái bàn cờ.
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
     * Sắp xếp nước đi để tăng hiệu quả pruning.
     * Ưu tiên các nước đi bắt quân hoặc có vẻ mạnh hơn.
     */
    private void orderMoves(BoardState board, Vector<Move> moves, boolean isWhite) {
        moves.sort((m1, m2) -> {
            // Ưu tiên nước đi bắt quân
            Piece captured1 = board.getPieceAt(m1.getTo());
            Piece captured2 = board.getPieceAt(m2.getTo());

            int score1 = (captured1 != null) ? captured1.getValue() : 0;
            int score2 = (captured2 != null) ? captured2.getValue() : 0;
            
            // Sắp xếp giảm dần (nước đi bắt quân giá trị cao lên trước)
            return Integer.compare(score2, score1);
        });
    }

    /**
     * Thực hiện tạm thời nước đi.
     */
    private Piece simulateMove(BoardState board, Move move) {
        Piece captured = board.getPieceAt(move.getTo());
        if (captured != null) {
            board.removePiece(captured);
        }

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

    /**
     * Lấy số lượng nodes đã đánh giá trong lần tìm kiếm gần nhất.
     */
    public long getNodesEvaluated() {
        return nodesEvaluated;
    }
}