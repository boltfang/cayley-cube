package com.cayley.cube.notation;

import static org.junit.jupiter.api.Assertions.*;

import com.cayley.cube.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoveParserTest {

    // valid input

    @Test
    void parsesAStandardSequence() {
        assertEquals(List.of(Move.R, Move.U, Move.R_PRIME, Move.U2), MoveParser.parse("R U R' U2"));
    }

    @Test
    void parsesEveryFaceAndTurnCount() {
        for (Move m : Move.values()) {
            assertEquals(List.of(m), MoveParser.parse(m.notation()), m.toString());
        }
    }

    @Test
    void parsesSingleMoves() {
        assertEquals(List.of(Move.R), MoveParser.parse("R"));
        assertEquals(List.of(Move.U2), MoveParser.parse("U2"));
        assertEquals(List.of(Move.F_PRIME), MoveParser.parse("F'"));
    }

    @Test
    void emptyAndWhitespaceOnlyInputGiveEmptyList() {
        assertTrue(MoveParser.parse("").isEmpty());
        assertTrue(MoveParser.parse("   ").isEmpty());
        assertTrue(MoveParser.parse("\t\n ").isEmpty());
    }

    @Test
    void toleratesExtraWhitespace() {
        List<Move> expected = List.of(Move.R, Move.U, Move.F);
        assertEquals(expected, MoveParser.parse("  R   U\tF \n"));
    }

    @Test
    void lowercaseLettersAreAccepted() {
        assertEquals(List.of(Move.R, Move.U2, Move.F_PRIME), MoveParser.parse("r u2 f'"));
    }

    @Test
    void lenientHalfTurnVariants() {
        assertEquals(List.of(Move.U2), MoveParser.parse("U2'"));
        assertEquals(List.of(Move.U2), MoveParser.parse("U'2"));
    }

    @Test
    void resultIsUnmodifiable() {
        List<Move> result = MoveParser.parse("R U");
        assertThrows(UnsupportedOperationException.class, () -> result.add(Move.F));
    }

    // invalid input

    @Test
    void nullInputThrows() {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"X", "M", "x", "E", "S", "Rw", "R3", "R0", "R''", "R2''", "R22", "'", "2", "RR", "R-", "Q"})
    void invalidTokensThrowAndNameTheToken(String token) {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(token));
        assertTrue(ex.getMessage().contains(token), "message should contain '" + token + "' but was: " + ex.getMessage());
    }

    @Test
    void errorPointsAtTheBadTokenInALongerScramble() {
        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("R U R3 F"));
        assertTrue(ex.getMessage().contains("R3"));
    }

    @Test
    void oneBadTokenRejectsTheWholeScramble() {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("R U X F"));
    }

    @Test
    void movesWithoutSpacesAreRejected() {
        // "RU" is read as face R with suffix "U", which is invalid
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse("RU"));
    }

    // round trips with the formatter

    @Test
    void parseThenFormatRoundTrips() {
        String s = "R U R' U' F2 D L' B2";
        assertEquals(s, MoveFormatter.format(MoveParser.parse(s)));
    }

    @Test
    void formatThenParseRoundTripsForRandomSequences() {
        Random rng = new Random(2024);   // fixed seed: failures are reproducible
        Move[] all = Move.values();
        for (int trial = 0; trial < 200; trial++) {
            int len = 1 + rng.nextInt(30);
            List<Move> seq = new ArrayList<>();
            for (int i = 0; i < len; i++) seq.add(all[rng.nextInt(all.length)]);
            assertEquals(seq, MoveParser.parse(MoveFormatter.format(seq)), "failed for " + seq);
        }
    }

    @Test
    void formattingNormalizesMessyInput() {
        assertEquals("R U2", MoveFormatter.format(MoveParser.parse("r  u2'")));
    }
}