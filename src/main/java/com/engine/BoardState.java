package com.engine;

import com.pieces.*;
import java.util.Vector;

public class BoardState {
    public static final int BOARD_SIZE = 8;
    private Vector<Piece> pieces = new Vector<>();
    private Position enPassantTarget = null;

    public BoardState() {
        initialize();
    }

    public void initialize() {
        pieces.clear();

        // --- White pieces ---
        pieces.add(new Rook(true, new Position(0, 7)));
        pieces.add(new Knight(true, new Position(1, 7)));
        pieces.add(new Bishop(true, new Position(2, 7)));
        pieces.add(new Queen(true, new Position(3, 7)));
        pieces.add(new King(true, new Position(4, 7)));
        pieces.add(new Bishop(true, new Position(5, 7)));
        pieces.add(new Knight(true, new Position(6, 7)));
        pieces.add(new Rook(true, new Position(7, 7)));

        // Pawns
        for (int col = 0; col < BOARD_SIZE; col++) {
            pieces.add(new Pawn(true, new Position(col, 6)));
            pieces.add(new Pawn(false, new Position(col, 1)));
        }

        // --- Black pieces ---
        pieces.add(new Rook(false, new Position(0, 0)));
        pieces.add(new Knight(false, new Position(1, 0)));
        pieces.add(new Bishop(false, new Position(2, 0)));
        pieces.add(new Queen(false, new Position(3, 0)));
        pieces.add(new King(false, new Position(4, 0)));
        pieces.add(new Bishop(false, new Position(5, 0)));
        pieces.add(new Knight(false, new Position(6, 0)));
        pieces.add(new Rook(false, new Position(7, 0)));
    }

    public Vector<Piece> getPieces() {
        return pieces;
    }

    public Vector<Piece> getPieces(boolean isWhite) {
        Vector<Piece> result = new Vector<>();
        for (Piece p : pieces) {
            if (p.isWhite() == isWhite) {
                result.add(p);
            }
        }
        return result;
    }

    public void addPiece(Piece p) {
        if (!pieces.contains(p)) {
            pieces.add(p);
        }
    }

    public Piece getPieceAt(Position pos) {
        for (Piece p : pieces) {
            if (p.getPosition().equals(pos))
                return p;
        }
        return null;
    }

    public void removePiece(Piece p) {
        pieces.remove(p);
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position target) {
        this.enPassantTarget = target;
    }

    public boolean isInCheck(boolean isWhite) {
        // Find king position
        Position kingPos = null;
        for (Piece p : pieces) {
            if (p instanceof King && p.isWhite() == isWhite) {
                kingPos = p.getPosition();
                break;
            }
        }
        if (kingPos == null)
            return false; // malformed board

        return isSquareUnderAttack(kingPos, !isWhite);
    }

    public boolean isSquareUnderAttack(Position pos, boolean byWhite) {
        if (pos == null)
            return false;

        // Pawn attacks
        for (Piece p : pieces) {
            if (p.isWhite() != byWhite)
                continue;

            // Pawns
            if (p instanceof Pawn) {
                int dir = p.isWhite() ? -1 : 1; // white pawns attack upwards (row-1)
                Position a1 = new Position(p.getPosition().col + 1, p.getPosition().row + dir);
                Position a2 = new Position(p.getPosition().col - 1, p.getPosition().row + dir);
                if (pos.equals(a1) || pos.equals(a2))
                    return true;
                continue;
            }

            // Knights
            if (p instanceof Knight) {
                int[][] moves = { { 1, 2 }, { 2, 1 }, { -1, 2 }, { -2, 1 }, { 1, -2 }, { 2, -1 }, { -1, -2 },
                        { -2, -1 } };
                for (int[] m : moves) {
                    Position t = new Position(p.getPosition().col + m[0], p.getPosition().row + m[1]);
                    if (t.equals(pos))
                        return true;
                }
                continue;
            }

            // King (adjacent)
            if (p instanceof King) {
                int dc = Math.abs(p.getPosition().col - pos.col);
                int dr = Math.abs(p.getPosition().row - pos.row);
                if (dc <= 1 && dr <= 1)
                    return true;
                continue;
            }

            // Sliding pieces: Rook, Bishop, Queen
            int[][] directions;
            if (p instanceof Rook)
                directions = new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
            else if (p instanceof Bishop)
                directions = new int[][] { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };
            else if (p instanceof Queen)
                directions = new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 }, { 1, 1 }, { 1, -1 }, { -1, 1 },
                        { -1, -1 } };
            else
                continue;

            for (int[] d : directions) {
                int c = p.getPosition().col + d[0];
                int r = p.getPosition().row + d[1];
                while (c >= 0 && c < BOARD_SIZE && r >= 0 && r < BOARD_SIZE) {
                    Position cur = new Position(c, r);
                    if (cur.equals(pos))
                        return true;
                    // blocked by any piece
                    if (getPieceAt(cur) != null)
                        break;
                    c += d[0];
                    r += d[1];
                }
            }
        }

        return false;
    }


    // for AI purposes
    public BoardState clone() {
        BoardState copy = new BoardState();
        copy.pieces.clear();
        for (Piece p : this.pieces) {
            Piece pCopy = null;
            if (p instanceof Pawn)
                pCopy = new Pawn(p.isWhite(), p.getPosition());
            else if (p instanceof Rook)
                pCopy = new Rook(p.isWhite(), p.getPosition());
            else if (p instanceof Knight)
                pCopy = new Knight(p.isWhite(), p.getPosition());
            else if (p instanceof Bishop)
                pCopy = new Bishop(p.isWhite(), p.getPosition());
            else if (p instanceof Queen)
                pCopy = new Queen(p.isWhite(), p.getPosition());
            else if (p instanceof King)
                pCopy = new King(p.isWhite(), p.getPosition());

            if (pCopy != null) {
                pCopy.setValue(p.getValue());
                pCopy.setHasMoved(p.getHasMoved());
                copy.addPiece(pCopy);
            }
        }
        copy.enPassantTarget = this.enPassantTarget;
        return copy;
    }

    public int evaluateBoard() {
        int score = 0;
        for (Piece p : pieces) {
            int val = p.getValue();
            score += p.isWhite() ? val : -val;
        }
        return score;
    }
}
