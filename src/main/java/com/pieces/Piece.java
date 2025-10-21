package com.pieces;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Vector;

import javax.imageio.ImageIO;

import com.engine.BoardState;
import com.logging.ChessLog;

public abstract class Piece {
    private static final ChessLog logger = ChessLog.getLogger(Piece.class);

    protected boolean isWhite;
    protected String name;
    protected int value;
    protected boolean hasMoved = false;

    protected Position position;

    protected BufferedImage sprite;

    // Pixel position and size on the board (updated by Board when rendering)
    protected int pixelX = -1;
    protected int pixelY = -1;
    protected int pixelSize = 0;

    /**
     * Update the screen position/size for this piece. Called by Board during paint.
     */
    public void setScreenPosition(int x, int y, int size) {
        this.pixelX = x;
        this.pixelY = y;
        this.pixelSize = size;
    }

    public BufferedImage getSprite() {
        if (sprite == null) {
            loadImage();
        }
        return sprite;
    }

    private void loadImage() {
        if (name == null) {
            logger.logWarning("Piece name is null");
            return;
        }

        String color = isWhite ? "White" : "Black";
        String path = String.format("/images/%s-%s.jpg", name, color);

        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                logger.logError("Image not found at path: " + path);
                return;
            }

            sprite = ImageIO.read(is);
            if (sprite == null) {
                logger.logError("Failed to decode image: " + path);
            } else {
                logger.logInfo("Loaded image successfully: " + path);
            }
        } catch (IOException e) {
            logger.logError("Error loading image '" + path + "': " + e.getMessage());
        }
    }

    protected abstract boolean isValidMove(Position newPosition, BoardState board);

    public abstract Vector<Position> getPossibleMoves(BoardState board);

    public void moveTo(Position newPosition, BoardState board){
        if (isValidMove(newPosition, board)) {
            this.position = newPosition;
            this.hasMoved = true;
        }
    }
    // Utility: board bounds
    protected boolean isOnBoard(Position pos) {
        return pos != null && pos.col >= 0 && pos.col < 8 && pos.row >= 0 && pos.row < 8;
    }

    // Utility: whether the square is empty or contains an enemy piece
    protected boolean canMoveTo(Position pos, BoardState board) {
        if (!isOnBoard(pos)) return false;
        Piece occupant = board.getPieceAt(pos);
        return occupant == null || occupant.isWhite != this.isWhite;
    }

    // Utility for sliding pieces: accumulate moves in a direction until blocked
    protected void addSlidingMoves(Vector<Position> out, BoardState board, int dCol, int dRow) {
        for (int i = 1; i < 8; i++) {
            Position p = new Position(position.col + dCol * i, position.row + dRow * i);
            if (!isOnBoard(p)) break;
            Piece occ = board.getPieceAt(p);
            if (occ == null) {
                out.add(p);
                continue;
            }
            // occupied
            if (occ.isWhite != this.isWhite) {
                out.add(p); // can capture enemy
            }
            break; // blocked either way
        }
    }

    public boolean isWhite() {
        return isWhite;
    }

    public void setWhite(boolean isWhite) {
        this.isWhite = isWhite;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getPixelX() {
        return pixelX;
    }

    public void setPixelX(int pixelX) {
        this.pixelX = pixelX;
    }

    public int getPixelY() {
        return pixelY;
    }

    public void setPixelY(int pixelY) {
        this.pixelY = pixelY;
    }

    public int getPixelSize() {
        return pixelSize;
    }

    public void setPixelSize(int pixelSize) {
        this.pixelSize = pixelSize;
    }

    public boolean getHasMoved() {
        return hasMoved;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

}
