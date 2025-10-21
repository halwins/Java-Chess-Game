package com.pieces;

public class Position {
    public int col;
    public int row;

    public Position(int col, int row) {
        this.col = col;
        this.row = row;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Position pos = (Position) obj;
        return col == pos.col && row == pos.row;
    }

    @Override
    public int hashCode() {
        return 31 * col + row;
    }

    @Override
    public String toString() {
        return "(" + col + ", " + row + ")";
    }

}
