package com.cayley.cube;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class CubeStateTest {

    private static byte[] ids(int n) {
        byte[] a = new byte[n];
        for (int i = 0; i < n; i++) a[i] = (byte) i;
        return a;
    }

    private static CubeState scramble() {
        return Moves.apply(CubeState.SOLVED,
                List.of(Move.R, Move.U2, Move.F_PRIME, Move.L, Move.D, Move.B2, Move.U));
    }

    // construction

    @Test
    void defaultConstructorIsSolved() {
        assertTrue(new CubeState().isSolved());
        assertTrue(CubeState.SOLVED.isSolved());
    }

    @Test
    void rawConstructorAcceptsIdentityData() {
        CubeState s = new CubeState(ids(8), new byte[8], ids(12), new byte[12]);
        assertEquals(CubeState.SOLVED, s);
    }

    @Test
    void rawConstructorRejectsWrongLengths() {
        assertThrows(IllegalArgumentException.class, () -> new CubeState(new byte[7], new byte[8], ids(12), new byte[12]));
        assertThrows(IllegalArgumentException.class, () -> new CubeState(ids(8), new byte[9], ids(12), new byte[12]));
        assertThrows(IllegalArgumentException.class, () -> new CubeState(ids(8), new byte[8], ids(11), new byte[12]));
        assertThrows(IllegalArgumentException.class, () -> new CubeState(ids(8), new byte[8], ids(12), new byte[13]));
    }

    @Test
    void rawConstructorCopiesItsInput() {
        byte[] cp = ids(8);
        CubeState s = new CubeState(cp, new byte[8], ids(12), new byte[12]);
        cp[0] = 5;   // mutating the caller's array must not affect the state
        assertEquals(CubeState.SOLVED, s);
    }

    @Test
    void copyConstructorIsEqualButIndependent() {
        CubeState original = scramble();
        CubeState copy = new CubeState(original);
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    // multiply

    @Test
    void solvedIsTheIdentity() {
        CubeState s = scramble();
        assertEquals(s, s.multiply(CubeState.SOLVED));
        assertEquals(s, CubeState.SOLVED.multiply(s));
    }

    @Test
    void multiplyDoesNotModifyOperands() {
        CubeState a = scramble();
        CubeState b = Move.R.state();
        CubeState aBefore = new CubeState(a);
        CubeState bBefore = new CubeState(b);
        a.multiply(b);
        assertEquals(aBefore, a);
        assertEquals(bBefore, b);
    }

    @Test
    void multiplyIsAssociative() {
        CubeState a = Move.R.state(), b = Move.U.state(), c = Move.F.state();
        assertEquals(a.multiply(b).multiply(c), a.multiply(b.multiply(c)));
    }

    @Test
    void multiplyIsNotCommutative() {
        assertNotEquals(Move.R.state().multiply(Move.U.state()),
                        Move.U.state().multiply(Move.R.state()));
    }

    @Test
    void multiplyMeansFirstThisThenOther() {
        // R then U, built two ways, must agree with the left-to-right convention in Moves
        assertEquals(Moves.apply(CubeState.SOLVED, List.of(Move.R, Move.U)),
                     Move.R.state().multiply(Move.U.state()));
    }

    // inverse

    @Test
    void inverseOfSolvedIsSolved() {
        assertTrue(CubeState.SOLVED.inverse().isSolved());
    }

    @Test
    void stateTimesInverseIsSolved() {
        CubeState s = scramble();
        assertTrue(s.multiply(s.inverse()).isSolved());
        assertTrue(s.inverse().multiply(s).isSolved());
    }

    @Test
    void inverseOfInverseIsOriginal() {
        CubeState s = scramble();
        assertEquals(s, s.inverse().inverse());
    }

    @Test
    void inverseDoesNotModifyOriginal() {
        CubeState s = scramble();
        CubeState before = new CubeState(s);
        s.inverse();
        assertEquals(before, s);
    }

    // equals / hashCode / isSolved

    @Test
    void equalStatesHaveEqualHashCodes() {
        CubeState a = scramble(), b = scramble();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void differentStatesAreNotEqual() {
        assertNotEquals(CubeState.SOLVED, Move.R.state());
        assertNotEquals(Move.R.state(), Move.R_PRIME.state());
    }

    @Test
    void equalsHandlesNullAndOtherTypes() {
        assertNotEquals(null, CubeState.SOLVED);
        assertNotEquals("not a cube", CubeState.SOLVED);
        assertEquals(CubeState.SOLVED, CubeState.SOLVED);
    }

    @Test
    void isSolvedIsFalseAfterAMove() {
        assertFalse(Move.U.state().isSolved());
        assertFalse(scramble().isSolved());
    }

    @Test
    void toStringMentionsAllFourArrays() {
        String s = CubeState.SOLVED.toString();
        assertTrue(s.contains("cornerPerm") && s.contains("cornerOri")
                && s.contains("edgePerm") && s.contains("edgeOri"));
    }

    // accessors
    
    @Test
    void accessorsReturnCopies() {
        CubeState s = new CubeState();
        s.cornerPerm()[0] = 5;
        assertEquals(CubeState.SOLVED, s);
    }
}