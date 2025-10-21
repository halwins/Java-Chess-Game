package com.engine;

public enum Level {
    EASY(2, 1),
    MEDIUM(4, 2),
    HARD(5, 2);

    private final int depth;
    private final int AI_ALGORITHM; // 1 = Minimax, 2 = Alpha-Beta

    private Level(int depth, int aiAlgorithm) {
        this.depth = depth;
        this.AI_ALGORITHM = aiAlgorithm;
    }

    public int getDepth() {
        return depth;
    }

    public int getAIAlgorithm() {
        return AI_ALGORITHM;
    }
}
