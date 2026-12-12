package com.cayley.cube;

/** 
 * The 18 different face moves of the Rubik's Cube .
 * A move is identified by a face and a turn: 1 = clockwise, 2 = half turn, 3 = counter-clockwise.
 */
public enum Move {
    U(Face.U, 1), U2(Face.U, 2), U_PRIME(Face.U, 3),
    R(Face.R, 1), R2(Face.R, 2), R_PRIME(Face.R, 3),
    F(Face.F, 1), F2(Face.F, 2), F_PRIME(Face.F, 3),
    D(Face.D, 1), D2(Face.D, 2), D_PRIME(Face.D, 3),
    L(Face.L, 1), L2(Face.L, 2), L_PRIME(Face.L, 3),
    B(Face.B, 1), B2(Face.B, 2), B_PRIME(Face.B, 3);

    /** The 6 different faces of the Rubik's Cube. */
    public enum Face {
        U, R, F, D, L, B
    }

    private final Face face;
    private final int turns;
    private final CubeState state;

    Move(Face face, int turns) {
        this.face = face;
        this.turns = turns;
        this.state = Base.power(face, turns);
    }

    public Face face() { return face; }
    public int turns() { return turns; }
    public CubeState state() { return state; }

    public Move inverse() {
        return turns == 2 ? this : of(face, 4 - turns);
    }

    public String notation() {
        return face.name() + switch (turns) {
            case 2 -> "2";
            case 3 -> "'";
            default -> "";
        };
    }

    /**
     * Returns the move corresponding to the given face and number of turns.
     * @param face The face of the move.
     * @param turns The number of turns of the move (1, 2, or 3).
     * @return The move corresponding to the given face and number of turns.
     * @throws IllegalArgumentException if no move is found for the given face and number of turns.
     */
    public static Move of(Face face, int turns) {
        for (Move m : values()) {
            if (m.face == face && m.turns == turns) return m;
        }
        throw new IllegalArgumentException("No move found for face " + face + " with turns " + turns);
    }

    @Override
    public String toString() { return notation(); }

    /**
     * The 6 clockwise quarter turns of the Rubik's Cube, which are the base moves from which all other moves can be derived.
     */
    private static final class Base {
        private static byte[] b(int... v) {
            byte[] out = new byte[v.length];
            for (int i = 0; i < v.length; i++) out[i] = (byte) v[i];
            return out;
        }

        /**
         * The 6 clockwise quarter turns of the Rubik's Cube, which are the base moves from which all other moves can be derived.
         * This class is nested so it is initialized lazily.
         */
        private static final CubeState U_BASE = new CubeState(
            b(3, 0, 1, 2, 4, 5, 6, 7),             b(0, 0, 0, 0, 0, 0, 0, 0),
            b(3, 0, 1, 2, 4, 5, 6, 7, 8, 9, 10, 11), b(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));

        private static final CubeState R_BASE = new CubeState(
                b(4, 1, 2, 0, 7, 5, 6, 3),             b(2, 0, 0, 1, 1, 0, 0, 2),
                b(8, 1, 2, 3, 11, 5, 6, 7, 4, 9, 10, 0), b(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));

        private static final CubeState F_BASE = new CubeState(
                b(1, 5, 2, 3, 0, 4, 6, 7),             b(1, 2, 0, 0, 2, 1, 0, 0),
                b(0, 9, 2, 3, 4, 8, 6, 7, 1, 5, 10, 11), b(0, 1, 0, 0, 0, 1, 0, 0, 1, 1, 0, 0));

        private static final CubeState D_BASE = new CubeState(
                b(0, 1, 2, 3, 5, 6, 7, 4),             b(0, 0, 0, 0, 0, 0, 0, 0),
                b(0, 1, 2, 3, 5, 6, 7, 4, 8, 9, 10, 11), b(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));

        private static final CubeState L_BASE = new CubeState(
                b(0, 2, 6, 3, 4, 1, 5, 7),             b(0, 1, 2, 0, 0, 2, 1, 0),
                b(0, 1, 10, 3, 4, 5, 9, 7, 8, 2, 6, 11), b(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));

        private static final CubeState B_BASE = new CubeState(
                b(0, 1, 3, 7, 4, 5, 2, 6),             b(0, 0, 1, 2, 0, 0, 2, 1),
                b(0, 1, 2, 11, 4, 5, 6, 10, 8, 9, 3, 7), b(0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 1));

        /**
         * Computes a face turned a given number of times by multiplying its base move by itself.
         * Turning a face 4 times returns the cube to its original state. 
         * @param face The face to turn.
         * @param turns The number of times to turn the face (1, 2, or 3).
         * @return The cube state after the face has been turned the given number of times.
         */
        static CubeState power(Face face, int turns) {
            CubeState base = switch (face) {
                case U -> U_BASE; case R -> R_BASE; case F -> F_BASE;
                case D -> D_BASE; case L -> L_BASE; case B -> B_BASE;
            };
            CubeState result = base;
            for (int i = 1; i < turns; i++) result = result.multiply(base);
            return result;
        }
    }
}