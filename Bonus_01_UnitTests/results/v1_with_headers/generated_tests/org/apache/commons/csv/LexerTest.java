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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;

import org.junit.jupiter.api.Test;

class LexerTest {

    private static CSVFormat.Builder base() {
        return CSVFormat.DEFAULT.builder().setEscape('\\').setCommentMarker('#');
    }

    private static Lexer lexer(final CSVFormat format, final String input) {
        return new Lexer(format, new ExtendedBufferedReader(new StringReader(input)));
    }

    /** Lex everything, producing e.g. "TOKEN[a]|EORECORD[b]|EOF[]". */
    private static String lex(final CSVFormat format, final String input) throws IOException {
        final Lexer l = lexer(format, input);
        final StringBuilder sb = new StringBuilder();
        final Token t = new Token();
        for (int i = 0; i < 100; i++) {
            t.reset();
            l.nextToken(t);
            if (sb.length() > 0) {
                sb.append('|');
            }
            sb.append(t.type).append('[').append(t.content).append(']');
            if (t.isReady) {
                sb.append('R');
            }
            if (t.type == Token.Type.EOF) {
                return sb.toString();
            }
        }
        throw new AssertionError("no EOF: " + sb);
    }

    @Test
    void simpleTokens() throws IOException {
        assertEquals("TOKEN[a]|TOKEN[b]|EORECORD[c]|EOF[]", lex(base().get(), "a,b,c\n"));
    }

    @Test
    void lastTokenWithoutNewlineIsReadyEof() throws IOException {
        assertEquals("TOKEN[a]|EOF[b]R", lex(base().get(), "a,b"));
    }

    @Test
    void emptyInputIsEof() throws IOException {
        assertEquals("EOF[]", lex(base().get(), ""));
    }

    @Test
    void emptyTokens() throws IOException {
        assertEquals("TOKEN[]|TOKEN[]|EORECORD[]|EOF[]", lex(base().get(), ",,\n"));
    }

    @Test
    void trailingDelimiterAtEofGivesEmptyReadyToken() throws IOException {
        assertEquals("TOKEN[a]|EOF[]R", lex(base().get(), "a,"));
    }

    @Test
    void emptyLinesIgnored() throws IOException {
        assertEquals("EORECORD[a]|EORECORD[b]|EOF[]", lex(base().get(), "\n\na\n\r\n\nb\n\n\n"));
    }

    @Test
    void emptyLinesKeptWhenNotIgnored() throws IOException {
        final CSVFormat f = base().setIgnoreEmptyLines(false).get();
        assertEquals("EORECORD[]|EORECORD[a]|EORECORD[]|EOF[]", lex(f, "\na\n\n"));
    }

    @Test
    void onlyEmptyLinesIsEof() throws IOException {
        assertEquals("EOF[]", lex(base().get(), "\n\n\n"));
    }

    @Test
    void crlfAndCrLineEndings() throws IOException {
        assertEquals("EORECORD[a]|EORECORD[b]|EORECORD[c]|EOF[]", lex(base().get(), "a\r\nb\rc\n"));
    }

    @Test
    void firstEolIsRemembered() throws IOException {
        final Lexer crlf = lexer(base().get(), "a\r\nb\n");
        final Token t = new Token();
        assertNull(crlf.getFirstEol());
        crlf.nextToken(t);
        assertEquals("\r\n", crlf.getFirstEol());
        t.reset();
        crlf.nextToken(t);
        assertEquals("\r\n", crlf.getFirstEol());

        final Lexer lf = lexer(base().get(), "a\r\nb\n");
        assertTrue(lf.readEndOfLine('\n'));
        assertEquals("\n", lf.getFirstEol());
        assertTrue(lf.readEndOfLine('\r'));
        assertEquals("\n", lf.getFirstEol());

        final Lexer cr = lexer(base().get(), "x");
        assertTrue(cr.readEndOfLine('\r'));
        assertEquals("\r", cr.getFirstEol());
        assertFalse(lexer(base().get(), "").readEndOfLine('a'));
    }

