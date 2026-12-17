package com.cayley.cube.validation;

import com.cayley.cube.CubeState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Validates a cube state to ensure it represents a physically possible configuration of a Rubik's cube.
 */
public final class CubeValidator {
    private CubeValidator() {}

    /**
     * Represents a specific problem found in a cube state.
     */
    public enum Problem {
        INVALID_CORNER_PERMUTATION("Corner pieces are not a valid permutation of 0-7."),
        INVALID_EDGE_PERMUTATION("Edge pieces are not a valid permutation of 0-11."),
        INVALID_CORNER_ORIENTATION("Corner orientation values must be 0, 1, or 2."),
        INVALID_EDGE_ORIENTATION("Edge orientation values must be 0 or 1."),
        CORNER_TWIST("Corner orientations must sum to a multiple of 3."),
        EDGE_FLIP("Edge orientations must sum to an even number."),
        PARITY_MISMATCH("Corner and edge permutation parity must match.");

        private final String description;
        Problem(String description) { this.description = description; }
        public String description() { return description; }
    }

    public static boolean isValid(CubeState state) {
        return validate(state).isEmpty();
    }

    /**
     * Validates the given cube state and returns a list of problems found.
     * If the list is empty, the cube state is valid.
     * @param state The cube state to validate.
     * @return A list of problems found in the cube state.
     */
    public static List<Problem> validate(CubeState state) {
        byte[] cp = state.cornerPerm(), co = state.cornerOri();
        byte[] ep = state.edgePerm(), eo = state.edgeOri();

        boolean cpOk = isPermutation(cp);
        boolean epOk = isPermutation(ep);
        boolean coOk = allInRange(co, 3);
        boolean eoOk = allInRange(eo, 2);

        List<Problem> problems = new ArrayList<>();
        if (!cpOk) problems.add(Problem.INVALID_CORNER_PERMUTATION);
        if (!epOk) problems.add(Problem.INVALID_EDGE_PERMUTATION);
        if (!coOk) problems.add(Problem.INVALID_CORNER_ORIENTATION);
        if (!eoOk) problems.add(Problem.INVALID_EDGE_ORIENTATION);

        if (coOk && sum(co) % 3 != 0) problems.add(Problem.CORNER_TWIST);
        if (eoOk && sum(eo) % 2 != 0) problems.add(Problem.EDGE_FLIP);
        if (cpOk && epOk && parity(cp) != parity(ep)) problems.add(Problem.PARITY_MISMATCH);

        return Collections.unmodifiableList(problems);
    }

    /**
     * Checks if the given array represents a valid permutation of the numbers 0 to n-1.
     * @param a The array to check.
     * @return True if the array is a valid permutation, false otherwise.
     */
    private static boolean isPermutation(byte[] a) {
        boolean[] seen = new boolean[a.length];
        for (byte v : a) {
            if (v < 0 || v >= a.length || seen[v]) return false;
            seen[v] = true;
        }
        return true;
    }

    /**
     * Checks if all elements in the given array are within the range [0, bound).
     * @param a The array to check.
     * @param bound The exclusive upper bound for the values in the array.
     * @return True if all elements are within the range, false otherwise.
     */
    private static boolean allInRange(byte[] a, int bound) {
        for (byte v : a) {
            if (v < 0 || v >= bound) return false;
        }
        return true;
    }

    /**
     * Calculates the sum of the elements in the given byte array.
     * @param a The array whose elements are to be summed.
     * @return The sum of the elements in the array.
     */
    private static int sum(byte[] a) {
        int total = 0;
        for (byte v : a) total += v;
        return total;
    }

    /**
     * Calculates the parity of the given permutation array.
     * The parity is determined by counting the number of inversions in the permutation.
     * An inversion is a pair of indices (i, j) such that i < j and a[i] > a[j].
     * @param perm The permutation array to check.
     * @return 0 if the permutation has even parity, 1 if it has odd parity.
     */
    private static int parity(byte[] perm) {
        int inversions = 0;
        for (int i = 0; i < perm.length; i++) {
            for (int j = i + 1; j < perm.length; j++) {
                if (perm[i] > perm[j]) inversions++;
            }
        }
        return inversions % 2;
    }
}