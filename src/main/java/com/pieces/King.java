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

        // Thêm nhập thành: show the hint under the rook's square (so user can click rook to castle)
        if (!hasMoved && !board.isInCheck(isWhite)) {
            int row = position.row;

            // Kingside: rook expected at column 7
            Position rookKS = new Position(7, row);
            Piece rks = board.getPieceAt(rookKS);
            if (rks instanceof Rook && rks.isWhite() == this.isWhite() && !rks.hasMoved) {
                // king's actual target would be +2, but for hint we add the rook position
                Position kingTarget = new Position(position.col + 2, row);
                if (canCastle(kingTarget, board)) moves.add(rookKS);
            }

            // Queenside: rook expected at column 0
            Position rookQS = new Position(0, row);
            Piece rqs = board.getPieceAt(rookQS);
            if (rqs instanceof Rook && rqs.isWhite() == this.isWhite() && !rqs.hasMoved) {
                Position kingTarget = new Position(position.col - 2, row);
                if (canCastle(kingTarget, board)) moves.add(rookQS);
            }
        }

        return moves;
    }

    @Override
    public void moveTo(Position newPosition, BoardState board) {
        // Preserve original king column before any change
        int origCol = this.position.col;
        int row = this.position.row;

        // Determine if this move is a castling attempt:
        // - either moving two columns (king target), or
        // - moving to the rook's square (we show that as a hint)
        boolean tryCastle = false;
        int direction = 0;

        if (!this.hasMoved) {
            if (Math.abs(newPosition.col - origCol) == 2 && newPosition.row == row) {
                // clicked directly on the king target
                tryCastle = true;
                direction = (newPosition.col - origCol) > 0 ? 1 : -1;
            } else {
                // maybe clicked the rook square (hint position)
                Piece p = board.getPieceAt(newPosition);
                if (p instanceof Rook && p.isWhite() == this.isWhite() && !p.hasMoved) {
                    // decide direction from king to rook
                    direction = (p.getPosition().col - origCol) > 0 ? 1 : -1;
                    Position kingTarget = new Position(origCol + 2 * direction, row);
                    if (canCastle(kingTarget, board)) {
                        tryCastle = true;
                    }
                }
            }
        }

        if (tryCastle) {
            int kingDestCol = origCol + 2 * direction;
            Position kingDest = new Position(kingDestCol, row);
            // move king to its destination (this will set hasMoved)
            super.moveTo(kingDest, board);

            // find rook source and move it beside the king
            int rookSourceCol = (direction > 0) ? 7 : 0;
            Piece rook = board.getPieceAt(new Position(rookSourceCol, row));
            if (rook != null && rook instanceof Rook) {
                Position rookDest = new Position(origCol + direction, row);
                rook.moveTo(rookDest, board);
            }
        } else {
            super.moveTo(newPosition, board);
        }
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