    @Test
    void readEndOfLineOnNonEolLeavesFirstEolNull() throws IOException {
        final Lexer l = lexer(base().get(), "abc");
        assertFalse(l.readEndOfLine('a'));
        assertNull(l.getFirstEol());
    }

    @Test
    void quotedTokens() throws IOException {
        assertEquals("TOKEN[a,b]|EORECORD[c\nd]|EOF[]", lex(base().get(), "\"a,b\",\"c\nd\"\n"));
    }

    @Test
    void quotedTokenIsMarkedQuoted() throws IOException {
        final Lexer l = lexer(base().get(), "\"a\"");
        final Token t = new Token();
        l.nextToken(t);
        assertTrue(t.isQuoted);
        assertEquals(Token.Type.EOF, t.type);
        assertTrue(t.isReady);
        assertEquals("a", t.content.toString());
    }

    @Test
    void doubledQuoteInsideQuotes() throws IOException {
        assertEquals("EOF[a\"b]R", lex(base().get(), "\"a\"\"b\""));
    }

    @Test
    void quotedTokenFollowedByWhitespaceThenDelimiter() throws IOException {
        assertEquals("TOKEN[a]|EORECORD[b]|EOF[]", lex(base().get(), "\"a\"  ,b\n"));
    }

    @Test
    void quotedTokenFollowedByEol() throws IOException {
        assertEquals("EORECORD[a]|EOF[]", lex(base().get(), "\"a\"\n"));
    }

