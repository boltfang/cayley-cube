package com.cayley.cube;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for applying moves to a cube state and computing the inverse of a sequence of moves.
 * This class is not instantiable and only contains static methods.
 */
public final class Moves {
    private Moves() {}

    /**
     * Applies a sequence of moves to a given cube state (left to right) and returns the resulting cube state.
     * @param state The initial cube state.
     * @param moves The list of moves to apply.
     * @return The cube state after applying the moves.
     */
    public static CubeState apply(CubeState state, List<Move> moves) {
        CubeState current = state;
        for (Move move : moves) current = current.multiply(move.state());
        return current;
    }

    /**
     * Applies a single move to a given cube state and returns the resulting cube state.
     * @param state The initial cube state.
     * @param move The move to apply.
     * @return The cube state after applying the move.
     */
    public static CubeState apply(CubeState state, Move move) {
        return state.multiply(move.state());
    }

    /**
     * Computes the inverse of a sequence of moves.
     * @param moves The list of moves.
     * @return The list of moves representing the inverse sequence.
     */
    public static List<Move> inverse(List<Move> moves) {
        List<Move> result = new ArrayList<>(moves.size());
        for (int i = moves.size() - 1; i >= 0; i--) result.add(moves.get(i).inverse());
        return Collections.unmodifiableList(result);
    }
}