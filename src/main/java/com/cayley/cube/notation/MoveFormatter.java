package com.cayley.cube.notation;

import com.cayley.cube.Move;
import java.util.List;
import java.util.stream.Collectors;

public final class MoveFormatter {
    private MoveFormatter() {}

    public static String format(List<Move> moves) {
        return moves
                .stream()
                .map(Move::notation)
                .collect(Collectors.joining(" "));
    }
}