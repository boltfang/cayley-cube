package com.cayley.cube.notation;

import com.cayley.cube.Move;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Formats a list of Move objects into a string representation.
 */
public final class MoveFormatter {
    private MoveFormatter() {}

    public static String format(List<Move> moves) {
        return moves
                .stream()
                .map(Move::notation)
                .collect(Collectors.joining(" "));
    }
}