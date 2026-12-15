package com.cayley.cube.notation;

import static org.junit.jupiter.api.Assertions.*;

import com.cayley.cube.Move;
import java.util.List;
import org.junit.jupiter.api.Test;

class MoveFormatterTest {

    @Test
    void emptyListFormatsToEmptyString() {
        assertEquals("", MoveFormatter.format(List.of()));
    }

    @Test
    void singleMoveHasNoSeparators() {
        assertEquals("R", MoveFormatter.format(List.of(Move.R)));
        assertEquals("U'", MoveFormatter.format(List.of(Move.U_PRIME)));
    }

    @Test
    void multipleMovesAreSeparatedBySingleSpaces() {
        assertEquals("R U R' U2", MoveFormatter.format(List.of(Move.R, Move.U, Move.R_PRIME, Move.U2)));
    }

    @Test
    void noLeadingOrTrailingWhitespace() {
        String s = MoveFormatter.format(List.of(Move.F, Move.B2));
        assertEquals(s.strip(), s);
    }

    @Test
    void formatsAllEighteenMoves() {
        String expected = "U U2 U' R R2 R' F F2 F' D D2 D' L L2 L' B B2 B'";
        assertEquals(expected, MoveFormatter.format(List.of(Move.values())));
    }
}