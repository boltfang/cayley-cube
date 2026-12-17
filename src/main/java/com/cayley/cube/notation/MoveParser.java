package com.cayley.cube.notation;

import com.cayley.cube.Move;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses a string representation of cube moves into a list of Move objects.
 */
public final class MoveParser {
    private MoveParser() {}

    /**
     * Parses a string of moves into a list of Move objects.
     * Moves should be separated by whitespace. Each move consists of a face letter 
     * (U, R, F, D, L, B) followed by an optional suffix indicating the number of turns:
     * @param text The string representation of moves.
     * @return A list of Move objects corresponding to the parsed moves.
     * @throws IllegalArgumentException if the input string contains invalid moves.
     */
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

    /**
     * Parses a single move token into a Move object.
     * @param token The move token to parse.
     * @return The corresponding Move object.
     * @throws IllegalArgumentException if the token is not a valid move.
     */
    private static Move parseToken(String token) {
        Move.Face face = faceFromLetter(token.charAt(0));
        int turns = turnsFromSuffix(token.substring(1));

        if (face == null || turns == -1) {
            throw new IllegalArgumentException("Unknown move '" + token + "'.");
        }
        return Move.of(face, turns);
    }

    /**
     * Converts a face letter to its corresponding Move.Face enum value.
     * @param letter The face letter (U, R, F, D, L, B).
     * @return The corresponding Move.Face enum value, or null if the letter is invalid.
     */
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

    /**
     * Converts a move suffix to the number of turns it represents.
     * @param suffix The move suffix (e.g., "", "2", "'", "2'", "'2").
     * @return The number of turns (1, 2, or 3), or -1 if the suffix is invalid.
     */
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