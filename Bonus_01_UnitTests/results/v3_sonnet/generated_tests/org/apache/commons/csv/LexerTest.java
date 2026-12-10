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
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class LexerTest {

    private static Lexer lexer(final CSVFormat format, final String input) {
        return new Lexer(format, new ExtendedBufferedReader(new StringReader(input)));
    }

    /** Lex everything: "TYPE[content]" with flags q (quoted), e (escaped), r (ready). */
    private static List<String> lex(final CSVFormat format, final String input) throws IOException {
        final Lexer l = lexer(format, input);
        final List<String> out = new ArrayList<>();
        final Token t = new Token();
        for (int i = 0; i < 50; i++) {
            t.reset();
            assertSame(t, l.nextToken(t));
            out.add(t.type + "[" + t.content + "]" + (t.isQuoted ? "q" : "") + (t.isEscaped ? "e" : "") + (t.isReady ? "r" : ""));
            if (t.type == Token.Type.EOF) {
                break;
            }
        }
        return out;
    }

    private static final CSVFormat F = CSVFormat.DEFAULT.builder().setIgnoreEmptyLines(false).get();

    @Test
    void simpleTokens() throws IOException {
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "TOKEN[b]", "EOF[c]r"), lex(F, "a,b,c"));
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "EORECORD[b]", "EOF[c]r"), lex(F, "a,b\nc"));
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "EORECORD[b]", "EOF[c]r"), lex(F, "a,b\rc"));
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "EORECORD[b]", "EOF[c]r"), lex(F, "a,b\r\nc"));
    }

    @Test
    void emptyTokens() throws IOException {
        assertEquals(java.util.Arrays.asList("TOKEN[]", "TOKEN[]", "EOF[]r"), lex(F, ",,"));
        assertEquals(java.util.Arrays.asList("EOF[]"), lex(F, ""));
        assertEquals(java.util.Arrays.asList("EORECORD[]", "EOF[]"), lex(F, "\n"));
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "EOF[]r"), lex(F, "a,"));
    }

    @Test
    void endsWithEol() throws IOException {
        assertEquals(java.util.Arrays.asList("EORECORD[a]", "EOF[]"), lex(F, "a\n"));
        assertEquals(java.util.Arrays.asList("EORECORD[a]", "EOF[]"), lex(F, "a\r\n"));
    }

    @Test
    void emptyLinesIgnored() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT;
        assertEquals(java.util.Arrays.asList("EORECORD[a]", "EOF[]"), lex(f, "\n\na\n\n"));
        assertEquals(java.util.Arrays.asList("EOF[]"), lex(f, "\n\n"));
        assertEquals(java.util.Arrays.asList("EORECORD[a]", "EORECORD[b]", "EOF[]"), lex(f, "a\n\n\r\nb\n"));
    }

    @Test
    void emptyLinesKept() throws IOException {
        assertEquals(java.util.Arrays.asList("EORECORD[]", "EORECORD[]", "EORECORD[a]", "EOF[]"), lex(F, "\n\r\na\n"));
    }

    @Test
    void quotedTokens() throws IOException {
        assertEquals(java.util.Arrays.asList("TOKEN[a,b]q", "EORECORD[c\nd]q", "EOF[e]qr"), lex(F, "\"a,b\",\"c\nd\"\n\"e\""));
        assertEquals(java.util.Arrays.asList("EOF[]qr"), lex(F, "\"\""));
        assertEquals(java.util.Arrays.asList("EOF[a\"b]qr"), lex(F, "\"a\"\"b\""));
        assertEquals(java.util.Arrays.asList("EOF[\"]qr"), lex(F, "\"\"\"\""));
    }

    @Test
    void quotedTokenFollowedByWhitespace() throws IOException {
        assertEquals(java.util.Arrays.asList("TOKEN[a]q", "EORECORD[b]q", "EOF[]"), lex(F, "\"a\" ,\"b\"\t\n"));
    }

    @Test
    void quotedTokenWithGarbageFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(F, "\"a\"x,b"));
        assertTrue(e.getMessage().startsWith("Invalid character between encapsulated token and delimiter at line: 1, position: "), e.getMessage());
    }

    @Test
    void trailingDataAppended() throws IOException {
        final CSVFormat f = F.builder().setTrailingData(true).get();
        assertEquals(java.util.Arrays.asList("TOKEN[axy]q", "EOF[b]r"), lex(f, "\"a\"xy,b"));
    }

    @Test
    void unterminatedQuoteFails() {
        final CSVException e = assertThrows(CSVException.class, () -> lex(F, "a\n\"abc"));
        assertEquals("(startline 2) EOF reached before encapsulated token finished", e.getMessage());
    }

    @Test
    void unterminatedQuoteLenient() throws IOException {
        final CSVFormat f = F.builder().setLenientEof(true).get();
        assertEquals(java.util.Arrays.asList("EOF[abc]qr"), lex(f, "\"abc"));
    }

    @Test
    void escapes() throws IOException {
        final CSVFormat f = F.builder().setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("TOKEN[a,b]e", "TOKEN[\n\r\t\b\f]e", "EOF[\\]er"), lex(f, "a\\,b,\\n\\r\\t\\b\\f,\\\\"));
    }

    @Test
    void escapeRawControlCharacters() throws IOException {
        final CSVFormat f = F.builder().setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("TOKEN[\r]e", "TOKEN[\n]e", "TOKEN[\u000c]e", "TOKEN[\t]e", "EOF[\b]er"), lex(f, "\\\r,\\\n,\\\f,\\\t,\\\b"));
    }

    @Test
    void unknownEscapeKeepsBoth() throws IOException {
        final CSVFormat f = F.builder().setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("EOF[\\x]r"), lex(f, "\\x"));
    }

    @Test
    void escapeAtEofFails() {
        final CSVFormat f = F.builder().setEscape('\\').get();
        final CSVException e = assertThrows(CSVException.class, () -> lex(f, "a\\"));
        assertEquals("EOF while processing escape sequence", e.getMessage());
    }

    @Test
    void escapeInsideQuotes() throws IOException {
        final CSVFormat f = F.builder().setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("EOF[a\"b]qer"), lex(f, "\"a\\\"b\""));
    }

    @Test
    void escapeQuoteAndCommentMetaCharacters() throws IOException {
        final CSVFormat f = F.builder().setEscape('\\').setCommentMarker('#').get();
        assertEquals(java.util.Arrays.asList("TOKEN[\"]e", "EOF[#]er"), lex(f, "\\\",\\#"));
    }

    @Test
    void ignoreSurroundingSpaces() throws IOException {
        final CSVFormat f = F.builder().setIgnoreSurroundingSpaces(true).get();
        assertEquals(java.util.Arrays.asList("TOKEN[a b]", "TOKEN[]", "TOKEN[c]q", "EORECORD[]", "EOF[]"), lex(f, "  a b  ,   ,  \"c\"  ,  \n"));
    }

    @Test
    void ignoreSurroundingSpacesOnlySpacesToEof() throws IOException {
        final CSVFormat f = F.builder().setIgnoreSurroundingSpaces(true).get();
        assertEquals(java.util.Arrays.asList("EORECORD[]", "EOF[]"), lex(f, "   \n"));
    }

    @Test
    void keepSurroundingSpaces() throws IOException {
        assertEquals(java.util.Arrays.asList("TOKEN[  a b  ]", "EOF[ ]r"), lex(F, "  a b  , "));
    }

    @Test
    void comments() throws IOException {
        final CSVFormat f = F.builder().setCommentMarker('#').get();
        assertEquals(java.util.Arrays.asList("COMMENT[hello]", "EORECORD[a]", "COMMENT[x]", "EOF[]"), lex(f, "#  hello \na\n#x"));
        assertEquals(java.util.Arrays.asList("TOKEN[a#b]", "EOF[#c]r"), lex(f, "a#b,#c"));
        assertEquals(java.util.Arrays.asList("EOF[]"), lex(f, "#"));
    }

    @Test
    void commentAfterEmptyLine() throws IOException {
        final CSVFormat f = CSVFormat.DEFAULT.builder().setCommentMarker('#').get();
        assertEquals(java.util.Arrays.asList("COMMENT[c]", "EOF[]"), lex(f, "\n#c"));
    }

    @Test
    void multiCharDelimiter() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("||").get();
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "TOKEN[b|c]", "TOKEN[]", "EOF[d]r"), lex(f, "a||b|c||||d"));
        assertEquals(java.util.Arrays.asList("TOKEN[a]q", "EOF[b]r"), lex(f, "\"a\"||b"));
    }

    @Test
    void multiCharDelimiterWithIgnoredSpaces() throws IOException {
        final CSVFormat f = F.builder().setDelimiter(" |").setIgnoreSurroundingSpaces(true).get();
        assertEquals(java.util.Arrays.asList("TOKEN[a]", "TOKEN[]", "EOF[b]r"), lex(f, "a | |b"));
    }

    @Test
    void multiCharDelimiterAtEof() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("||").get();
        assertEquals(java.util.Arrays.asList("EOF[a|]r"), lex(f, "a|"));
    }

    @Test
    void escapedMultiCharDelimiter() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("||").setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("TOKEN[a||b]e", "EOF[c]r"), lex(f, "a\\|\\|b||c"));
    }

    @Test
    void escapedDelimiterPrefixOnly() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("||").setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("EOF[a|]er"), lex(f, "a\\|"));
    }

    @Test
    void escapedDelimiterMismatch() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("|:").setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("EOF[a|x]er"), lex(f, "a\\|x"));
    }

    @Test
    void isDelimiterDirect() throws IOException {
        final Lexer l = lexer(CSVFormat.DEFAULT, "");
        assertTrue(l.isDelimiter(','));
        assertFalse(l.isDelimiter('x'));
    }

    @Test
    void predicates() throws IOException {
        final Lexer l = lexer(CSVFormat.DEFAULT.builder().setEscape('\\').setCommentMarker('#').get(), "");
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
    }

    @Test
    void eofIsNeverAMetaCharacter() throws IOException {
        final Lexer l = lexer(CSVFormat.DEFAULT, "");
        assertFalse(l.isEscape(-1));
        assertFalse(l.isCommentStart(-1));
        assertFalse(l.isQuoteChar(-1));
    }

    @Test
    void firstEol() throws IOException {
        Lexer l = lexer(F, "a\r\nb\n");
        assertNull(l.getFirstEol());
        lex(l);
        assertEquals("\r\n", l.getFirstEol());
        l = lexer(F, "a\nb\r\n");
        lex(l);
        assertEquals("\n", l.getFirstEol());
        l = lexer(F, "a\rb\n");
        lex(l);
        assertEquals("\r", l.getFirstEol());
        l = lexer(F, "ab");
        lex(l);
        assertNull(l.getFirstEol());
    }

    private static void lex(final Lexer l) throws IOException {
        final Token t = new Token();
        do {
            t.reset();
            l.nextToken(t);
        } while (t.type != Token.Type.EOF);
    }

    @Test
    void readEndOfLine() throws IOException {
        final Lexer l = lexer(F, "\nx");
        assertTrue(l.readEndOfLine('\n'));
        assertTrue(l.readEndOfLine('\r'));
        assertFalse(l.readEndOfLine('a'));
        assertFalse(l.readEndOfLine(-1));
    }

    @Test
    void trimTrailingSpaces() throws IOException {
        final Lexer l = lexer(F, "");
        StringBuilder sb = new StringBuilder(" a \t\n ");
        l.trimTrailingSpaces(sb);
        assertEquals(" a", sb.toString());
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
    void positionAndClose() throws IOException {
        final Lexer l = lexer(F, "ab,c");
        assertFalse(l.isClosed());
        final Token t = new Token();
        l.nextToken(t);
        assertEquals(3, l.getCharacterPosition());
        assertEquals(1, l.getCurrentLineNumber());
        assertEquals(0, l.getBytesRead());
        l.close();
        assertTrue(l.isClosed());
    }

    @Test
    void escapedDelimiterWithoutEscapeBetween() throws IOException {
        final CSVFormat f = F.builder().setDelimiter("||").setEscape('\\').get();
        assertEquals(java.util.Arrays.asList("EOF[a|x|]er"), lex(f, "a\\|x|"));
    }
}
