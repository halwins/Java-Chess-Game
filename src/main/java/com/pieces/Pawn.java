package com.pieces;

import java.util.Vector;

import com.engine.BoardState;


public class Pawn extends Piece {
    public Pawn(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "Pawn";
        this.value = 1;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        // Pawns move forward one square; can move two squares from starting position
        int direction = isWhite ? -1 : 1; // White moves up, Black moves down
        int startRow = isWhite ? 6 : 1;

        if (newPosition.col == position.col) {
            if (newPosition.row == position.row + direction) {
                return true; // Move one square forward
            }
            if (position.row == startRow && newPosition.row == position.row + 2 * direction) {
                return true; // Move two squares forward from starting position
            }
        }
        return false;
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> possibleMoves = new Vector<>();

        int direction = isWhite ? -1 : 1; // White moves up, Black moves down

        // One square forward (must be empty)
        Position oneStep = new Position(position.col, position.row + direction);
        if (isOnBoard(oneStep) && board.getPieceAt(oneStep) == null) {
            possibleMoves.add(oneStep);
        }

        // Two squares forward from starting position (both squares must be empty)
        int startRow = isWhite ? 6 : 1;
        if (position.row == startRow) {
            Position between = new Position(position.col, position.row + direction);
            Position twoStep = new Position(position.col, position.row + 2 * direction);
            if (isOnBoard(twoStep) && board.getPieceAt(twoStep) == null
                    && board.getPieceAt(between) == null) {
                possibleMoves.add(twoStep);
            }
        }

        // Captures: diagonally forward one if occupied by enemy
        Position diagLeft = new Position(position.col - 1, position.row + direction);
        Position diagRight = new Position(position.col + 1, position.row + direction);

        if (isOnBoard(diagLeft)) {
            Piece occ = board.getPieceAt(diagLeft);
            if (occ != null && occ.isWhite != this.isWhite) {
                possibleMoves.add(diagLeft);
            }
        }

        if (isOnBoard(diagRight)) {
            Piece occ = board.getPieceAt(diagRight);
            if (occ != null && occ.isWhite != this.isWhite) {
                possibleMoves.add(diagRight);
            }
        }

        // En passant
        Position enPassantTarget = board.getEnPassantTarget();
        if (enPassantTarget != null) {
            if (enPassantTarget.equals(diagLeft) || enPassantTarget.equals(diagRight)) {
                possibleMoves.add(enPassantTarget);
            }
        }

        return possibleMoves;
    }
    
}
