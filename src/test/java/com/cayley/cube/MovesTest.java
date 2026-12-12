package com.cayley.cube;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MovesTest {

    // apply

    @Test
    void applyingNoMovesChangesNothing() {
        assertEquals(CubeState.SOLVED, Moves.apply(CubeState.SOLVED, List.of()));
    }

    @Test
    void applySingleMoveMatchesMultiply() {
        assertEquals(CubeState.SOLVED.multiply(Move.R.state()), Moves.apply(CubeState.SOLVED, Move.R));
    }

    @Test
    void applyListEqualsApplyingEachMoveInTurn() {
        List<Move> seq = List.of(Move.R, Move.U2, Move.F_PRIME, Move.L, Move.D);
        CubeState expected = CubeState.SOLVED;
        for (Move m : seq) expected = Moves.apply(expected, m);
        assertEquals(expected, Moves.apply(CubeState.SOLVED, seq));
    }

    @Test
    void applyWorksFromANonSolvedStartingState() {
        CubeState start = Moves.apply(CubeState.SOLVED, Move.R);
        CubeState viaList = Moves.apply(start, List.of(Move.U, Move.F));
        CubeState viaSteps = Moves.apply(Moves.apply(start, Move.U), Move.F);
        assertEquals(viaSteps, viaList);
    }

    @Test
    void applyGoesLeftToRight() {
        CubeState ru = Moves.apply(CubeState.SOLVED, List.of(Move.R, Move.U));
        CubeState ur = Moves.apply(CubeState.SOLVED, List.of(Move.U, Move.R));
        assertEquals(CubeState.SOLVED.multiply(Move.R.state()).multiply(Move.U.state()), ru);
        assertNotEquals(ru, ur);
    }

    @Test
    void applyDoesNotModifyItsInputs() {
        CubeState start = Moves.apply(CubeState.SOLVED, Move.F);
        CubeState startBefore = new CubeState(start);
        List<Move> seq = new ArrayList<>(List.of(Move.R, Move.U));
        Moves.apply(start, seq);
        assertEquals(startBefore, start);
        assertEquals(List.of(Move.R, Move.U), seq);
    }

    // inverse

    @Test
    void inverseOfEmptyIsEmpty() {
        assertTrue(Moves.inverse(List.of()).isEmpty());
    }

    @Test
    void inverseReversesOrderAndInvertsEachMove() {
        List<Move> inv = Moves.inverse(List.of(Move.R, Move.U2, Move.F_PRIME));
        assertEquals(List.of(Move.F, Move.U2, Move.R_PRIME), inv);
    }

    @Test
    void inverseOfInverseIsOriginalSequence() {
        List<Move> seq = List.of(Move.R, Move.U2, Move.F_PRIME, Move.L, Move.D);
        assertEquals(seq, Moves.inverse(Moves.inverse(seq)));
    }

    @Test
    void inverseDoesNotModifyInput() {
        List<Move> seq = new ArrayList<>(List.of(Move.R, Move.U));
        Moves.inverse(seq);
        assertEquals(List.of(Move.R, Move.U), seq);
    }

    @Test
    void inverseResultIsUnmodifiable() {
        List<Move> inv = Moves.inverse(List.of(Move.R, Move.U));
        assertThrows(UnsupportedOperationException.class, () -> inv.add(Move.F));
    }

    @Test
    void sequenceFollowedByItsInverseIsSolved() {
        List<Move> seq = List.of(Move.R, Move.U2, Move.F_PRIME, Move.L, Move.D);
        CubeState scrambled = Moves.apply(CubeState.SOLVED, seq);
        assertTrue(Moves.apply(scrambled, Moves.inverse(seq)).isSolved());
    }

    @Test
    void inverseSequenceMatchesStateInverse() {
        List<Move> seq = List.of(Move.R, Move.U2, Move.F_PRIME, Move.L, Move.D);
        assertEquals(Moves.apply(CubeState.SOLVED, seq).inverse(),
                     Moves.apply(CubeState.SOLVED, Moves.inverse(seq)));
    }

    @Test
    void randomSequencesAlwaysUndoCleanly() {
        Random rng = new Random(12345);   
        Move[] all = Move.values();
        for (int trial = 0; trial < 500; trial++) {
            int len = 1 + rng.nextInt(25);
            List<Move> seq = new ArrayList<>();
            for (int i = 0; i < len; i++) seq.add(all[rng.nextInt(all.length)]);

            CubeState scrambled = Moves.apply(CubeState.SOLVED, seq);
            assertTrue(Moves.apply(scrambled, Moves.inverse(seq)).isSolved(), "failed for " + seq);
        }
    }
}