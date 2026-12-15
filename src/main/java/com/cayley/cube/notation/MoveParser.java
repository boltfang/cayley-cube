package com.cayley.cube.notation;

import com.cayley.cube.Move;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MoveParser {
    private MoveParser() {}

    public static List<Move> parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Scramble must not be null.");
        }
        String trimmed = text.strip();
        if (text.isEmpty()) {
            return List.of();
        }

        List<Move> moves = new ArrayList<>();
        for (String token : trimmed.split("\\s+")) {
            moves.add(parseToken(token));
        }
        return Collections.unmodifiableList(moves);
    }

    private static Move parseToken(String token) {
        Move.Face face = faceFromLetter(token.charAt(0));
        int turns = turnsFromSuffix(token.substring(1));

        if (face == null || turns == -1) {
            throw new IllegalArgumentException("Unknown move '" + token + "'.");
        }
        return Move.of(face, turns);
    }

    private static Move.Face faceFromLetter(char letter) {
        return switch (Character.toUpperCase(letter)) {
            case 'U' -> Move.Face.U;
            case 'R' -> Move.Face.R;
            case 'F' -> Move.Face.F;
            case 'D' -> Move.Face.D;
            case 'L' -> Move.Face.L;
            case 'B' -> Move.Face.B;
            default -> null;
        };
    }

    private static int turnsFromSuffix(String suffix) {
        return switch (suffix) {
            case "" -> 1;
            case "2" -> 2;
            case "'" -> 3;
            case "2'", "'2" -> 2;
            default -> -1;
        }
    }
}