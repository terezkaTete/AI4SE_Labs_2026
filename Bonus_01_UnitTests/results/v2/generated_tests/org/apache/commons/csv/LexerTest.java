/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.commons.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class LexerTest {

    private static final CSVFormat BASE = CSVFormat.DEFAULT.builder().setEscape('\\').setCommentMarker('#').get();

    private static Lexer lexer(final CSVFormat f, final String s) {
        return new Lexer(f, new ExtendedBufferedReader(new StringReader(s)));
    }

    /** Lexes all tokens until EOF; returns e.g. "T[a]|R[b]|E[]". */
    private static String lex(final CSVFormat f, final String s) throws IOException {
        final Lexer l = lexer(f, s);
        final StringBuilder sb = new StringBuilder();
        final Token t = new Token();
        for (int i = 0; i < 100; i++) {
            t.reset();
            l.nextToken(t);
            if (sb.length() > 0) {
                sb.append('|');
            }
            final String code;
            switch (t.type) {
            case TOKEN:
                code = "T";
                break;
            case EORECORD:
                code = "R";
                break;
            case EOF:
                code = t.isReady ? "F" : "E";
                break;
            case COMMENT:
                code = "C";
                break;
            default:
                code = "I";
                break;
            }
            sb.append(code).append('[').append(t.content).append(']');
            if (t.type == Token.Type.EOF) {
                break;
            }
        }
        return sb.toString();
    }

    @Test
    void simpleTokens() throws IOException {
        assertEquals("T[a]|T[b]|F[c]", lex(BASE, "a,b,c"));
        assertEquals("T[a]|R[b]|T[c]|F[d]", lex(BASE, "a,b\nc,d"));
        assertEquals("T[a]|R[b]|E[]", lex(BASE, "a,b\n"));
        assertEquals("T[a]|R[b]|E[]", lex(BASE, "a,b\r\n"));
        assertEquals("T[a]|R[b]|E[]", lex(BASE, "a,b\r"));
    }

    @Test
    void emptyInput() throws IOException {
        assertEquals("E[]", lex(BASE, ""));
    }

    @Test
    void emptyTokens() throws IOException {
        assertEquals("T[]|T[]|F[]", lex(BASE, ",,"));
        assertEquals("T[]|R[]|E[]", lex(BASE, ",\n"));
    }

    @Test
    void emptyLinesIgnored() throws IOException {
        assertEquals("R[a]|F[b]", lex(BASE, "\n\na\n\n\nb"));
        assertEquals("R[a]|E[]", lex(BASE, "a\n\n\n"));
    }

    @Test
    void emptyLinesKept() throws IOException {
        final CSVFormat f = BASE.builder().setIgnoreEmptyLines(false).get();
        assertEquals("R[]|R[a]|R[]|E[]", lex(f, "\na\n\n"));
    }

    @Test
    void quotedTokens() throws IOException {
        assertEquals("T[a,b]|R[c\nd]|E[]", lex(BASE, "\"a,b\",\"c\nd\"\n"));
        assertEquals("F[x\"y]", lex(BASE, "\"x\"\"y\""));
        assertEquals("F[]", lex(BASE, "\"\""));
        assertEquals("T[a]|F[ \"b\"  ]", lex(BASE, "\"a\" , \"b\"  "));
    }

    @Test
    void quotedTokenFlagsAndEol() throws IOException {
        final Lexer l = lexer(BASE, "\"a\"\r\nb");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals(Token.Type.EORECORD, t.type);
        assertTrue(t.isQuoted);
        assertEquals("\r\n", l.getFirstEol());
    }

    @Test
    void invalidCharAfterQuote() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(BASE, "\"a\"x,b"));
        assertTrue(e.getMessage().startsWith("Invalid character between encapsulated token and delimiter at line: 1, position: "), e.getMessage());
    }

    @Test
    void trailingDataAllowed() throws IOException {
        final CSVFormat f = BASE.builder().setTrailingData(true).get();
        assertEquals("T[axy]|F[b]", lex(f, "\"a\"xy,b"));
    }

    @Test
    void eofInsideQuote() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(BASE, "a,\n\"abc"));
        assertEquals("(startline 2) EOF reached before encapsulated token finished", e.getMessage());
    }

    @Test
    void lenientEofInsideQuote() throws IOException {
        final CSVFormat f = BASE.builder().setLenientEof(true).get();
        assertEquals("F[abc]", lex(f, "\"abc"));
    }

    @Test
    void escapesInSimpleToken() throws IOException {
        assertEquals("F[a,b]", lex(BASE, "a\\,b"));
        assertEquals("F[a\nb]", lex(BASE, "a\\nb"));
        assertEquals("F[a\rb]", lex(BASE, "a\\rb"));
        assertEquals("F[a\tb]", lex(BASE, "a\\tb"));
        assertEquals("F[a\bb]", lex(BASE, "a\\bb"));
        assertEquals("F[a\fb]", lex(BASE, "a\\fb"));
        assertEquals("F[a\\b]", lex(BASE, "a\\\\b"));
        assertEquals("F[a\"b]", lex(BASE, "a\\\"b"));
        assertEquals("F[a#b]", lex(BASE, "a\\#b"));
        assertEquals("F[a\nb]", lex(BASE, "a\\\nb"));
        assertEquals("F[a\rb]", lex(BASE, "a\\\rb"));
        assertEquals("F[a\tb]", lex(BASE, "a\\\tb"));
        assertEquals("F[a\bb]", lex(BASE, "a\\\bb"));
        assertEquals("F[a\fb]", lex(BASE, "a\\\fb"));
    }

    @Test
    void unknownEscapeIsKeptVerbatim() throws IOException {
        assertEquals("F[a\\xb]", lex(BASE, "a\\xb"));
    }

    @Test
    void escapeAtEofFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(BASE, "a\\"));
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void escapesInsideQuotes() throws IOException {
        assertEquals("F[a\"b]", lex(BASE, "\"a\\\"b\""));
        assertEquals("F[a\nb]", lex(BASE, "\"a\\nb\""));
    }

    @Test
    void escapeFlagSet() throws IOException {
        final Lexer l = lexer(BASE, "a\\nb");
        final Token t = new Token();
        l.nextToken(t);
        assertTrue(t.isEscaped);
        final Lexer l2 = lexer(BASE, "a\\xb");
        final Token t2 = new Token();
        l2.nextToken(t2);
        assertFalse(t2.isEscaped);
    }

    @Test
    void comments() throws IOException {
        assertEquals("C[hello]|F[a]", lex(BASE, "# hello \na"));
        assertEquals("T[a]|R[b]|C[c d]|E[]", lex(BASE, "a,b\n#c d\n"));
        assertEquals("T[a#b]|F[c]", lex(BASE, "a#b,c"));
        assertEquals("E[]", lex(BASE, "#"));
        assertEquals("C[x]|E[]", lex(BASE, "#x"));
    }

    @Test
    void commentNotAtLineStartIsData() throws IOException {
        assertEquals("T[a]|F[#b]", lex(BASE, "a,#b"));
    }

    @Test
    void commentMarkerDisabled() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals("F[#x]", lex(f, "#x"));
    }

    @Test
    void ignoreSurroundingSpaces() throws IOException {
        final CSVFormat f = BASE.builder().setIgnoreSurroundingSpaces(true).get();
        assertEquals("T[a]|T[b]|F[c d]", lex(f, "  a  ,\t b,c d \t"));
        assertEquals("T[]|F[x]", lex(f, "   ,x"));
        assertEquals("T[a b]|F[c]", lex(f, " \"a b\" , c"));
    }

    @Test
    void keepSurroundingSpaces() throws IOException {
        assertEquals("T[ a ]|F[ b]", lex(BASE, " a , b"));
    }

    @Test
    void multiCharDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("||").setEscape('\\').get();
        assertEquals("T[a]|T[b|c]|F[d]", lex(f, "a||b|c||d"));
        assertEquals("T[a]|T[]|F[b]", lex(f, "a||||b"));
        assertEquals("F[a|]", lex(f, "a|"));
        assertEquals("T[a||b]|F[c]", lex(f, "a\\|\\|b||c"));
        assertEquals("T[a|b]|F[c]", lex(f, "a\\|b||c"));
    }

    @Test
    void multiCharDelimiterWithSpaces() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("||").setIgnoreSurroundingSpaces(true).get();
        assertEquals("T[a]|F[b]", lex(f, "a ||  b"));
    }

    @Test
    void multiCharDelimiterWithWhitespaceDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("  ").setIgnoreSurroundingSpaces(true).get();
        assertEquals("T[a]|F[b]", lex(f, "a  b"));
    }

    @Test
    void delimiterAtEndOfInput() throws IOException {
        assertEquals("T[a]|F[]", lex(BASE, "a,"));
        assertEquals("T[a]|T[]|F[]", lex(BASE, "a,,"));
    }

    @Test
    void isDelimiterAtEofForMultiChar() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("ab").get();
        final Lexer l = lexer(f, "a");
        assertTrue(l.isDelimiter('a') == false);
        final Lexer l2 = lexer(f, "b");
        assertTrue(l2.isDelimiter('a'));
    }

    @Test
    void firstEolDetection() throws IOException {
        final Lexer l = lexer(BASE, "a\nb\r\n");
        assertNull(l.getFirstEol());
        final Token t = new Token();
        l.nextToken(t);
        assertEquals("\n", l.getFirstEol());
        final Lexer l2 = lexer(BASE, "a\rb\n");
        t.reset();
        l2.nextToken(t);
        assertEquals("\r", l2.getFirstEol());
        final Lexer l3 = lexer(BASE, "a\r\nb\n");
        t.reset();
        l3.nextToken(t);
        assertEquals("\r\n", l3.getFirstEol());
    }

    @Test
    void predicates() throws IOException {
        final Lexer l = lexer(BASE, "");
        assertTrue(l.isCommentStart('#'));
        assertFalse(l.isCommentStart('x'));
        assertTrue(l.isEscape('\\'));
        assertFalse(l.isEscape('x'));
        assertTrue(l.isQuoteChar('"'));
        assertFalse(l.isQuoteChar('x'));
        assertTrue(l.isEndOfFile(-1));
        assertFalse(l.isEndOfFile('a'));
        assertTrue(l.isStartOfLine('\n'));
        assertTrue(l.isStartOfLine('\r'));
        assertTrue(l.isStartOfLine(Constants.UNDEFINED));
        assertFalse(l.isStartOfLine('a'));
        assertTrue(l.isDelimiter(','));
        assertFalse(l.isDelimiter(';'));
    }

    @Test
    void disabledMetaCharsNeverMatchRegularChars() throws IOException {
        final Lexer l = lexer(CSVFormat.DEFAULT.builder().setQuote(null).get(), "");
        assertFalse(l.isQuoteChar('"'));
        assertFalse(l.isEscape('\\'));
        assertFalse(l.isCommentStart('#'));
        assertFalse(l.isQuoteChar(0));
    }

    @Test
    void readEndOfLine() throws IOException {
        final Lexer l = lexer(BASE, "\nx");
        assertTrue(l.readEndOfLine('\r'));
        assertFalse(l.readEndOfLine('a'));
        assertTrue(l.readEndOfLine('\n'));
    }

    @Test
    void readEscape() throws IOException {
        assertEquals('\n', lexer(BASE, "n").readEscape());
        assertEquals('\r', lexer(BASE, "r").readEscape());
        assertEquals('\t', lexer(BASE, "t").readEscape());
        assertEquals('\b', lexer(BASE, "b").readEscape());
        assertEquals('\f', lexer(BASE, "f").readEscape());
        assertEquals(',', lexer(BASE, ",").readEscape());
        assertEquals(-1, lexer(BASE, "z").readEscape());
        assertThrows(CSVException.class, () -> lexer(BASE, "").readEscape());
    }

    @Test
    void trimTrailingSpaces() throws IOException {
        final Lexer l = lexer(BASE, "");
        StringBuilder sb = new StringBuilder("ab \t\n");
        l.trimTrailingSpaces(sb);
        assertEquals("ab", sb.toString());
        sb = new StringBuilder("   ");
        l.trimTrailingSpaces(sb);
        assertEquals("", sb.toString());
        sb = new StringBuilder("a b");
        l.trimTrailingSpaces(sb);
        assertEquals("a b", sb.toString());
        sb = new StringBuilder();
        l.trimTrailingSpaces(sb);
        assertEquals("", sb.toString());
    }

    @Test
    void positionsAndClose() throws IOException {
        final Lexer l = lexer(BASE, "ab,c\nd");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals(3, l.getCharacterPosition());
        assertEquals(1, l.getCurrentLineNumber());
        assertEquals(0, l.getBytesRead());
        assertFalse(l.isClosed());
        l.close();
        assertTrue(l.isClosed());
    }

    @Test
    void escapedMultiCharDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("ab").setEscape('\\').get();
        assertEquals("F[xabz]", lex(f, "x\\a\\bz"));
        assertTrue(lexer(f, "a\\bz").isEscapeDelimiter());
    }

    @Test
    void isEscapeDelimiter() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setDelimiter("ab").setEscape('\\').get();
        assertTrue(lexer(f, "a\\b").isEscapeDelimiter());
        assertFalse(lexer(f, "a\\c").isEscapeDelimiter());
        assertFalse(lexer(f, "axb").isEscapeDelimiter());
        assertFalse(lexer(f, "x\\b").isEscapeDelimiter());
        assertFalse(lexer(f, "a").isEscapeDelimiter());
    }

    @Test
    void whitespaceDelimiterWithIgnoreSurroundingSpaces() throws IOException {
        assertEquals("T[a]|T[]|F[b]", lex(CSVFormat.TDF, "a\t\tb"));
    }

    @Test
    void nextTokenReturnsTheGivenToken() throws IOException {
        final String[] inputs = {"", "\n\n", "a", "a,", "#c\n", "\"q\"", "\"q\",", "\"q\"\n", "\"q", "x\ny"};
        for (final String in : inputs) {
            final CSVFormat f = BASE.builder().setLenientEof(true).get();
            final Lexer l = lexer(f, in);
            for (int i = 0; i < 4; i++) {
                final Token t = new Token();
                assertSame(t, l.nextToken(t), in);
            }
        }
    }
}
