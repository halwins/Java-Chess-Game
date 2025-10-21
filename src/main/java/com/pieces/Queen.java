package com.pieces;

import java.util.Vector;

import com.engine.BoardState;

public class Queen extends Piece {
    public Queen(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "Queen";
        this.value = 9;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        // Queen moves like both Rook and Bishop
        int colDiff = Math.abs(newPosition.col - position.col);
        int rowDiff = Math.abs(newPosition.row - position.row);
        return (colDiff == rowDiff || newPosition.col == position.col || newPosition.row == position.row);
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> possibleMoves = new Vector<>();
        // Straight
        addSlidingMoves(possibleMoves, board, 1, 0);
        addSlidingMoves(possibleMoves, board, -1, 0);
        addSlidingMoves(possibleMoves, board, 0, 1);
        addSlidingMoves(possibleMoves, board, 0, -1);
        // Diagonals
        addSlidingMoves(possibleMoves, board, 1, 1);
        addSlidingMoves(possibleMoves, board, 1, -1);
        addSlidingMoves(possibleMoves, board, -1, 1);
        addSlidingMoves(possibleMoves, board, -1, -1);

        return possibleMoves;
    }
    
}
