package com.cayley.cube.validation;

import static org.junit.jupiter.api.Assertions.*;

import com.cayley.cube.CubeState;
import com.cayley.cube.Move;
import com.cayley.cube.Moves;
import com.cayley.cube.validation.CubeValidator.Problem;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CubeValidatorTest {

    private static byte[] ids(int n) {
        byte[] a = new byte[n];
        for (int i = 0; i < n; i++) a[i] = (byte) i;
        return a;
    }

    private static void swap(byte[] a, int i, int j) {
        byte t = a[i]; a[i] = a[j]; a[j] = t;
    }

    // legal states

    @Test
    void solvedCubeIsValid() {
        assertTrue(CubeValidator.isValid(CubeState.SOLVED));
        assertTrue(CubeValidator.validate(CubeState.SOLVED).isEmpty());
    }

    @Test
    void everySingleMoveIsValid() {
        for (Move m : Move.values()) {
            assertTrue(CubeValidator.isValid(m.state()), m.toString());
        }
    }

    @Test
    void everyStateReachedByRandomMovesIsValid() {
        Random rng = new Random(777);   // fixed seed: failures are reproducible
        Move[] all = Move.values();
        for (int trial = 0; trial < 500; trial++) {
            int len = 1 + rng.nextInt(40);
            List<Move> seq = new ArrayList<>();
            for (int i = 0; i < len; i++) seq.add(all[rng.nextInt(all.length)]);
            CubeState s = Moves.toState(seq);   // use Moves.apply(CubeState.SOLVED, seq) if you skipped toState
            assertTrue(CubeValidator.isValid(s), "invalid after " + seq + ": " + CubeValidator.validate(s));
        }
    }

    // illegal states built from the raw constructor

    @Test
    void duplicateCornerIsInvalidPermutation() {
        byte[] cp = ids(8);
        cp[1] = 0;
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        assertTrue(CubeValidator.validate(s).contains(Problem.INVALID_CORNER_PERMUTATION));
    }

    @Test
    void outOfRangeEdgeIsInvalidPermutation() {
        byte[] ep = ids(12);
        ep[3] = 12;
        CubeState s = new CubeState(ids(8), new byte[8], ep, new byte[12]);
        assertTrue(CubeValidator.validate(s).contains(Problem.INVALID_EDGE_PERMUTATION));
    }

    @Test
    void negativePieceIsInvalidPermutation() {
        byte[] cp = ids(8);
        cp[0] = -1;
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        assertTrue(CubeValidator.validate(s).contains(Problem.INVALID_CORNER_PERMUTATION));
    }

    @Test
    void outOfRangeCornerOrientationIsRejected() {
        byte[] co = new byte[8];
        co[0] = 3;
        CubeState s = new CubeState(ids(8), co, ids(12), new byte[12]);
        assertEquals(List.of(Problem.INVALID_CORNER_ORIENTATION), CubeValidator.validate(s));
    }

    @Test
    void outOfRangeEdgeOrientationIsRejected() {
        byte[] eo = new byte[12];
        eo[0] = 2;
        CubeState s = new CubeState(ids(8), new byte[8], ids(12), eo);
        assertEquals(List.of(Problem.INVALID_EDGE_ORIENTATION), CubeValidator.validate(s));
    }

    @Test
    void singleTwistedCornerIsRejected() {
        byte[] co = new byte[8];
        co[0] = 1;
        CubeState s = new CubeState(ids(8), co, ids(12), new byte[12]);
        assertEquals(List.of(Problem.CORNER_TWIST), CubeValidator.validate(s));
    }

    @Test
    void twoCornersTwistedOppositelyIsValid() {
        byte[] co = new byte[8];
        co[0] = 1;
        co[1] = 2;   // 1 + 2 = 3 = 0 mod 3
        CubeState s = new CubeState(ids(8), co, ids(12), new byte[12]);
        assertTrue(CubeValidator.isValid(s));
    }

    @Test
    void singleFlippedEdgeIsRejected() {
        byte[] eo = new byte[12];
        eo[0] = 1;
        CubeState s = new CubeState(ids(8), new byte[8], ids(12), eo);
        assertEquals(List.of(Problem.EDGE_FLIP), CubeValidator.validate(s));
    }

    @Test
    void twoFlippedEdgesIsValid() {
        byte[] eo = new byte[12];
        eo[0] = 1;
        eo[5] = 1;
        CubeState s = new CubeState(ids(8), new byte[8], ids(12), eo);
        assertTrue(CubeValidator.isValid(s));
    }

    @Test
    void singleSwappedCornerPairIsParityMismatch() {
        byte[] cp = ids(8);
        swap(cp, 0, 1);
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        assertEquals(List.of(Problem.PARITY_MISMATCH), CubeValidator.validate(s));
    }

    @Test
    void singleSwappedEdgePairIsParityMismatch() {
        byte[] ep = ids(12);
        swap(ep, 2, 7);
        CubeState s = new CubeState(ids(8), new byte[8], ep, new byte[12]);
        assertEquals(List.of(Problem.PARITY_MISMATCH), CubeValidator.validate(s));
    }

    @Test
    void swappingOneCornerPairAndOneEdgePairIsValid() {
        byte[] cp = ids(8), ep = ids(12);
        swap(cp, 0, 1);
        swap(ep, 0, 1);
        CubeState s = new CubeState(cp, new byte[8], ep, new byte[12]);
        assertTrue(CubeValidator.isValid(s));
    }

    @Test
    void threeCycleOfCornersIsValid() {
        byte[] cp = ids(8);
        swap(cp, 0, 1);
        swap(cp, 1, 2);   // two swaps = even permutation
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        assertTrue(CubeValidator.isValid(s));
    }

    // reporting

    @Test
    void multipleProblemsAreAllReported() {
        byte[] cp = ids(8);
        swap(cp, 0, 1);
        byte[] co = new byte[8];
        co[0] = 1;
        byte[] eo = new byte[12];
        eo[0] = 1;
        CubeState s = new CubeState(cp, co, ids(12), eo);
        List<Problem> problems = CubeValidator.validate(s);
        assertTrue(problems.containsAll(List.of(Problem.CORNER_TWIST, Problem.EDGE_FLIP, Problem.PARITY_MISMATCH)));
        assertEquals(3, problems.size());
    }

    @Test
    void parityIsNotCheckedWhenAPermutationIsBroken() {
        byte[] cp = ids(8);
        cp[1] = 0;   // duplicate: parity is undefined, so it must not be reported
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        assertEquals(List.of(Problem.INVALID_CORNER_PERMUTATION), CubeValidator.validate(s));
    }

    @Test
    void resultIsUnmodifiable() {
        List<Problem> problems = CubeValidator.validate(CubeState.SOLVED);
        assertThrows(UnsupportedOperationException.class, () -> problems.add(Problem.EDGE_FLIP));
    }

    @Test
    void everyProblemHasADescription() {
        for (Problem p : Problem.values()) assertFalse(p.description().isBlank());
    }
}