    @Test
    void garbageAfterClosingQuoteFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(base().get(), "\"a\"x,b"));
        assertEquals("Invalid character between encapsulated token and delimiter at line: 1, position: 4", e.getMessage());
    }

    @Test
    void trailingDataIsAppended() throws IOException {
        final CSVFormat f = base().setTrailingData(true).get();
        assertEquals("TOKEN[axy]|EOF[b]R", lex(f, "\"a\"xy,b"));
    }

    @Test
    void unterminatedQuoteFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(base().get(), "x\n\"abc"));
        assertEquals("(startline 2) EOF reached before encapsulated token finished", e.getMessage());
    }

    @Test
    void unterminatedQuoteWithLenientEof() throws IOException {
        final CSVFormat f = base().setLenientEof(true).get();
        assertEquals("EOF[abc]R", lex(f, "\"abc"));
    }

    @Test
    void escapesInSimpleTokens() throws IOException {
        assertEquals("TOKEN[a,b]|EOF[\r\n\t\b\f]R", lex(base().get(), "a\\,b,\\r\\n\\t\\b\\f"));
    }

    @Test
    void escapedMetaCharacters() throws IOException {
        final Lexer l = lexer(base().get(), "\\\\\\\"\\#");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals("\\\"#", t.content.toString());
        assertTrue(t.isEscaped);
    }

    @Test
    void escapedControlCharactersAreKept() throws IOException {
        assertEquals("EOF[\r\n\f\t\b]R", lex(base().get(), "\\\r\\\n\\\f\\\t\\\b"));
    }

    @Test
    void unknownEscapeKeepsEscapeAndChar() throws IOException {
        final Lexer l = lexer(base().get(), "a\\qb");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals("a\\qb", t.content.toString());
        assertFalse(t.isEscaped);
    }

    @Test
    void escapeAtEofFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(base().get(), "a\\"));
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void escapesInsideQuotes() throws IOException {
        assertEquals("EOF[a\"b\n]R", lex(base().get(), "\"a\\\"b\\n\""));
    }

    @Test
    void escapedMultiCharDelimiter() throws IOException {
        final CSVFormat f = base().setDelimiter("||").get();
        final Lexer l = lexer(f, "a\\|\\|b||c");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals("a||b", t.content.toString());
        assertTrue(t.isEscaped);
        assertEquals(Token.Type.TOKEN, t.type);
    }

    @Test
    void escapedSingleDelimiterCharOfMultiCharDelimiter() throws IOException {
        final CSVFormat f = base().setDelimiter("||").get();
        assertEquals("EOF[a|b]R", lex(f, "a\\|b"));
    }

    @Test
    void commentLines() throws IOException {
        assertEquals("COMMENT[hello]|EORECORD[a]|EOF[]", lex(base().get(), "#  hello  \na\n"));
    }

    @Test
    void commentAtEndOfInputWithoutNewline() throws IOException {
        assertEquals("COMMENT[x]|EOF[]", lex(base().get(), "#x"));
    }

    @Test
    void commentMarkerNotAtLineStartIsData() throws IOException {
        assertEquals("EOF[a#b]R", lex(base().get(), "a#b"));
    }

    @Test
    void commentMarkerAfterTokenOnSameLineIsData() throws IOException {
        assertEquals("TOKEN[a]|EOF[#b]R", lex(base().get(), "a,#b"));
    }

    @Test
    void commentsDisabledByDefault() throws IOException {
        assertEquals("EOF[#a]R", lex(CSVFormat.DEFAULT, "#a"));
    }

    @Test
    void ignoreSurroundingSpaces() throws IOException {
        final CSVFormat f = base().setIgnoreSurroundingSpaces(true).get();
        assertEquals("TOKEN[a b]|TOKEN[c]|TOKEN[]|EORECORD[]|EOF[]", lex(f, "  a b  ,\tc ,   ,  \n"));
    }

    @Test
    void surroundingSpacesKeptByDefault() throws IOException {
        assertEquals("TOKEN[ a ]|EOF[ b ]R", lex(base().get(), " a , b "));
    }

    @Test
    void surroundingSpacesWithMultiCharDelimiter() throws IOException {
        final CSVFormat f = base().setIgnoreSurroundingSpaces(true).setDelimiter("||").get();
        assertEquals("TOKEN[a]|TOKEN[]|EOF[b]R", lex(f, " a ||  ||b"));
    }

    @Test
    void ignoreSurroundingSpacesAroundQuotes() throws IOException {
        final CSVFormat f = base().setIgnoreSurroundingSpaces(true).get();
        assertEquals("TOKEN[a ]|EOF[b]R", lex(f, "  \"a \"  ,  b"));
    }

    @Test
    void multiCharDelimiter() throws IOException {
        final CSVFormat f = base().setDelimiter("::").get();
        assertEquals("TOKEN[a]|TOKEN[b:c]|EORECORD[d]|EOF[]", lex(f, "a::b:c::d\n"));
    }

    @Test
    void multiCharDelimiterPartialMatchAtEof() throws IOException {
        final CSVFormat f = base().setDelimiter("::").get();
        assertEquals("EOF[a:]R", lex(f, "a:"));
    }

    @Test
    void isDelimiterSingleChar() throws IOException {
        final Lexer l = lexer(base().get(), "");
        assertTrue(l.isDelimiter(','));
        assertFalse(l.isDelimiter('x'));
    }

    @Test
    void isDelimiterMultiChar() throws IOException {
        final Lexer l = lexer(base().setDelimiter("ab").get(), "bz");
        assertTrue(l.isDelimiter('a'));
        final Lexer l2 = lexer(base().setDelimiter("ab").get(), "z");
        assertFalse(l2.isDelimiter('a'));
        assertFalse(l2.isDelimiter('q'));
    }

    @Test
    void isDelimiterMultiCharWithShortInput() throws IOException {
        final Lexer l = lexer(base().setDelimiter("abc").get(), "b");
        assertFalse(l.isDelimiter('a'));
    }

    @Test
    void predicates() throws IOException {
        final Lexer l = lexer(base().get(), "");
        assertTrue(l.isEscape('\\'));
        assertFalse(l.isEscape('x'));
        assertTrue(l.isQuoteChar('"'));
        assertFalse(l.isQuoteChar('x'));
        assertTrue(l.isCommentStart('#'));
        assertFalse(l.isCommentStart('x'));
        assertTrue(l.isEndOfFile(-1));
        assertFalse(l.isEndOfFile(0));
        assertTrue(l.isStartOfLine('\n'));
        assertTrue(l.isStartOfLine('\r'));
        assertTrue(l.isStartOfLine(Constants.UNDEFINED));
        assertFalse(l.isStartOfLine('a'));
        assertFalse(l.isStartOfLine(-1));
    }

    @Test
    void disabledCharactersNeverMatch() {
        final Lexer l = lexer(CSVFormat.DEFAULT.builder().setQuote((Character) null).get(), "");
        assertFalse(l.isEscape('x'));
        assertFalse(l.isQuoteChar('"'));
        assertFalse(l.isCommentStart('#'));
        assertFalse(l.isEscape(Constants.UNDEFINED + 1));
        assertTrue(l.isEscape(Constants.UNDEFINED));
    }

    @Test
    void readEscapeValues() throws IOException {
        assertEquals('\r', lexer(base().get(), "r").readEscape());
        assertEquals('\n', lexer(base().get(), "n").readEscape());
        assertEquals('\t', lexer(base().get(), "t").readEscape());
        assertEquals('\b', lexer(base().get(), "b").readEscape());
        assertEquals('\f', lexer(base().get(), "f").readEscape());
        assertEquals('\\', lexer(base().get(), "\\").readEscape());
        assertEquals(-1, lexer(base().get(), "z").readEscape());
        assertEquals(',', lexer(base().get(), ",").readEscape());
        assertThrows(CSVException.class, () -> lexer(base().get(), "").readEscape());
    }

    @Test
    void isEscapeDelimiterSingleChar() throws IOException {
        assertTrue(lexer(base().get(), ",x").isEscapeDelimiter());
        assertFalse(lexer(base().get(), "x,").isEscapeDelimiter());
    }

    @Test
    void isEscapeDelimiterMultiChar() throws IOException {
        final CSVFormat f = base().setDelimiter("||").get();
        assertTrue(lexer(f, "|\\|x").isEscapeDelimiter());
        assertFalse(lexer(f, "|x|").isEscapeDelimiter());
        assertFalse(lexer(f, "||").isEscapeDelimiter());
        assertFalse(lexer(f, "x\\|").isEscapeDelimiter());
    }

    @Test
    void trimTrailingSpaces() {
        final Lexer l = lexer(base().get(), "");
        StringBuilder sb = new StringBuilder("a b \t\n ");
        l.trimTrailingSpaces(sb);
        assertEquals("a b", sb.toString());
        sb = new StringBuilder("   ");
        l.trimTrailingSpaces(sb);
        assertEquals("", sb.toString());
        sb = new StringBuilder("ab");
        l.trimTrailingSpaces(sb);
        assertEquals("ab", sb.toString());
        sb = new StringBuilder();
        l.trimTrailingSpaces(sb);
        assertEquals("", sb.toString());
    }

    @Test
    void ignoreSurroundingSpacesTrimsSimpleTokenEnd() throws IOException {
        final CSVFormat f = base().setIgnoreSurroundingSpaces(true).get();
        assertEquals("EOF[a]R", lex(f, "a   "));
    }

    @Test
    void positionLineAndClose() throws IOException {
        final Lexer l = lexer(base().get(), "ab\ncd");
        final Token t = new Token();
        assertEquals(0, l.getCharacterPosition());
        l.nextToken(t);
        assertEquals(3, l.getCharacterPosition());
        assertEquals(1, l.getCurrentLineNumber());
        assertEquals(0, l.getBytesRead());
        assertFalse(l.isClosed());
        l.close();
        assertTrue(l.isClosed());
    }

    @Test
    void escapeEscapesSimpleDelimiterToken() throws IOException {
        final Lexer l = lexer(base().get(), "\\,");
        final Token t = new Token();
        l.nextToken(t);
        assertEquals(",", t.content.toString());
        assertTrue(t.isEscaped);
    }

    @Test
    void emptyLineAfterCommentIsIgnored() throws IOException {
        assertEquals("COMMENT[c]|EORECORD[a]|EOF[]", lex(base().get(), "#c\n\na\n"));
    }

    @Test
    void whitespaceDelimiterWithIgnoreSurroundingSpaces() throws IOException {
        final CSVFormat f = CSVFormat.TDF;
        assertEquals("TOKEN[a]|TOKEN[]|EOF[b]R", lex(f, "a\t\tb"));
    }

    @Test
    void lonelyCommentMarkerIsEof() throws IOException {
        assertEquals("EOF[]", lex(base().get(), "#"));
    }
}
