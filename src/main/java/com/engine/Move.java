package com.engine;

import com.pieces.Piece;
import com.pieces.Position;

/**
 * Đại diện cho một nước đi trong game cờ vua.
 * Class này được dùng chung cho cả Minimax và AlphaBetaPruning.
 */
public class Move {
    private final Piece piece;
    private final Position from;
    private final Position to;

    public Move(Piece piece, Position from, Position to) {
        this.piece = piece;
        this.from = new Position(from.col, from.row);
        this.to = new Position(to.col, to.row);
    }

    public Piece getPiece() {
        return piece;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    @Override
    public String toString() {
        return piece.getName() + " from " + from + " to " + to;
    }
}