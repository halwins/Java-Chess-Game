package com.pieces;

import java.util.Vector;

import com.engine.BoardState;

public class Knight extends Piece {
    public Knight(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "Knight";
        this.value = 3;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        // Knight moves in an "L" shape: 2 squares in one direction and 1 square
        // perpendicular
        int colDiff = Math.abs(newPosition.col - position.col);
        int rowDiff = Math.abs(newPosition.row - position.row);
        return ((colDiff == 2 && rowDiff == 1) || (colDiff == 1 && rowDiff == 2));
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> possibleMoves = new Vector<>();

        // All possible "L" shape moves for a knight
        int[][] moveOffsets = {
                { 2, 1 }, { 2, -1 }, { -2, 1 }, { -2, -1 },
                { 1, 2 }, { 1, -2 }, { -1, 2 }, { -1, -2 }
        };

        for (int[] offset : moveOffsets) {
            Position newPos = new Position(position.col + offset[0], position.row + offset[1]);
            if (!isOnBoard(newPos)) continue;
            Piece occ = board.getPieceAt(newPos);
            if (occ != null && occ.isWhite == this.isWhite) continue;
            if (isValidMove(newPos, board)) {
                possibleMoves.add(newPos);
            }
        }

        return possibleMoves;
    }
}
