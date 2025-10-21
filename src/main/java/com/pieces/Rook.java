package com.pieces;

import java.util.Vector;

import com.engine.BoardState;

public class Rook extends Piece {

    public Rook(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "Rook";
        this.value = 5;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        return (newPosition.col == position.col || newPosition.row == position.row);
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> possibleMoves = new Vector<>();

        // Add sliding in four straight directions (right, left, down, up)
        addSlidingMoves(possibleMoves, board, 1, 0);
        addSlidingMoves(possibleMoves, board, -1, 0);
        addSlidingMoves(possibleMoves, board, 0, 1);
        addSlidingMoves(possibleMoves, board, 0, -1);

        return possibleMoves;
    }

    @Override
    public void moveTo(Position newPosition, BoardState board) {
        // Default behavior
        super.moveTo(newPosition, board);
    }
}
