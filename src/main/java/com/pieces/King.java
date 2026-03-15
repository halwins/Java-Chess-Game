package com.pieces;

import java.util.Vector;
import com.engine.BoardState;

public class King extends Piece {
    public King(boolean isWhite, Position position) {
        this.isWhite = isWhite;
        this.name = "King";
        this.value = Integer.MAX_VALUE;
        this.position = position;
    }

    @Override
    protected boolean isValidMove(Position newPosition, BoardState board) {
        int colDiff = Math.abs(newPosition.col - position.col);
        int rowDiff = Math.abs(newPosition.row - position.row);

        // Nếu là nhập thành, không tính như di chuyển 1 ô
        if (!hasMoved && rowDiff == 0 && colDiff == 2) {
            return canCastle(newPosition, board);
        }

        // King di chuyển 1 ô theo mọi hướng
        return (colDiff <= 1 && rowDiff <= 1);
    }

    @Override
    public Vector<Position> getPossibleMoves(BoardState board) {
        Vector<Position> moves = new Vector<>();

        // Các nước di chuyển thông thường (1 ô)
        for (int dc = -1; dc <= 1; dc++) {
            for (int dr = -1; dr <= 1; dr++) {
                if (dc == 0 && dr == 0) continue;
                Position newPos = new Position(position.col + dc, position.row + dr);
                if (!isOnBoard(newPos)) continue;
                Piece occ = board.getPieceAt(newPos);
                if (occ != null && occ.isWhite == this.isWhite) continue;
                if (isValidMove(newPos, board)) moves.add(newPos);
            }
        }

        // Castling: show hint at the king's destination square
        if (!hasMoved && !board.isInCheck(isWhite)) {
            int row = position.row;

            // Kingside
            Position kingTargetKS = new Position(position.col + 2, row);
            if (canCastle(kingTargetKS, board)) {
                moves.add(kingTargetKS);
            }

            // Queenside
            Position kingTargetQS = new Position(position.col - 2, row);
            if (canCastle(kingTargetQS, board)) {
                moves.add(kingTargetQS);
            }
        }

        return moves;
    }

    @Override
    public void moveTo(Position newPosition, BoardState board) {
        super.moveTo(newPosition, board);
    }

    private boolean canCastle(Position newPosition, BoardState board) {
        // Điều kiện cơ bản: King chưa di chuyển
        if (hasMoved) return false;

        int row = position.row;
        int direction = (newPosition.col - position.col) > 0 ? 1 : -1;

        // Rook ở vị trí biên tương ứng
        int rookCol = (direction == 1) ? 7 : 0;
        Piece rook = board.getPieceAt(new Position(rookCol, row));

        if (!(rook instanceof Rook) || rook.isWhite() != this.isWhite()) return false;
        if (rook.hasMoved) return false;

        // Kiểm tra ô trống giữa King và Rook
        int step = direction;
        for (int c = position.col + step; c != rookCol; c += step) {
            Piece p = board.getPieceAt(new Position(c, row));
            if (p != null) return false;
        }

        // Không được đi qua hay kết thúc trong ô bị chiếu
        for (int c = position.col; c != position.col + 3 * step / 2; c += step) {
            if (board.isSquareUnderAttack(new Position(c, row), !isWhite)) return false;
        }

        return true;
    }
}
