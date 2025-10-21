package com.pieces;

import java.util.Vector;

import com.engine.BoardState;

public class Bishop extends Piece {
    public Bishop(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "Bishop";
        this.value = 3;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        // Bishop moves diagonally: the absolute difference between columns and rows must be equal
        int colDiff = Math.abs(newPosition.col - position.col);
        int rowDiff = Math.abs(newPosition.row - position.row);
        return colDiff == rowDiff;
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> possibleMoves = new Vector<>();

        // Diagonal directions
        addSlidingMoves(possibleMoves, board, 1, 1);
        addSlidingMoves(possibleMoves, board, 1, -1);
        addSlidingMoves(possibleMoves, board, -1, 1);
        addSlidingMoves(possibleMoves, board, -1, -1);

        return possibleMoves;
    }
    
}
