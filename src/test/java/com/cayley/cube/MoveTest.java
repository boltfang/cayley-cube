package com.cayley.cube;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MoveTest {

    @Test
    void thereAreEighteenMoves() {
        assertEquals(18, Move.values().length);
    }

    @Test
    void everyMoveHasCorrectOrder() {
        for (Move m : Move.values()) {
            int order = (m.turns() == 2) ? 2 : 4;
            CubeState s = CubeState.SOLVED;
            for (int i = 1; i <= order; i++) {
                s = s.multiply(m.state());
                if (i < order) assertFalse(s.isSolved(), m + " returned to solved too early (after " + i + ")");
            }
            assertTrue(s.isSolved(), m + " should return to solved after " + order + " applications");
        }
    }

    @Test
    void allEighteenMoveStatesAreDistinct() {
        Set<CubeState> states = new HashSet<>();
        for (Move m : Move.values()) states.add(m.state());
        assertEquals(18, states.size());
    }

    @Test
    void halfTurnIsTwoQuarterTurns() {
        assertEquals(Move.U.state().multiply(Move.U.state()), Move.U2.state());
        assertEquals(Move.R.state().multiply(Move.R.state()), Move.R2.state());
    }

    @Test
    void primeIsThreeQuarterTurns() {
        CubeState threeR = Move.R.state().multiply(Move.R.state()).multiply(Move.R.state());
        assertEquals(threeR, Move.R_PRIME.state());
    }

    @Test
    void moveTimesInverseIsSolved() {
        for (Move m : Move.values()) {
            assertTrue(m.state().multiply(m.inverse().state()).isSolved(), m.toString());
            assertTrue(m.inverse().state().multiply(m.state()).isSolved(), m.toString());
        }
    }

    @Test
    void inverseAgreesWithCubeStateInverse() {
        for (Move m : Move.values()) {
            assertEquals(m.state().inverse(), m.inverse().state(), m.toString());
        }
    }

    @Test
    void inverseOfInverseIsOriginal() {
        for (Move m : Move.values()) assertSame(m, m.inverse().inverse());
    }

    @Test
    void halfTurnIsItsOwnInverse() {
        assertSame(Move.U2, Move.U2.inverse());
        assertSame(Move.B2, Move.B2.inverse());
    }

    @Test
    void quarterTurnInversesSwapDirection() {
        assertSame(Move.R_PRIME, Move.R.inverse());
        assertSame(Move.R, Move.R_PRIME.inverse());
    }

    @Test
    void oppositeFacesCommute() {
        assertEquals(Move.U.state().multiply(Move.D.state()), Move.D.state().multiply(Move.U.state()));
        assertEquals(Move.R.state().multiply(Move.L.state()), Move.L.state().multiply(Move.R.state()));
        assertEquals(Move.F.state().multiply(Move.B.state()), Move.B.state().multiply(Move.F.state()));
    }

    @Test
    void adjacentFacesDoNotCommute() {
        assertNotEquals(Move.R.state().multiply(Move.U.state()), Move.U.state().multiply(Move.R.state()));
        assertNotEquals(Move.F.state().multiply(Move.R.state()), Move.R.state().multiply(Move.F.state()));
    }

    @Test
    void sexyMoveHasOrderSix() {
        CubeState sexy = Move.R.state().multiply(Move.U.state())
                .multiply(Move.R_PRIME.state()).multiply(Move.U_PRIME.state());
        CubeState s = CubeState.SOLVED;
        for (int i = 1; i <= 6; i++) {
            s = s.multiply(sexy);
            if (i < 6) assertFalse(s.isSolved());
        }
        assertTrue(s.isSolved());
    }

    @Test
    void rThenUHasOrder105() {
        CubeState ru = Move.R.state().multiply(Move.U.state());
        CubeState s = CubeState.SOLVED;
        for (int i = 1; i <= 105; i++) {
            s = s.multiply(ru);
            if (i < 105) assertFalse(s.isSolved(), "returned to solved early at " + i);
        }
        assertTrue(s.isSolved());
    }

    @Test
    void notationFormatsAllThreeTurnCounts() {
        assertEquals("U", Move.U.notation());
        assertEquals("U2", Move.U2.notation());
        assertEquals("U'", Move.U_PRIME.notation());
        assertEquals("B'", Move.B_PRIME.notation());
    }

    @Test
    void toStringMatchesNotation() {
        for (Move m : Move.values()) assertEquals(m.notation(), m.toString());
    }

    @Test
    void ofFindsEveryMove() {
        for (Move m : Move.values()) assertSame(m, Move.of(m.face(), m.turns()));
    }

    @Test
    void ofRejectsInvalidTurnCounts() {
        assertThrows(IllegalArgumentException.class, () -> Move.of(Move.Face.U, 0));
        assertThrows(IllegalArgumentException.class, () -> Move.of(Move.Face.U, 4));
    }
}